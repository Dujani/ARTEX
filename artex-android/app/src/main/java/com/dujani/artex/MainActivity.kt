package com.dujani.artex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.dujani.artex.activos.PantallaActivos
import com.dujani.artex.componentes.BarraInferior
import com.dujani.artex.entorno.PantallaEntorno
import com.dujani.artex.hallazgos.PantallaHallazgos
import com.dujani.artex.mas.PantallaMas
import com.dujani.artex.panel.PantallaPanel
import com.dujani.artex.tareas.PantallaTareas
import com.dujani.artex.tema.Colores
import com.dujani.artex.tema.TemaArtex

// Aplicacion nueva desde el codigo original del fork Dujani/ARTEX y las 754 imagenes.
// Organizacion por apartado: entorno, panel, tareas, hallazgos, activos, mas.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemaArtex {
                var enEntorno by remember { mutableStateOf(false) } // CAPTURA TEMPORAL bucle 002-003 v2: restaurar true tras capturar
                var remoto by remember { mutableStateOf(true) }
                var direccion by remember { mutableStateOf("https://artex.local") }
                var pestana by remember { mutableStateOf(intent.getStringExtra("pantalla") ?: "Panel") }

                Column(
                    Modifier.fillMaxSize().background(Colores.Fondo)
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    Box(Modifier.weight(1f)) {
                        if (enEntorno) {
                            PantallaEntorno(remoto, direccion) { r, d ->
                                remoto = r; direccion = d; enEntorno = false; pestana = "Panel"
                            }
                        } else when (pestana) {
                            "Tareas" -> PantallaTareas(remoto, direccion)
                            "Hallazgos" -> PantallaHallazgos(remoto, direccion)
                            "Activos" -> PantallaActivos(remoto, direccion)
                            "Más" -> PantallaMas(remoto, irA = { pestana = it },
                                cambiarEntorno = { enEntorno = true })
                            else -> PantallaPanel(remoto, direccion) { pestana = it }
                        }
                    }
                    if (!enEntorno) {
                        BarraInferior(pestana) { pestana = it }
                        Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars))
                    }
                }
            }
        }
    }
}
