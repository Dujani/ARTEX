package com.dujani.artex.hallazgos

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.tema.Colores

// Imagen 031 Estado vacio de Hallazgos: titulo, subtitulo, insignia 0 activos,
// metricas Totales/Criticos/Pendientes, tarjeta punteada Sin hallazgos todavia
// y boton Actualizar. Solo con cero hallazgos reales; nunca datos ficticios.
@Composable
fun PantallaHallazgosVacio(
    totales: String, criticos: String, pendientes: String,
    motivo: String?, alActualizar: () -> Unit
) {
    var aviso by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones: ver en Más" }
            Spacer(Modifier.width(10.dp))
            Box(Modifier.size(42.dp).background(Colores.Morado, CircleShape), Alignment.Center) {
                Text("AR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text("Hallazgos", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Consulta los resultados de tus evaluaciones de seguridad.",
                        color = Colores.TextoSecundario, fontSize = 15.sp)
                }
                Insignia("$totales activos", Colores.Morado, Colores.LilaActivo)
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricaVacia(Modifier.weight(1f), Icons.Filled.Assignment, Colores.Morado, Colores.LilaActivo, totales, "Totales")
                MetricaVacia(Modifier.weight(1f), Icons.Filled.Warning, Colores.Rojo, Colores.RojoFondo, criticos, "Críticos")
                MetricaVacia(Modifier.weight(1f), Icons.Filled.Schedule, Colores.Ambar, Colores.AmbarFondo, pendientes, "Pendientes")
            }
            Spacer(Modifier.height(16.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Box(Modifier.fillMaxWidth()) {
                    Canvas(Modifier.matchParentSize()) {
                        drawRoundRect(
                            color = Colores.Borde, style = Stroke(
                                width = 2f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                            ), cornerRadius = CornerRadius(36f, 36f)
                        )
                    }
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(Modifier.size(150.dp).background(Colores.LilaActivo, CircleShape), Alignment.Center) {
                            Icon(Icons.Filled.Description, null, tint = Colores.Morado, modifier = Modifier.size(76.dp))
                            Icon(Icons.Filled.Search, null, tint = Colores.MoradoOscuro,
                                modifier = Modifier.size(54.dp).align(Alignment.BottomEnd).padding(6.dp))
                        }
                        Spacer(Modifier.height(18.dp))
                        Text("Sin hallazgos todavía", fontSize = 24.sp,
                            fontWeight = FontWeight.Black, color = Colores.Texto, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                        Text("Cuando se completen las evaluaciones, los hallazgos aparecerán aquí.",
                            color = Colores.TextoSecundario, fontSize = 15.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(16.dp))
                        Row(
                            Modifier.background(Color(0xFFF3F1F8), RoundedCornerShape(50))
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Info, null, tint = Colores.Morado, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(7.dp))
                            Text(motivo ?: "No hay registros para mostrar por ahora.",
                                color = Colores.TextoSecundario, fontSize = 13.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Box(
                Modifier.fillMaxWidth().height(64.dp).shadow(6.dp, RoundedCornerShape(16.dp))
                    .background(Colores.Morado, RoundedCornerShape(16.dp))
                    .clickable { alActualizar() },
                Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Refresh, null, tint = Color.White, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Actualizar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Datos reales del servidor", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Shield, null, tint = Colores.TextoSecundario, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
                Text("Sin servidor no se muestran hallazgos ficticios.",
                    color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            if (aviso != null) {
                Spacer(Modifier.height(10.dp))
                Text(aviso!!, color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun MetricaVacia(
    modifier: Modifier, icono: ImageVector, color: Color, fondo: Color,
    valor: String, nombre: String
) {
    Tarjeta(modifier) {
        IconoEnCaja(icono, color, fondo, 40)
        Spacer(Modifier.height(10.dp))
        Text(valor, fontSize = 26.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
        Text(nombre, color = Colores.TextoSecundario, fontSize = 13.sp)
    }
}
