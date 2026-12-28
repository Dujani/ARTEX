package com.dujani.artex.red

import java.net.HttpURLConnection
import java.net.Proxy
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Cliente directo al servidor ARTEX original, sin intermediarios ni proxy del sistema.
// Rutas leidas del codigo original del fork (server/): /api/health, /api/stats, /api/tasks.
object ClienteArtex {
    suspend fun obtener(base: String, ruta: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val conexion = URL(base.trimEnd('/') + ruta).openConnection(Proxy.NO_PROXY) as HttpURLConnection
            conexion.connectTimeout = 8000
            conexion.readTimeout = 8000
            conexion.instanceFollowRedirects = false
            val codigo = conexion.responseCode
            val flujo = if (codigo in 200..299) conexion.inputStream else conexion.errorStream
            val cuerpo = flujo?.bufferedReader()?.readText().orEmpty()
            if (codigo !in 200..299) error("HTTP $codigo: ${cuerpo.take(200)}")
            cuerpo
        }
    }

    suspend fun enviar(base: String, ruta: String, json: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val conexion = URL(base.trimEnd('/') + ruta).openConnection(Proxy.NO_PROXY) as HttpURLConnection
            conexion.requestMethod = "POST"
            conexion.connectTimeout = 8000
            conexion.readTimeout = 8000
            conexion.doOutput = true
            conexion.setRequestProperty("Content-Type", "application/json")
            conexion.outputStream.use { it.write(json.toByteArray()) }
            val codigo = conexion.responseCode
            val flujo = if (codigo in 200..299) conexion.inputStream else conexion.errorStream
            val cuerpo = flujo?.bufferedReader()?.readText().orEmpty()
            if (codigo !in 200..299) error("HTTP $codigo: ${cuerpo.take(200)}")
            cuerpo
        }
    }

    // Peticion con metodo del original (PATCH/DELETE/POST) sin intermediarios.
    suspend fun peticion(base: String, metodo: String, ruta: String, json: String?): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val conexion = URL(base.trimEnd('/') + ruta).openConnection(Proxy.NO_PROXY) as HttpURLConnection
                conexion.requestMethod = metodo
                conexion.connectTimeout = 8000
                conexion.readTimeout = 8000
                conexion.instanceFollowRedirects = false
                if (json != null) {
                    conexion.doOutput = true
                    conexion.setRequestProperty("Content-Type", "application/json")
                    conexion.outputStream.use { it.write(json.toByteArray()) }
                }
                val codigo = conexion.responseCode
                val flujo = if (codigo in 200..299) conexion.inputStream else conexion.errorStream
                val cuerpo = flujo?.bufferedReader()?.readText().orEmpty()
                if (codigo !in 200..299) error("HTTP $codigo: ${cuerpo.take(200)}")
                cuerpo
            }
        }

    // Extrae un numero por clave sin inventar: si no esta, devuelve null.
    fun numero(json: String, clave: String): Long? =
        Regex(""""$clave"\s*:\s*(-?\d+)""").find(json)?.groupValues?.get(1)?.toLongOrNull()
}
