package com.dujani.artex.ajustes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores

// Imagen 016 Ajustes del sistema: filas Entorno, Cuenta y sesion, Seguridad,
// Concurrencia, Tema, Idioma, Diagnostico y Acerca de. Ajustes reales de
// GET /api/settings del original; sin servidor, honesto sin fingir valores.
// La tarjeta de demostracion de la imagen no se activa: no hay datos ficticios.
@Composable
fun PantallaAjustes(remoto: Boolean, direccion: String, irA: (String) -> Unit) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/settings")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { irA("Notificaciones") }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("Ajustes del sistema", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
            Text(
                when {
                    !remoto -> "Modo Local: ajustes del servidor no disponibles en el teléfono."
                    respuesta != null -> "Ajustes reales de tu servidor ARTEX."
                    error != null -> "Sin conexión con el servidor: no se muestran valores ficticios."
                    else -> "Cargando ajustes del servidor…"
                },
                color = Colores.TextoSecundario, fontSize = 13.sp
            )
            Spacer(Modifier.height(14.dp))
            if (remoto && respuesta == null) {
                Tarjeta(Modifier.fillMaxWidth()) {
                    Proximamente(
                        if (error != null) "GET /api/settings no respondió ($error). Revisa la dirección y tu sesión en Acceso."
                        else "Consultando GET /api/settings en tu servidor…"
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            val filas = listOf(
                Triple(Icons.Filled.Language, "Entorno", "Conexión y destino del sistema"),
                Triple(Icons.Filled.Person, "Cuenta y sesión", "Perfil, dispositivos y cierre de sesión"),
                Triple(Icons.Filled.Shield, "Seguridad", "Autenticación y protección"),
                Triple(Icons.Filled.Group, "Concurrencia", "Límites y sesiones simultáneas"),
                Triple(Icons.Filled.LightMode, "Tema", "Apariencia de la aplicación"),
                Triple(Icons.Filled.Translate, "Idioma", "Idioma de la interfaz"),
                Triple(Icons.Filled.MonitorHeart, "Diagnóstico", "Registros y estado del sistema"),
                Triple(Icons.Filled.Balance, "Acerca de", "Versión y licencia")
            )
            filas.forEach { (icono, titulo, descripcion) ->
                Tarjeta(Modifier.fillMaxWidth(), alTocar = {
                    when (titulo) {
                        "Entorno" -> irA("Entorno")
                        "Cuenta y sesión" -> irA("Acceso")
                        "Tema" -> aviso = "Tema claro morado aprobado; tema oscuro en su turno del bucle"
                        "Idioma" -> aviso = "Interfaz en español; demás idiomas del original en su turno"
                        "Diagnóstico" -> irA("Registros")
                        "Acerca de" -> aviso = "ARTEX v0.1.0 · Licencia AGPL-3.0 del original"
                        else -> aviso = "$titulo: apartado en su turno del bucle, sin fingirlo"
                    }
                }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoEnCaja(icono, Colores.Morado, Colores.LilaActivo, 42)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(titulo, fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 15.sp)
                            Text(descripcion, color = Colores.TextoSecundario, fontSize = 12.sp)
                        }
                        when (titulo) {
                            "Entorno" -> Insignia(if (remoto) "Remoto" else "Local",
                                if (remoto) Colores.Verde else Colores.Ambar,
                                if (remoto) Colores.VerdeFondo else Colores.AmbarFondo)
                            "Tema" -> Text("Claro", color = Colores.TextoSecundario, fontSize = 13.sp)
                            "Idioma" -> Text("Español", color = Colores.TextoSecundario, fontSize = 13.sp)
                            "Acerca de" -> Insignia("AGPL", Colores.Morado, Colores.LilaActivo)
                        }
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            aviso?.let {
                Text(it, color = Colores.Morado, fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
            }
            Text("ARTEX v0.1.0", color = Colores.TextoSecundario, fontSize = 11.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally))
            Text("Seguridad Ofensiva · Uso responsable", color = Colores.TextoSecundario,
                fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(20.dp))
        }
    }
}
