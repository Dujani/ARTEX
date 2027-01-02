package com.dujani.artex.mas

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
import com.dujani.artex.tema.Colores

// Organizacion leida del original: web/src/navigation/sidebar/sidebar-items.ts
// 6 grupos y 23 destinos, en espanol, cada uno en su apartado.
data class Destino(val nombre: String, val icono: ImageVector, val descripcion: String)
data class Grupo(val nombre: String, val destinos: List<Destino>)

val GRUPOS: List<Grupo> = listOf(
    Grupo("Resumen", listOf(
        Destino("Panel", Icons.Filled.Home, "Resumen de tu entorno de seguridad"),
        Destino("Chat", Icons.Filled.Chat, "Conversación con el agente"),
        Destino("Conversaciones", Icons.Filled.Chat, "Todas tus conversaciones")
    )),
    Grupo("Evaluaciones", listOf(
        Destino("Tareas", Icons.Filled.Assignment, "Evaluaciones y su detalle en 12 pestañas"),
        Destino("Hallazgos", Icons.Filled.Shield, "Hallazgos con evidencia vinculada"),
        Destino("Activos", Icons.Filled.Dns, "Inventario y cobertura de activos"),
        Destino("Sincronización de activos", Icons.Filled.Sync, "Fuentes externas de activos"),
        Destino("Espacio de trabajo", Icons.Filled.Folder, "Archivos de cada evaluación"),
        Destino("Empresas", Icons.Filled.Business, "Organizaciones objetivo"),
        Destino("Categorías de tarea", Icons.Filled.Category, "Categorías de las evaluaciones"),
        Destino("Plantillas de tarea", Icons.Filled.Description, "Plantillas para crear tareas"),
        Destino("Uso de tokens", Icons.Filled.BarChart, "Consumo de tokens del servidor")
    )),
    Grupo("Evidencia", listOf(
        Destino("Tráfico", Icons.Filled.ShowChart, "Peticiones y respuestas capturadas"),
        Destino("Navegador", Icons.Filled.Language, "Navegador compartido del servidor"),
        Destino("Ejecución de herramientas", Icons.Filled.Terminal, "Herramientas ejecutadas con salida real"),
        Destino("Grabación LLM", Icons.Filled.RadioButtonChecked, "Grabaciones de modelos")
    )),
    Grupo("IA y herramientas", listOf(
        Destino("Modelos LLM", Icons.Filled.Psychology, "Proveedores y cadena de modelos"),
        Destino("Agentes", Icons.Filled.SmartToy, "Agentes del motor autónomo"),
        Destino("Habilidades", Icons.Filled.AutoAwesome, "Habilidades instaladas"),
        Destino("Herramientas", Icons.Filled.Build, "Catálogo de herramientas"),
        Destino("MCP", Icons.Filled.Extension, "Servidores MCP conectados"),
        Destino("Agentes avanzados", Icons.Filled.AccountTree, "Planificador, trabajador, juez y resumidor")
    )),
    Grupo("Guardarraíles", listOf(
        Destino("Reglas de intercepción", Icons.Filled.Shield, "Aprobación previa de acciones"),
        Destino("Intercepción de activos", Icons.Filled.Block, "Activos protegidos"),
        Destino("Registros de aprobación", Icons.Filled.FactCheck, "Decisiones humanas registradas"),
        Destino("Puerta de objetivo", Icons.Filled.Shield, "Postura y exenciones del objetivo"),
        Destino("DNSLog", Icons.Filled.Dns, "Resoluciones DNS de tus pruebas"),
        Destino("Grupo de proxies", Icons.Filled.Language, "Proxies y rotación de salida")
    )),
    Grupo("Administración", listOf(
        Destino("Notificaciones", Icons.Filled.Notifications, "Canales de aviso"),
        Destino("Bot de chat", Icons.Filled.Send, "Puente de mensajería"),
        Destino("Registros", Icons.Filled.Description, "Registros en vivo del servidor"),
        Destino("Auditoría", Icons.Filled.History, "Quién hizo qué, cuándo y origen"),
        Destino("Ajustes del sistema", Icons.Filled.Settings, "Configuración del servidor"),
        Destino("Ajustes y paridad", Icons.Filled.Sync, "Paridad de ajustes con el servidor"),
        Destino("Cambiar contraseña", Icons.Filled.Lock, "Actualiza tu acceso de forma segura"),
        Destino("Local en este teléfono", Icons.Filled.PhoneAndroid, "Qué corre local y qué exige servidor"),
        Destino("Caché local", Icons.Filled.Storage, "Almacenamiento cifrado en el dispositivo"),
        Destino("Cola local cifrada", Icons.Filled.Lock, "Acciones guardadas solo en este dispositivo"),
        Destino("Extractor de superficie APK", Icons.Filled.Android, "Análisis estático sin ejecutar el paquete"),
        Destino("Alcance local", Icons.Filled.MyLocation, "Un único host autorizado"),
        Destino("LLM por API", Icons.Filled.Psychology, "Modelo directo sin servidor base"),
        Destino("JEPA", Icons.Filled.Psychology, "Modelo de mundo del servidor"),
        Destino("Política de reintentos", Icons.Filled.Refresh, "Reintentos del LLM ante errores"),
        Destino("Contexto LLM", Icons.Filled.Psychology, "Ventana de tokens del contexto activo"),
        Destino("Ruido de tráfico", Icons.Filled.GraphicEq, "Ruido y superficie de ataque"),
        Destino("SSRF Protección", Icons.Filled.Shield, "Reglas y bloqueos SSRF"),
        Destino("Frontera de exploración", Icons.Filled.AccountTree, "Alcance activo por descubrir"),
        Destino("Intenciones de exploración", Icons.Filled.Assignment, "Líneas de acción priorizadas"),
        Destino("Anfitriones", Icons.Filled.Dns, "Hosts de tus activos reales"),
        Destino("Ganchos de tráfico", Icons.Filled.Terminal, "Manipulación de peticiones"),
        Destino("Reglas de tráfico", Icons.Filled.Shield, "Reescritura de tráfico"),
        Destino("Crear empresa", Icons.Filled.Business, "Nueva organización objetivo"),
        Destino("Editar empresa", Icons.Filled.Business, "Cambios sobre empresa real"),
        Destino("Crear categoría", Icons.Filled.Category, "Nueva categoría de tarea"),
        Destino("Nueva regla de intercepción", Icons.Filled.Add, "Nueva regla de intercepción del original"),
        Destino("Nueva regla de activos", Icons.Filled.Add, "Nueva regla de activos del original"),
        Destino("Nuevo canal de notificación", Icons.Filled.Add, "Nuevo canal de notificación del original"),
        Destino("Añadir servidor MCP", Icons.Filled.Add, "Añadir servidor MCP del original"),
        Destino("Añadir perfil LLM", Icons.Filled.Add, "Añadir perfil LLM del original"),
        Destino("Crear habilidad", Icons.Filled.Add, "Crear habilidad del original"),
        Destino("¿Dónde corre?", Icons.Filled.Add, "Dónde corre la herramienta propia"),
        Destino("Configurar agente", Icons.Filled.Add, "Configurar agente del original"),
        Destino("Detalle de conversación", Icons.Filled.Add, "Detalle de conversación real"),
        Destino("Detalle de ejecución", Icons.Filled.Add, "Detalle de ejecución real"),
        Destino("Detalle de activo", Icons.Filled.Add, "Detalle de activo real"),
        Destino("Detalle de tráfico", Icons.Filled.Add, "Detalle de tráfico redactado"),
        Destino("Tráfico respuesta", Icons.Filled.Add, "Respuesta de tráfico real"),
        Destino("Confirmación reforzada", Icons.Filled.Add, "Confirmación reforzada de aprobación"),
        Destino("Eliminar hallazgo", Icons.Filled.Add, "Eliminar hallazgo con confirmación"),
        Destino("Repetir tráfico", Icons.Filled.Add, "Repetir tráfico autorizado"),
        Destino("Cargando Panel", Icons.Filled.Refresh, "Estado de carga del Panel"),
        Destino("Error del servidor", Icons.Filled.Error, "Motivo exacto del error del servidor"),
        Destino("Sesión revocada", Icons.Filled.Lock, "Sesión revocada o expirada"),
        Destino("Tráfico captura desactivada", Icons.Filled.Block, "Captura de tráfico desactivada"),
        Destino("Navegador desactivado", Icons.Filled.Language, "Navegador compartido desactivado"),
        Destino("Sincronización sin configurar", Icons.Filled.Sync, "Sincronización de activos sin configurar"),
        Destino("Cobertura desactivada", Icons.Filled.Shield, "Cobertura de activos desactivada"),
        Destino("Vacío general", Icons.Filled.Folder, "Estado vacío general sin datos"),
        Destino("Tareas en lote", Icons.Filled.Assignment, "Gestiona varias tareas a la vez"),
        Destino("Objetivos de tarea", Icons.Filled.Assignment, "Objetivos del engagement en orden"),
        Destino("Restricciones de tarea", Icons.Filled.Block, "Exclusiones y alcance autorizado"),
        Destino("Editar empresa detalle", Icons.Filled.Business, "Información de la organización"),
        Destino("Añadir proxy grupo", Icons.Filled.Hub, "Configura una nueva lista de proxies"),
        Destino("Conversaciones avanzadas", Icons.Filled.Forum, "Busca y organiza comunicaciones"),
        Destino("Agentes por dentro", Icons.Filled.SmartToy, "Operación y capacidades de agentes"),
        Destino("Cargando Tareas", Icons.Filled.Refresh, "Estado de carga de Tareas"),
        Destino("Tareas vacío", Icons.Filled.Assignment, "Sin tareas todavía"),
        Destino("Error de hallazgos", Icons.Filled.Error, "No se pudieron cargar los hallazgos"),
        Destino("Cargando Activos", Icons.Filled.Refresh, "Estado de carga de Activos"),
        Destino("Panel vacío", Icons.Filled.Dashboard, "Panel sin activos todavía"),
        Destino("Error de tráfico", Icons.Filled.WifiOff, "Error de conexión de tráfico"),
        Destino("Editar perfil", Icons.Filled.Person, "Tu información y configuración de IA"),
        Destino("Editar servidor MCP", Icons.Filled.Dns, "Conexión y permisos MCP"),
        Destino("Cargando hallazgos", Icons.Filled.Refresh, "Estado de carga de hallazgos"),
        Destino("Chat vacío", Icons.Filled.ChatBubbleOutline, "Sin conversaciones todavía"),
        Destino("Editar habilidad", Icons.Filled.Extension, "Descripción y agentes asignados"),
        Destino("Eliminar tarea", Icons.Filled.Delete, "Confirmación de borrado de tarea"),
        Destino("Sin actividad", Icons.Filled.History, "Sin actividad por ahora"),
        Destino("Error de activos", Icons.Filled.CloudOff, "Error de activos"),
        Destino("Editar canal", Icons.Filled.Notifications, "Editar canal"),
        Destino("Eliminar activo", Icons.Filled.Delete, "Eliminar activo"),
        Destino("Cargando Tráfico", Icons.Filled.Refresh, "Cargando Tráfico"),
        Destino("Panel vacío general", Icons.Filled.Dashboard, "Panel vacío general"),
        Destino("Editar regla intercepción", Icons.Filled.Tune, "Editar regla intercepción"),
        Destino("Eliminar credencial", Icons.Filled.Key, "Eliminar credencial"),
        Destino("Cargando actualización", Icons.Filled.Refresh, "Cargando actualización"),
        Destino("Sin registros", Icons.Filled.Assignment, "Sin registros"),
        Destino("Editar categoría", Icons.Filled.Assignment, "Editar categoría"),
        Destino("Eliminar plantilla", Icons.Filled.Assignment, "Eliminar plantilla"),
        Destino("Cargando Registros", Icons.Filled.Assignment, "Cargando Registros"),
        Destino("Todo listo", Icons.Filled.Assignment, "Todo listo"),
        Destino("Editar plantilla", Icons.Filled.Assignment, "Editar plantilla"),
        Destino("Eliminar agente", Icons.Filled.Assignment, "Eliminar agente"),
        Destino("Cargando Notificaciones", Icons.Filled.Assignment, "Cargando Notificaciones"),
        Destino("Vacío habilidades", Icons.Filled.Assignment, "Vacío habilidades"),
        Destino("Editar agente", Icons.Filled.Assignment, "Editar agente"),
        Destino("Eliminar servidor MCP", Icons.Filled.Assignment, "Eliminar servidor MCP"),
        Destino("Cargando Habilidades", Icons.Filled.Assignment, "Cargando Habilidades"),
        Destino("Vacío herramientas", Icons.Filled.Assignment, "Vacío herramientas"),
        Destino("Editar herramienta propia", Icons.Filled.Assignment, "Editar herramienta propia"),
        Destino("Eliminar perfil LLM", Icons.Filled.Assignment, "Eliminar perfil LLM"),
        Destino("Cargando Herramientas", Icons.Filled.Assignment, "Cargando Herramientas"),
        Destino("MCP sin servidores", Icons.Filled.Assignment, "MCP sin servidores"),
        Destino("Editar regla activos", Icons.Filled.Assignment, "Editar regla activos"),
        Destino("Eliminar habilidad", Icons.Filled.Assignment, "Eliminar habilidad"),
        Destino("Cargando MCP", Icons.Filled.Assignment, "Cargando MCP"),
        Destino("Modelos LLM sin perfiles", Icons.Filled.Assignment, "Modelos LLM sin perfiles"),
        Destino("Editar empresa 150", Icons.Filled.Assignment, "Editar empresa 150"),
        Destino("Eliminar herramienta", Icons.Filled.Assignment, "Eliminar herramienta"),
        Destino("Cargando Modelos LLM", Icons.Filled.Assignment, "Cargando Modelos LLM"),
        Destino("Panel sin actividad", Icons.Filled.Assignment, "Panel sin actividad"),
        Destino("Crear categoría 154", Icons.Filled.Assignment, "Crear categoría 154"),
        Destino("Eliminar empresa", Icons.Filled.Assignment, "Eliminar empresa"),
        Destino("Cargando agentes", Icons.Filled.Assignment, "Cargando agentes"),
        Destino("Panel sin credenciales", Icons.Filled.Assignment, "Panel sin credenciales"),
        Destino("Crear plantilla", Icons.Filled.Assignment, "Crear plantilla"),
        Destino("Eliminar categoría", Icons.Filled.Assignment, "Eliminar categoría"),
        Destino("Cargando Credenciales", Icons.Filled.Assignment, "Cargando Credenciales"),
        Destino("Espacio sin archivos", Icons.Filled.Assignment, "Espacio sin archivos"),
        Destino("Crear agente", Icons.Filled.Assignment, "Crear agente"),
        Destino("Eliminar regla intercepción", Icons.Filled.Assignment, "Eliminar regla intercepción"),
        Destino("Cargando espacio", Icons.Filled.Assignment, "Cargando espacio"),
        Destino("Navegador sin sesiones", Icons.Filled.Assignment, "Navegador sin sesiones"),
        Destino("Crear perfil LLM 166", Icons.Filled.Assignment, "Crear perfil LLM 166"),
        Destino("Eliminar regla activa", Icons.Filled.Assignment, "Eliminar regla activa"),
        Destino("Cargando Navegador", Icons.Filled.Assignment, "Cargando Navegador"),
        Destino("Grabación sin grabaciones", Icons.Filled.Assignment, "Grabación sin grabaciones"),
        Destino("Crear canal notificación", Icons.Filled.Assignment, "Crear canal notificación"),
        Destino("Eliminar canal notificación", Icons.Filled.Assignment, "Eliminar canal notificación"),
        Destino("Cargando Grabación LLM", Icons.Filled.Assignment, "Cargando Grabación LLM"),
        Destino("Panel sin datos", Icons.Filled.Assignment, "Panel sin datos"),
        Destino("Crear servidor MCP 174", Icons.Filled.Assignment, "Crear servidor MCP 174"),
        Destino("Archivar tarea", Icons.Filled.Assignment, "Archivar tarea"),
        Destino("Cargando Bot chat", Icons.Filled.Assignment, "Cargando Bot chat"),
        Destino("Panel vacío 177", Icons.Filled.Assignment, "Panel vacío 177"),
        Destino("Pausar tarea", Icons.Filled.Assignment, "Pausar tarea"),
        Destino("Exportar informe", Icons.Filled.Assignment, "Exportar informe"),
        Destino("Cargando Ajustes", Icons.Filled.Assignment, "Cargando Ajustes"),
        Destino("Empresas sin empresas", Icons.Filled.Assignment, "Empresas sin empresas"),
        Destino("Reanudar tarea", Icons.Filled.Assignment, "Reanudar tarea"),
        Destino("Exportar tráfico", Icons.Filled.Assignment, "Exportar tráfico"),
        Destino("Cargando Empresas", Icons.Filled.Assignment, "Cargando Empresas"),
        Destino("Panel aún sin actividad", Icons.Filled.Assignment, "Panel aún sin actividad"),
        Destino("Detener tarea", Icons.Filled.Assignment, "Detener tarea"),
        Destino("Exportar hallazgos", Icons.Filled.Assignment, "Exportar hallazgos"),
        Destino("Cargando categorías", Icons.Filled.Assignment, "Cargando categorías"),
        Destino("Panel vacío plantillas", Icons.Filled.Assignment, "Panel vacío plantillas"),
        Destino("Retestear hallazgo", Icons.Filled.Assignment, "Retestear hallazgo"),
        Destino("Importar activos", Icons.Filled.Assignment, "Importar activos"),
        Destino("Cargando Plantillas", Icons.Filled.Assignment, "Cargando Plantillas"),
        Destino("Panel vacío sin tokens", Icons.Filled.Assignment, "Panel vacío sin tokens"),
        Destino("Profundizar hallazgo", Icons.Filled.Assignment, "Profundizar hallazgo"),
        Destino("Añadir activo", Icons.Filled.Assignment, "Añadir activo"),
        Destino("Cargando Tokens", Icons.Filled.Assignment, "Cargando Tokens"),
        Destino("Auditoría sin registros", Icons.Filled.Assignment, "Auditoría sin registros"),
        Destino("Crear token", Icons.Filled.Assignment, "Crear token"),
        Destino("Editar activo", Icons.Filled.Assignment, "Editar activo"),
        Destino("Cargando Auditoría", Icons.Filled.Assignment, "Cargando Auditoría"),
        Destino("Proxies sin grupos", Icons.Filled.Assignment, "Proxies sin grupos"),
        Destino("Revocar token", Icons.Filled.Assignment, "Revocar token"),
        Destino("Añadir credencial", Icons.Filled.Assignment, "Añadir credencial"),
        Destino("Cargando Proxies", Icons.Filled.Assignment, "Cargando Proxies"),
        Destino("DNSLog sin registros", Icons.Filled.Assignment, "DNSLog sin registros"),
        Destino("Editar credencial", Icons.Filled.Assignment, "Editar credencial"),
        Destino("Eliminar proxy", Icons.Filled.Assignment, "Eliminar proxy"),
        Destino("Cargando DNSLog", Icons.Filled.Assignment, "Cargando DNSLog"),
        Destino("JEPA sin modelo", Icons.Filled.Assignment, "JEPA sin modelo"),
        Destino("Crear grupo proxies", Icons.Filled.Assignment, "Crear grupo proxies"),
        Destino("Regenerar dominio DNSLog", Icons.Filled.Assignment, "Regenerar dominio DNSLog"),
        Destino("Cargando JEPA", Icons.Filled.Assignment, "Cargando JEPA"),
        Destino("Panel sin tareas", Icons.Filled.Assignment, "Panel sin tareas"),
        Destino("Editar grupo proxies", Icons.Filled.Assignment, "Editar grupo proxies"),
        Destino("Configurar modelo JEPA", Icons.Filled.Assignment, "Configurar modelo JEPA"),
        Destino("Cargando Panel 216", Icons.Filled.Assignment, "Cargando Panel 216"),
        Destino("Panel SSRF sin reglas", Icons.Filled.Assignment, "Panel SSRF sin reglas"),
        Destino("Eliminar grupo proxies", Icons.Filled.Assignment, "Eliminar grupo proxies"),
        Destino("Nueva regla de ruido", Icons.Filled.Assignment, "Nueva regla de ruido"),
        Destino("Cargando SSRF", Icons.Filled.Assignment, "Cargando SSRF"),
        Destino("Frontera sin reglas", Icons.Filled.Assignment, "Frontera sin reglas"),
        Destino("Editar regla de ruido", Icons.Filled.Assignment, "Editar regla de ruido"),
        Destino("Nueva regla SSRF", Icons.Filled.Assignment, "Nueva regla SSRF"),
        Destino("Cargando Frontera", Icons.Filled.Assignment, "Cargando Frontera"),
        Destino("Intenciones sin intenciones", Icons.Filled.Assignment, "Intenciones sin intenciones"),
        Destino("Editar regla SSRF", Icons.Filled.Assignment, "Editar regla SSRF"),
        Destino("Definir frontera de alcance", Icons.Filled.Assignment, "Definir frontera de alcance"),
        Destino("Cargando Intenciones", Icons.Filled.Assignment, "Cargando Intenciones"),
        Destino("Panel listo para empezar", Icons.Filled.Assignment, "Panel listo para empezar"),
        Destino("Nueva intención", Icons.Filled.Assignment, "Nueva intención"),
        Destino("Eliminar regla SSRF", Icons.Filled.Assignment, "Eliminar regla SSRF"),
        Destino("Cargando Panel tokens", Icons.Filled.Assignment, "Cargando Panel tokens"),
        Destino("Sin anfitriones", Icons.Filled.Assignment, "Sin anfitriones"),
        Destino("Editar intención", Icons.Filled.Assignment, "Editar intención"),
        Destino("Eliminar regla de ruido", Icons.Filled.Assignment, "Eliminar regla de ruido"),
        Destino("Cargando Anfitriones", Icons.Filled.Assignment, "Cargando Anfitriones"),
        Destino("Sin ganchos", Icons.Filled.Assignment, "Sin ganchos"),
        Destino("Añadir anfitrión", Icons.Filled.Assignment, "Añadir anfitrión"),
        Destino("Eliminar intención", Icons.Filled.Assignment, "Eliminar intención"),
        Destino("Cargando Ganchos", Icons.Filled.Assignment, "Cargando Ganchos"),
        Destino("Sin actividad reglas", Icons.Filled.Assignment, "Sin actividad reglas"),
        Destino("Editar anfitrión", Icons.Filled.Assignment, "Editar anfitrión"),
        Destino("Crear gancho de tráfico", Icons.Filled.Assignment, "Crear gancho de tráfico"),
        Destino("Cargando reglas tráfico", Icons.Filled.Assignment, "Cargando reglas tráfico"),
        Destino("Vacío paridad servidor", Icons.Filled.Assignment, "Vacío paridad servidor"),
        Destino("Editar gancho de tráfico", Icons.Filled.Assignment, "Editar gancho de tráfico"),
        Destino("Eliminar anfitrión", Icons.Filled.Assignment, "Eliminar anfitrión"),
        Destino("Panel paridad cargando", Icons.Filled.Assignment, "Panel paridad cargando"),
        Destino("Destinos sin datos", Icons.Filled.Assignment, "Destinos sin datos"),
        Destino("Nueva regla de tráfico", Icons.Filled.Assignment, "Nueva regla de tráfico"),
        Destino("Eliminar gancho tráfico", Icons.Filled.Assignment, "Eliminar gancho tráfico"),
        Destino("Cargando Local destinos", Icons.Filled.Assignment, "Cargando Local destinos"),
        Destino("Panel vacío local", Icons.Filled.Assignment, "Panel vacío local"),
        Destino("Editar regla de tráfico", Icons.Filled.Assignment, "Editar regla de tráfico"),
        Destino("Eliminar regla tráfico", Icons.Filled.Assignment, "Eliminar regla tráfico"),
        Destino("Cargando caché local", Icons.Filled.Assignment, "Cargando caché local"),
        Destino("Panel vacío cola", Icons.Filled.Assignment, "Panel vacío cola"),
        Destino("Limpiar caché local", Icons.Filled.Assignment, "Limpiar caché local"),
        Destino("Descartar cola local", Icons.Filled.Assignment, "Descartar cola local"),
        Destino("Cargando cola local", Icons.Filled.Assignment, "Cargando cola local"),
        Destino("Extractor APK vacío", Icons.Filled.Assignment, "Extractor APK vacío"),
        Destino("Elegir archivo APK", Icons.Filled.Assignment, "Elegir archivo APK"),
        Destino("Confirmar envío cola", Icons.Filled.Assignment, "Confirmar envío cola"),
        Destino("Cargando extractor APK", Icons.Filled.Assignment, "Cargando extractor APK"),
        Destino("Panel sin resultados", Icons.Filled.Assignment, "Panel sin resultados"),
        Destino("Definir alcance local", Icons.Filled.Assignment, "Definir alcance local"),
        Destino("Resultado extractor APK", Icons.Filled.Assignment, "Resultado extractor APK"),
        Destino("Cargando entorno análisis", Icons.Filled.Assignment, "Cargando entorno análisis"),
        Destino("Panel LLM sin clave", Icons.Filled.Assignment, "Panel LLM sin clave"),
        Destino("Guardar clave LLM API", Icons.Filled.Assignment, "Guardar clave LLM API"),
        Destino("Eliminar alcance local", Icons.Filled.Assignment, "Eliminar alcance local"),
        Destino("Cargando LLM API local", Icons.Filled.Assignment, "Cargando LLM API local"),
        Destino("Sin actividad servidor", Icons.Filled.Assignment, "Sin actividad servidor"),
        Destino("Borrar clave LLM API", Icons.Filled.Assignment, "Borrar clave LLM API"),
        Destino("Grupo funciones", Icons.Filled.Assignment, "Grupo funciones"),
        Destino("Cargando funciones servidor", Icons.Filled.Assignment, "Cargando funciones servidor"),
        Destino("Operación servidor", Icons.Filled.Assignment, "Operación servidor"),
        Destino("Confirmar operación", Icons.Filled.Assignment, "Confirmar operación"),
        Destino("Resultado operación", Icons.Filled.Assignment, "Resultado operación"),
        Destino("Error operación servidor", Icons.Filled.Assignment, "Error operación servidor"),
        Destino("Confirmar borrado servidor", Icons.Filled.Assignment, "Confirmar borrado servidor"),
        Destino("Parámetros inválidos", Icons.Filled.Assignment, "Parámetros inválidos"),
        Destino("Sin conexión operación", Icons.Filled.Assignment, "Sin conexión operación"),
        Destino("Tareas en lote 284", Icons.Filled.Assignment, "Tareas en lote 284"),
        Destino("Conversaciones avanzadas 285", Icons.Filled.Assignment, "Conversaciones avanzadas 285"),
        Destino("Agentes avanzados 286", Icons.Filled.Assignment, "Agentes avanzados 286"),
        Destino("Tráfico avanzado", Icons.Filled.Assignment, "Tráfico avanzado"),
        Destino("Avanzado operaciones", Icons.Filled.Assignment, "Avanzado operaciones"),
        Destino("Hallazgos 289", Icons.Filled.Assignment, "Hallazgos 289"),
        Destino("Intercepción avanzada", Icons.Filled.Assignment, "Intercepción avanzada"),
        Destino("Modelos 291", Icons.Filled.Assignment, "Modelos 291"),
        Destino("Alcance autorizado", Icons.Filled.Assignment, "Alcance autorizado"),
        Destino("Hola, equipo", Icons.Filled.Assignment, "Hola, equipo"),
        Destino("Subidas por trozos", Icons.Filled.Assignment, "Subidas por trozos"),
        Destino("Activos en lote", Icons.Filled.Assignment, "Activos en lote"),
        Destino("Herramientas propias", Icons.Filled.Assignment, "Herramientas propias"),
        Destino("Navegador 297", Icons.Filled.Assignment, "Navegador 297"),
        Destino("Chat 298", Icons.Filled.Assignment, "Chat 298"),
        Destino("Visibilidad", Icons.Filled.Assignment, "Visibilidad"),
        Destino("Espacio de trabajo 300", Icons.Filled.Assignment, "Espacio de trabajo 300"),
        Destino("Sesión activa", Icons.Filled.Assignment, "Sesión activa"),
        Destino("Limpieza servidor", Icons.Filled.Assignment, "Limpieza servidor"),
        Destino("Sincronización", Icons.Filled.Assignment, "Sincronización"),
        Destino("Grupo proxies", Icons.Filled.Assignment, "Grupo proxies"),
        Destino("Más 305", Icons.Filled.Assignment, "Más 305"),
        Destino("Categorías 306", Icons.Filled.Assignment, "Categorías 306"),
        Destino("Tareas 307", Icons.Filled.Assignment, "Tareas 307"),
        Destino("Error panel", Icons.Filled.Assignment, "Error panel"),
        Destino("Error tareas", Icons.Filled.Assignment, "Error tareas"),
        Destino("Error Chat", Icons.Filled.Assignment, "Error Chat"),
        Destino("Panel error agentes", Icons.Filled.Assignment, "Panel error agentes"),
        Destino("Herramientas error", Icons.Filled.Assignment, "Herramientas error"),
        Destino("Error MCP", Icons.Filled.Assignment, "Error MCP"),
        Destino("Habilidades error", Icons.Filled.Assignment, "Habilidades error"),
        Destino("Error Modelos LLM", Icons.Filled.Assignment, "Error Modelos LLM"),
        Destino("Aprobaciones error", Icons.Filled.Assignment, "Aprobaciones error"),
        Destino("Registros error", Icons.Filled.Assignment, "Registros error"),
        Destino("Notificaciones error", Icons.Filled.Assignment, "Notificaciones error"),
        Destino("Error sincronización panel", Icons.Filled.Assignment, "Error sincronización panel"),
        Destino("Error espacio trabajo", Icons.Filled.Assignment, "Error espacio trabajo"),
        Destino("Tokens de exploración", Icons.Filled.BarChart, "Uso y presupuesto de tokens")
    ))
)

// Imagen 013 Mas: buscar grupos, secciones Trabajos/Gestion/Inteligencia/
// Sistema con filas en una tarjeta, insignias y version. Destinos reales del
// original; cada uno abre su apartado o declara su turno sin fingirlo.
@Composable
fun PantallaMas(remoto: Boolean, irA: (String) -> Unit, cambiarEntorno: () -> Unit) {
    var destinoAbierto by remember { mutableStateOf<Destino?>(null) }
    var buscar by remember { mutableStateOf("") }
    val secciones = listOf(
        "TRABAJOS" to listOf("Panel", "Chat"),
        "GESTIÓN" to listOf("Tareas", "Hallazgos", "Activos", "Sincronización de activos", "Espacio de trabajo", "Empresas", "Categorías de tarea", "Plantillas de tarea", "Uso de tokens"),
        "INTELIGENCIA" to listOf("Tráfico", "Navegador", "Grabación LLM", "Modelos LLM", "Agentes", "Habilidades", "Herramientas", "MCP", "Ejecución de herramientas"),
        "SISTEMA" to listOf("Conversaciones", "Agentes avanzados", "Ajustes y paridad", "Cambiar contraseña", "Local en este teléfono", "Caché local", "Cola local cifrada", "Extractor de superficie APK", "Alcance local", "LLM por API", "JEPA", "Política de reintentos", "Contexto LLM", "Ruido de tráfico", "SSRF Protección", "Frontera de exploración", "Intenciones de exploración", "Tokens de exploración", "Anfitriones", "Ganchos de tráfico", "Reglas de tráfico", "Crear empresa", "Editar empresa", "Crear categoría", "Nueva regla de intercepción", "Reglas de intercepción", "Intercepción de activos", "Registros de aprobación", "Notificaciones", "Bot de chat", "Registros", "Auditoría", "Puerta de objetivo", "DNSLog", "Grupo de proxies", "Ajustes del sistema", "Cargando Panel", "Error del servidor", "Sesión revocada", "Tráfico captura desactivada", "Navegador desactivado", "Sincronización sin configurar", "Cobertura desactivada", "Vacío general", "Tareas en lote", "Objetivos de tarea", "Restricciones de tarea", "Editar empresa detalle", "Añadir proxy grupo", "Conversaciones avanzadas", "Agentes por dentro", "Cargando Tareas", "Tareas vacío", "Error de hallazgos", "Cargando Activos", "Panel vacío", "Error de tráfico", "Editar perfil", "Editar servidor MCP", "Cargando hallazgos", "Chat vacío", "Editar habilidad", "Eliminar tarea", "Sin actividad", "Error de activos", "Editar canal", "Eliminar activo", "Cargando Tráfico", "Panel vacío general", "Editar regla intercepción", "Eliminar credencial", "Cargando actualización", "Sin registros", "Editar categoría", "Eliminar plantilla", "Cargando Registros", "Todo listo", "Editar plantilla", "Eliminar agente", "Cargando Notificaciones", "Vacío habilidades", "Editar agente", "Eliminar servidor MCP", "Cargando Habilidades", "Vacío herramientas", "Editar herramienta propia", "Eliminar perfil LLM", "Cargando Herramientas", "MCP sin servidores", "Editar regla activos", "Eliminar habilidad", "Cargando MCP", "Modelos LLM sin perfiles", "Editar empresa 150", "Eliminar herramienta", "Cargando Modelos LLM", "Panel sin actividad", "Crear categoría 154", "Eliminar empresa", "Cargando agentes", "Panel sin credenciales", "Crear plantilla", "Eliminar categoría", "Cargando Credenciales", "Espacio sin archivos", "Crear agente", "Eliminar regla intercepción", "Cargando espacio", "Navegador sin sesiones", "Crear perfil LLM 166", "Eliminar regla activa", "Cargando Navegador", "Grabación sin grabaciones", "Crear canal notificación", "Eliminar canal notificación", "Cargando Grabación LLM", "Panel sin datos", "Crear servidor MCP 174", "Archivar tarea", "Cargando Bot chat", "Panel vacío 177", "Pausar tarea", "Exportar informe", "Cargando Ajustes", "Empresas sin empresas", "Reanudar tarea", "Exportar tráfico", "Cargando Empresas", "Panel aún sin actividad", "Detener tarea", "Exportar hallazgos", "Cargando categorías", "Panel vacío plantillas", "Retestear hallazgo", "Importar activos", "Cargando Plantillas", "Panel vacío sin tokens", "Profundizar hallazgo", "Añadir activo", "Cargando Tokens", "Auditoría sin registros", "Crear token", "Editar activo", "Cargando Auditoría", "Proxies sin grupos", "Revocar token", "Añadir credencial", "Cargando Proxies", "DNSLog sin registros", "Editar credencial", "Eliminar proxy", "Cargando DNSLog", "JEPA sin modelo", "Crear grupo proxies", "Regenerar dominio DNSLog", "Cargando JEPA", "Panel sin tareas", "Editar grupo proxies", "Configurar modelo JEPA", "Cargando Panel 216", "Panel SSRF sin reglas", "Eliminar grupo proxies", "Nueva regla de ruido", "Cargando SSRF", "Frontera sin reglas", "Editar regla de ruido", "Nueva regla SSRF", "Cargando Frontera", "Intenciones sin intenciones", "Editar regla SSRF", "Definir frontera de alcance", "Cargando Intenciones", "Panel listo para empezar", "Nueva intención", "Eliminar regla SSRF", "Cargando Panel tokens", "Sin anfitriones", "Editar intención", "Eliminar regla de ruido", "Cargando Anfitriones", "Sin ganchos", "Añadir anfitrión", "Eliminar intención", "Cargando Ganchos", "Sin actividad reglas", "Editar anfitrión", "Crear gancho de tráfico", "Cargando reglas tráfico", "Vacío paridad servidor", "Editar gancho de tráfico", "Eliminar anfitrión", "Panel paridad cargando", "Destinos sin datos", "Nueva regla de tráfico", "Eliminar gancho tráfico", "Cargando Local destinos", "Panel vacío local", "Editar regla de tráfico", "Eliminar regla tráfico", "Cargando caché local", "Panel vacío cola", "Limpiar caché local", "Descartar cola local", "Cargando cola local", "Extractor APK vacío", "Elegir archivo APK", "Confirmar envío cola", "Cargando extractor APK", "Panel sin resultados", "Definir alcance local", "Resultado extractor APK", "Cargando entorno análisis", "Panel LLM sin clave", "Guardar clave LLM API", "Eliminar alcance local", "Cargando LLM API local", "Sin actividad servidor", "Borrar clave LLM API", "Grupo funciones", "Cargando funciones servidor", "Operación servidor", "Confirmar operación", "Resultado operación", "Error operación servidor", "Confirmar borrado servidor", "Parámetros inválidos", "Sin conexión operación", "Tareas en lote 284", "Conversaciones avanzadas 285", "Agentes avanzados 286", "Tráfico avanzado", "Avanzado operaciones", "Hallazgos 289", "Intercepción avanzada", "Modelos 291", "Alcance autorizado", "Hola, equipo", "Subidas por trozos", "Activos en lote", "Herramientas propias", "Navegador 297", "Chat 298", "Visibilidad", "Espacio de trabajo 300", "Sesión activa", "Limpieza servidor", "Sincronización", "Grupo proxies", "Más 305", "Categorías 306", "Tareas 307", "Error panel", "Error tareas", "Error Chat", "Panel error agentes", "Herramientas error", "Error MCP", "Habilidades error", "Error Modelos LLM", "Aprobaciones error", "Registros error", "Notificaciones error", "Error sincronización panel", "Error espacio trabajo")
    )
    val porNombre = GRUPOS.flatMap { it.destinos }.associateBy { it.nombre }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Más", fontSize = 32.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Accede a todas las secciones de tu espacio de trabajo.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                Insignia("v0.1.0", Colores.Morado, Colores.LilaActivo)
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(buscar, { buscar = it }, singleLine = true,
                placeholder = { Text("Buscar grupos…", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.Morado,
                    unfocusedBorderColor = Colores.Borde,
                    focusedContainerColor = androidx.compose.ui.graphics.Color.White,
                    unfocusedContainerColor = androidx.compose.ui.graphics.Color.White))
            Spacer(Modifier.height(12.dp))
            Tarjeta(Modifier.fillMaxWidth(), alTocar = cambiarEntorno) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.SwapHoriz, Colores.Morado, Colores.LilaActivo, 42)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Cambiar entorno", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text(if (remoto) "Ahora: Servidor remoto" else "Ahora: Local",
                            color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
                }
            }
            secciones.forEach { (seccion, nombres) ->
                val visibles = nombres.mapNotNull { porNombre[it] }
                    .filter { buscar.isBlank() || it.nombre.contains(buscar, true) }
                if (visibles.isEmpty()) return@forEach
                Spacer(Modifier.height(20.dp))
                Text(seccion, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    color = Colores.TextoSecundario, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                Tarjeta(Modifier.fillMaxWidth()) {
                    visibles.forEachIndexed { idx, destino ->
                        Row(Modifier.fillMaxWidth().clickable {
                            when (destino.nombre) {
                                "Panel", "Tareas", "Hallazgos", "Activos", "Tráfico", "Chat",
                                "Modelos LLM", "Agentes", "Ejecución de herramientas", "Ajustes del sistema", "Habilidades", "Herramientas", "MCP", "Grabación LLM", "Navegador", "Espacio de trabajo", "Sincronización de activos", "Reglas de intercepción", "Intercepción de activos", "Bot de chat", "Empresas", "Categorías de tarea", "Plantillas de tarea", "Uso de tokens", "Auditoría", "Puerta de objetivo", "DNSLog", "Grupo de proxies", "Conversaciones", "Agentes avanzados", "Ajustes y paridad", "Cambiar contraseña", "Local en este teléfono", "Caché local", "Cola local cifrada", "Extractor de superficie APK", "Alcance local", "LLM por API", "JEPA", "Política de reintentos", "Contexto LLM", "Ruido de tráfico", "SSRF Protección", "Frontera de exploración", "Intenciones de exploración", "Tokens de exploración", "Anfitriones", "Ganchos de tráfico", "Reglas de tráfico", "Crear empresa", "Editar empresa", "Crear categoría", "Nueva regla de intercepción", "Cargando Panel", "Error del servidor", "Sesión revocada", "Tráfico captura desactivada", "Navegador desactivado", "Sincronización sin configurar", "Cobertura desactivada", "Vacío general", "Tareas en lote", "Objetivos de tarea", "Restricciones de tarea", "Editar empresa detalle", "Añadir proxy grupo", "Conversaciones avanzadas", "Agentes por dentro", "Cargando Tareas", "Tareas vacío", "Error de hallazgos", "Cargando Activos", "Panel vacío", "Error de tráfico", "Editar perfil", "Editar servidor MCP", "Cargando hallazgos", "Chat vacío", "Editar habilidad", "Eliminar tarea", "Sin actividad", "Error de activos", "Editar canal", "Eliminar activo", "Cargando Tráfico", "Panel vacío general", "Editar regla intercepción", "Eliminar credencial", "Cargando actualización", "Sin registros", "Editar categoría", "Eliminar plantilla", "Cargando Registros", "Todo listo", "Editar plantilla", "Eliminar agente", "Cargando Notificaciones", "Vacío habilidades", "Editar agente", "Eliminar servidor MCP", "Cargando Habilidades", "Vacío herramientas", "Editar herramienta propia", "Eliminar perfil LLM", "Cargando Herramientas", "MCP sin servidores", "Editar regla activos", "Eliminar habilidad", "Cargando MCP", "Modelos LLM sin perfiles", "Editar empresa 150", "Eliminar herramienta", "Cargando Modelos LLM", "Panel sin actividad", "Crear categoría 154", "Eliminar empresa", "Cargando agentes", "Panel sin credenciales", "Crear plantilla", "Eliminar categoría", "Cargando Credenciales", "Espacio sin archivos", "Crear agente", "Eliminar regla intercepción", "Cargando espacio", "Navegador sin sesiones", "Crear perfil LLM 166", "Eliminar regla activa", "Cargando Navegador", "Grabación sin grabaciones", "Crear canal notificación", "Eliminar canal notificación", "Cargando Grabación LLM", "Panel sin datos", "Crear servidor MCP 174", "Archivar tarea", "Cargando Bot chat", "Panel vacío 177", "Pausar tarea", "Exportar informe", "Cargando Ajustes", "Empresas sin empresas", "Reanudar tarea", "Exportar tráfico", "Cargando Empresas", "Panel aún sin actividad", "Detener tarea", "Exportar hallazgos", "Cargando categorías", "Panel vacío plantillas", "Retestear hallazgo", "Importar activos", "Cargando Plantillas", "Panel vacío sin tokens", "Profundizar hallazgo", "Añadir activo", "Cargando Tokens", "Auditoría sin registros", "Crear token", "Editar activo", "Cargando Auditoría", "Proxies sin grupos", "Revocar token", "Añadir credencial", "Cargando Proxies", "DNSLog sin registros", "Editar credencial", "Eliminar proxy", "Cargando DNSLog", "JEPA sin modelo", "Crear grupo proxies", "Regenerar dominio DNSLog", "Cargando JEPA", "Panel sin tareas", "Editar grupo proxies", "Configurar modelo JEPA", "Cargando Panel 216", "Panel SSRF sin reglas", "Eliminar grupo proxies", "Nueva regla de ruido", "Cargando SSRF", "Frontera sin reglas", "Editar regla de ruido", "Nueva regla SSRF", "Cargando Frontera", "Intenciones sin intenciones", "Editar regla SSRF", "Definir frontera de alcance", "Cargando Intenciones", "Panel listo para empezar", "Nueva intención", "Eliminar regla SSRF", "Cargando Panel tokens", "Sin anfitriones", "Editar intención", "Eliminar regla de ruido", "Cargando Anfitriones", "Sin ganchos", "Añadir anfitrión", "Eliminar intención", "Cargando Ganchos", "Sin actividad reglas", "Editar anfitrión", "Crear gancho de tráfico", "Cargando reglas tráfico", "Vacío paridad servidor", "Editar gancho de tráfico", "Eliminar anfitrión", "Panel paridad cargando", "Destinos sin datos", "Nueva regla de tráfico", "Eliminar gancho tráfico", "Cargando Local destinos", "Panel vacío local", "Editar regla de tráfico", "Eliminar regla tráfico", "Cargando caché local", "Panel vacío cola", "Limpiar caché local", "Descartar cola local", "Cargando cola local", "Extractor APK vacío", "Elegir archivo APK", "Confirmar envío cola", "Cargando extractor APK", "Panel sin resultados", "Definir alcance local", "Resultado extractor APK", "Cargando entorno análisis", "Panel LLM sin clave", "Guardar clave LLM API", "Eliminar alcance local", "Cargando LLM API local", "Sin actividad servidor", "Borrar clave LLM API", "Grupo funciones", "Cargando funciones servidor", "Operación servidor", "Confirmar operación", "Resultado operación", "Error operación servidor", "Confirmar borrado servidor", "Parámetros inválidos", "Sin conexión operación", "Tareas en lote 284", "Conversaciones avanzadas 285", "Agentes avanzados 286", "Tráfico avanzado", "Avanzado operaciones", "Hallazgos 289", "Intercepción avanzada", "Modelos 291", "Alcance autorizado", "Hola, equipo", "Subidas por trozos", "Activos en lote", "Herramientas propias", "Navegador 297", "Chat 298", "Visibilidad", "Espacio de trabajo 300", "Sesión activa", "Limpieza servidor", "Sincronización", "Grupo proxies", "Más 305", "Categorías 306", "Tareas 307", "Error panel", "Error tareas", "Error Chat", "Panel error agentes", "Herramientas error", "Error MCP", "Habilidades error", "Error Modelos LLM", "Aprobaciones error", "Registros error", "Notificaciones error", "Error sincronización panel", "Error espacio trabajo" -> irA(destino.nombre)
                                "Registros de aprobación" -> irA("Aprobaciones")
                                else -> destinoAbierto = destino
                            }
                        }.padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconoEnCaja(destino.icono, Colores.Morado, Colores.LilaActivo, 40)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(destino.nombre, fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp, color = Colores.Texto)
                                Text(destino.descripcion, color = Colores.TextoSecundario, fontSize = 11.sp)
                            }
                            Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
                        }
                        if (idx < visibles.lastIndex)
                            HorizontalDivider(color = Colores.Borde, thickness = 0.7.dp)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("ARTEX v0.1.0 · Seguridad Ofensiva", color = Colores.TextoSecundario,
                fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(20.dp))
        }
    }
    destinoAbierto?.let { destino ->
        AlertDialog(
            onDismissRequest = { destinoAbierto = null },
            title = { Text(destino.nombre) },
            text = {
                Column {
                    Text(destino.descripcion, color = Colores.TextoSecundario)
                    Spacer(Modifier.height(10.dp))
                    Proximamente(
                        if (remoto) "Apartado en reconstrucción píxel por píxel desde su imagen; su operación real del servidor se conecta en su turno, sin fingirla."
                        else "Este apartado requiere tu servidor ARTEX Linux; en Local no se finge su función."
                    )
                }
            },
            confirmButton = { TextButton(onClick = { destinoAbierto = null }) { Text("Cerrar") } }
        )
    }
}
