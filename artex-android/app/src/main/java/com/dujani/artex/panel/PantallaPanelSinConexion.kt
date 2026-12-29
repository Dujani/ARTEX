package com.dujani.artex.panel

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.tema.Colores

// Imagen 032 Panel sin conexion: tarjeta servidor, Panel Sin conexion con el
// servidor, modo sin conexion, Reintentar real, Entrar en Local, datos locales
// seguros y metricas locales en guion sin cifras inventadas.
@Composable
fun PantallaPanelSinConexion(
    error: String?, alReintentar: () -> Unit, alEntrarLocal: () -> Unit, irA: (String) -> Unit
) {
    var aviso by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones: ver en Más" }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Tarjeta(Modifier.fillMaxWidth()) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(Modifier.size(170.dp), Alignment.Center) {
                        Canvas(Modifier.fillMaxSize()) {
                            drawCircle(
                                color = Colores.Morado.copy(alpha = 0.45f),
                                style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
                            )
                            drawCircle(color = Colores.LilaActivo, radius = size.minDimension * 0.36f)
                        }
                        Icon(Icons.Filled.Dns, null, tint = Colores.Morado, modifier = Modifier.size(92.dp))
                        Box(
                            Modifier.size(58.dp).align(Alignment.BottomEnd)
                                .background(Color.White, CircleShape)
                                .border(1.dp, Colores.Borde, CircleShape),
                            Alignment.Center
                        ) {
                            Icon(Icons.Filled.WifiOff, null, tint = Colores.Ambar, modifier = Modifier.size(32.dp))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Panel", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Sin conexión con el servidor", fontSize = 23.sp,
                        fontWeight = FontWeight.Black, color = Colores.Texto, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    Text("No se pudo contactar el servidor de ARTEX. Puedes reintentar o continuar en modo local.",
                        color = Colores.TextoSecundario, fontSize = 15.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(14.dp))
                    Row(
                        Modifier.background(Colores.AmbarFondo, RoundedCornerShape(50))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.CloudOff, null, tint = Colores.Ambar, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("Modo sin conexión", color = Colores.Ambar,
                            fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                    if (!error.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(error, color = Colores.TextoSecundario, fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.height(18.dp))
                    Box(
                        Modifier.fillMaxWidth().height(60.dp).shadow(6.dp, RoundedCornerShape(16.dp))
                            .background(Colores.Morado, RoundedCornerShape(16.dp))
                            .clickable { alReintentar() },
                        Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Refresh, null, tint = Color.White, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(9.dp))
                            Text("Reintentar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth().height(66.dp).background(Color.White, RoundedCornerShape(16.dp))
                            .border(1.4.dp, Colores.Morado, RoundedCornerShape(16.dp))
                            .clickable { alEntrarLocal() }.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.PhoneAndroid, null, tint = Colores.Morado, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Entrar en Local", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Colores.Texto)
                            Text("Acceso local honesto en este teléfono", color = Colores.TextoSecundario, fontSize = 13.sp)
                        }
                        Icon(Icons.Filled.Info, null, tint = Colores.TextoSecundario, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, null, tint = Colores.Verde, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sin datos ficticios · Local limitado declarado",
                            color = Colores.TextoSecundario, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Shield, Colores.Morado, Colores.LilaActivo, 46)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Tus datos locales están seguros", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Podrás consultar la información guardada en este dispositivo.",
                            color = Colores.TextoSecundario, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricaLocal(Modifier.weight(1f), "Tareas locales") { irA("Tareas") }
                MetricaLocal(Modifier.weight(1f), "Hallazgos") { irA("Hallazgos") }
                MetricaLocal(Modifier.weight(1f), "Activos") { irA("Activos") }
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
private fun MetricaLocal(modifier: Modifier, nombre: String, alTocar: () -> Unit) {
    Tarjeta(modifier, alTocar = alTocar) {
        Text("—", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
        Text(nombre, color = Colores.TextoSecundario, fontSize = 13.sp)
    }
}
