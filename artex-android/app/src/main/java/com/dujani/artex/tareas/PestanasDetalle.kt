package com.dujani.artex.tareas

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.Proximamente
import com.dujani.artex.componentes.Tarjeta
import com.dujani.artex.tema.Colores

@Composable
private fun SinDatos(titulo: String, remoto: Boolean) {
    Tarjeta(Modifier.fillMaxWidth()) {
        Text(titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Colores.Texto)
        Spacer(Modifier.height(6.dp))
        Proximamente(if (!remoto) "Requiere tu servidor ARTEX Linux. No se muestran datos ficticios."
            else "Sin conexión o sin datos reales del servidor.")
    }
}

@Composable fun PestanaSesiones(remoto: Boolean, direccion: String, aviso: (String) -> Unit) { SinDatos("Sesiones", remoto) }
@Composable fun PestanaResumen(remoto: Boolean, direccion: String, titulo: String, aviso: (String) -> Unit) { SinDatos("Resumen general", remoto) }
@Composable fun PestanaDifusion(remoto: Boolean, direccion: String, aviso: (String) -> Unit) { SinDatos("Difusión", remoto) }
@Composable fun PestanaDreamer(remoto: Boolean, aviso: (String) -> Unit) { SinDatos("Dreamer", remoto) }
@Composable fun PestanaHallazgosTarea(remoto: Boolean, direccion: String, aviso: (String) -> Unit) { SinDatos("Hallazgos", remoto) }
@Composable fun PestanaReverificaciones(remoto: Boolean, direccion: String, aviso: (String) -> Unit) { SinDatos("Reverificaciones", remoto) }
@Composable fun PestanaActivosPrueba(remoto: Boolean, direccion: String, aviso: (String) -> Unit) { SinDatos("Activos de prueba", remoto) }
