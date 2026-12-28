package com.dujani.artex

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.URL
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Conexión directa al servidor ARTEX configurado por el operador: sin intermediarios,
 *  sin proxy del sistema, TLS validado por la plataforma en remoto. */
object Red {
    data class Respuesta(val codigo: Int, val cuerpo: String)

    fun pedir(base: String, ruta: Ruta, token: String?, campos: Map<String, String>): Respuesta {
        var plantilla = ruta.plantilla
        val cuerpo = linkedMapOf<String, String>()
        for ((k, v) in campos) {
            if (plantilla.contains("{$k}")) plantilla = plantilla.replace("{$k}", v.trim())
            else if (v.isNotBlank()) cuerpo[k] = v
        }
        if (plantilla.contains("{")) throw IllegalArgumentException("Faltan parámetros obligatorios en $plantilla")
        val url = URL(base.trimEnd('/') + plantilla)
        require(url.protocol == "https" || url.host in listOf("localhost", "127.0.0.1", "10.0.2.2")) {
            "Remoto exige HTTPS con TLS validado"
        }
        var ultimo: Exception? = null
        val intentos = if (ruta.metodo == "GET") 3 else 1 // escritura nunca se reintenta: sin Idempotency-Key duplicaría
        repeat(intentos) { intento ->
            try {
                val con = url.openConnection(Proxy.NO_PROXY) as HttpURLConnection
                con.requestMethod = ruta.metodo
                con.connectTimeout = 15000; con.readTimeout = 30000
                con.instanceFollowRedirects = false
                con.setRequestProperty("Accept", "application/json")
                if (!token.isNullOrBlank()) con.setRequestProperty("Authorization", "Bearer $token")
                if (ruta.escritura && cuerpo.isNotEmpty()) {
                    con.doOutput = true
                    con.setRequestProperty("Content-Type", "application/json")
                    con.outputStream.use { it.write(jsonDe(cuerpo).toByteArray(Charsets.UTF_8)) }
                }
                val codigo = con.responseCode
                val flujo = if (codigo in 200..299) con.inputStream else con.errorStream
                val texto = flujo?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).readText().take(1_000_000) } ?: ""
                return Respuesta(codigo, redactar(texto))
            } catch (e: Exception) {
                ultimo = e
                if (intento < intentos - 1) Thread.sleep(1000L shl intento)
            }
        }
        throw ultimo ?: IllegalStateException("Sin respuesta")
    }

    /** Flujo SSE con reconexión 1/2/4 s; entrega líneas data: al llamador. */
    fun sse(base: String, plantilla: String, token: String?, alRecibir: (String) -> Unit, seguir: () -> Boolean) {
        var espera = 1000L
        while (seguir()) {
            try {
                val url = URL(base.trimEnd('/') + plantilla)
                val con = url.openConnection(Proxy.NO_PROXY) as HttpURLConnection
                con.connectTimeout = 15000; con.readTimeout = 0
                con.setRequestProperty("Accept", "text/event-stream")
                if (!token.isNullOrBlank()) con.setRequestProperty("Authorization", "Bearer $token")
                BufferedReader(InputStreamReader(con.inputStream, Charsets.UTF_8)).use { lector ->
                    espera = 1000L
                    while (seguir()) {
                        val linea = lector.readLine() ?: break
                        if (linea.startsWith("data:")) alRecibir(redactar(linea.removePrefix("data:").trim()))
                    }
                }
            } catch (e: Exception) {
                if (!seguir()) return
                alRecibir("ERROR de flujo: ${e.message}. Reconectando…")
                Thread.sleep(espera); espera = minOf(espera * 2, 4000L)
            }
        }
    }

    fun jsonDe(campos: Map<String, String>): String =
        campos.entries.joinToString(",", "{", "}") { (k, v) -> "\"${escapar(k)}\":${valorJson(v)}" }

    private fun valorJson(v: String): String {
        val t = v.trim()
        return if (t == "true" || t == "false" || t == "null" || t.toLongOrNull() != null || t.toDoubleOrNull() != null ||
            (t.startsWith("{") && t.endsWith("}")) || (t.startsWith("[") && t.endsWith("]"))
        ) t else "\"${escapar(v)}\""
    }

    private fun escapar(s: String) = s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")

    private val patrones = listOf(
        Regex("(?i)(bearer\\s+)[A-Za-z0-9._\\-]+"),
        Regex("(?i)(\"(?:password|token|secret|api[_-]?key|authorization)\"\\s*:\\s*\")[^\"]*(\")"),
        Regex("(?i)((?:password|token|secret|api[_-]?key)\\s*[=:]\\s*)\\S+"),
    )

    fun redactar(texto: String): String {
        var r = texto
        r = patrones[0].replace(r) { it.groupValues[1] + "[REDACTADO]" }
        r = patrones[1].replace(r) { it.groupValues[1] + "[REDACTADO]" + it.groupValues[2] }
        r = patrones[2].replace(r) { it.groupValues[1] + "[REDACTADO]" }
        return r
    }

    fun extraerToken(json: String): String? =
        Regex("\"(?:token|access_token)\"\\s*:\\s*\"([^\"]+)\"").find(json)?.groupValues?.get(1)
}

/** Sesión cifrada AES-256-GCM con clave en Android Keystore. La contraseña nunca se guarda. */
object Sesion {
    private const val ALIAS = "artex-sesion"
    private const val PREFS = "artex"

    private fun clave(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256).build()
        )
        return gen.generateKey()
    }

    fun guardar(ctx: Context, base: String, token: String) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, clave())
        val cifrado = cipher.doFinal(token.toByteArray(Charsets.UTF_8))
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("base", base)
            .putString("iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .putString("token", Base64.encodeToString(cifrado, Base64.NO_WRAP))
            .apply()
    }

    fun leer(ctx: Context): Pair<String, String>? {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val base = p.getString("base", null) ?: return null
        val iv = p.getString("iv", null) ?: return null
        val tok = p.getString("token", null) ?: return null
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, clave(), GCMParameterSpec(128, Base64.decode(iv, Base64.NO_WRAP)))
            base to String(cipher.doFinal(Base64.decode(tok, Base64.NO_WRAP)), Charsets.UTF_8)
        } catch (e: Exception) { null }
    }

    fun borrar(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
}
