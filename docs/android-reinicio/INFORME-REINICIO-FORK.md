# ARTEX Android — reinicio desde cero en el fork Dujani/ARTEX

## Base auditada
- Fork creado por Dujani el 2026-12-28. Rama `artex-android-desde-cero` desde `main`
  `10acfe87c7cddaf46d98373726c32744036bea51`, más nuevo que el commit auditado antes
  (`865dc08`). Diferencias relevantes medidas en el main nuevo: catálogo de rutas
  **350** (antes 345): 151 GET, 121 POST, 39 DELETE, 25 PUT, 14 PATCH, contadas desde
  registros `s.handle(mux, ...)` más 7 de tráfico de hallazgo y 9 de preguntas
  laterales. Navegación web: 6 grupos y 23 destinos, sin cambio. 13 binarios en `cmd/`.
  Idiomas web: es, fr, id, pt-BR, tr, vi, zh-CN, zh-TW más inglés fuente.
- Referencia visual obligatoria: ZIP de 754 imágenes utilizables; inventario en
  `inventario-imagenes.csv` (754 filas). Colores medidos: fondo #F8F8FA en imagen 0002,
  token de tema #F8F7FA, morado #6B34DB, borde #E3E0EA. Clase visual E hasta medir
  captura real de emulador contra referencia; no se declara 1:1.

## Implementado en esta corrida (código nuevo, sin reutilizar lo borrado)
- Proyecto `artex-android/` Kotlin/Compose sin WebView, paquete provisional
  `com.dujani.artex`, versión 0.1.0-reinicio-fork, solo INTERNET y ACCESS_NETWORK_STATE,
  copias y tráfico en claro desactivados, logotipo original completo (asset base64
  decodificado en ejecución, porque la subida por conector es solo texto UTF-8).
- Selector Local/Remoto (imagen 0001), acceso real `POST /api/auth/login`, conexión
  directa sin proxy del sistema, TLS validado en remoto, sesión AES-256-GCM con clave
  Keystore, contraseña nunca guardada.
- Cabecera ARTEX / SEGURIDAD OFENSIVA, barra Panel/Tareas/Hallazgos/Activos/Más,
  Más con 6 grupos y 23 destinos separados, detalle de tarea con las 12 pestañas.
- Catálogo generado desde el código Go del fork: 350 rutas, cada una en su apartado,
  formulario campo a campo (parámetros obligatorios con campo propio y campos del
  cuerpo nombre=valor), diálogo de confirmación antes de escritura/borrado,
  reintentos solo GET, secretos redactados, aviso de duplicado sin Idempotency-Key.
- Panel con datos reales `GET /api/stats` o motivo exacto; Local honesto con
  PRÓXIMAMENTE en rojo y motivo donde exige servidor Linux/Docker/PostgreSQL/
  aislamiento/Chromium/Ghidra/JEPA. Extractor de superficie APK sin ejecutar.
- Motor 3D real OpenGL ES 2.0 dentro de la aplicación: malla con altura real,
  normales, luz difusa y especular, cámara con perspectiva, giro con el dedo y
  vista inicial. Demás motores nombrados en el informe: red HttpURLConnection con
  Proxy.NO_PROXY, SSE con reconexión 1/2/4 s en `Red.sse`.
- Pruebas JUnit escritas (catálogo 350, grupos/destinos/pestañas, redacción, JSON,
  token). Flujo GitHub Actions con KVM y capturas en emulador probado
  (`.github/workflows/artex-android-emulador.yml`) y guion de comparación
  SSIM/PSNR/MAE en `comparar-pixel.py`.

## Qué falló / pendiente exacto
- Compilación local: el wrapper se generó bien; `testDebugUnitTest assembleDebug`
  falló porque el proceso demonio de Gradle murió sin resultado y la aprobación de
  la acción expiró sin respuesta. No se reintentó sin aprobación. Sin APK en esta
  corrida, pruebas sin ejecutar, nada probado contra servidor real ni RedMagic.
- Comparación píxel por píxel: pendiente de la corrida de GitHub Actions en el fork
  (emulador KVM, capturas, medición y bucle de corrección pantalla por pantalla).
- Formularios con campos exactos por operación desde esquemas del servidor, SSE
  conectado a pantallas, caché/cola Local completas, preferencias/idiomas del
  original y comprobación de Dujani en su RedMagic: fases siguientes.
- Avisos AGPL-3.0: el código Android nuevo vive en el fork junto al original con su
  licencia; antes de distribuir APK, oferta de código fuente y atribuciones.
