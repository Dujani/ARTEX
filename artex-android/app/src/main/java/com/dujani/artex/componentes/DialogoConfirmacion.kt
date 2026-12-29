package com.dujani.artex.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.dujani.artex.tema.Colores

// Imagen 030 Diálogo de confirmación: tarjeta blanca centrada con fondo atenuado,
// icono papelera en círculo rosa, título, descripción, aviso permanente en rosa,
// botones Cancelar (blanco con contorno) y Eliminar (rojo sólido) en ese orden.
// Componente compartido: lo usa Tareas al eliminar una tarea real.
@Composable
fun DialogoConfirmarEliminacion(
    titulo: String = "Confirmar eliminación",
    descripcion: String,
    alCancelar: () -> Unit,
    alEliminar: () -> Unit
) {
    Dialog(onDismissRequest = alCancelar) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Color.White).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(72.dp).clip(CircleShape).background(Colores.RojoFondo),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Delete, null, tint = Colores.Rojo, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(titulo, fontSize = 22.sp, fontWeight = FontWeight.Black,
                color = Colores.Texto, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Text("No se puede deshacer esta acción.", color = Colores.TextoSecundario,
                fontSize = 14.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(descripcion, color = Colores.TextoSecundario, fontSize = 14.sp,
                textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(Colores.RojoFondo)
                    .border(1.dp, Color(0xFFF5C6C0), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Warning, null, tint = Colores.Rojo, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Esta acción es permanente y no podrá recuperarse.",
                    color = Color(0xFF8A1F16), fontSize = 13.sp)
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = alCancelar,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Cancelar", color = Colores.Texto, fontWeight = FontWeight.Bold) }
                Button(
                    onClick = alEliminar,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE02424))
                ) {
                    Icon(Icons.Filled.Delete, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Eliminar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
