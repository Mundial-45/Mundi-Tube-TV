# Registro de validación

La rama de desarrollo no constituye una versión estable. La [primera ejecución de integración](https://github.com/Mundial-45/Mundi-Tube-TV/actions/runs/51921137726) completó el test Java, la preparación desde cero y assembleStstableRelease. No utilizó secretos ni publicó una versión.

| Área | Estado | Alcance |
|---|---|---|
| DSP en JVM | Completada y probada para los casos indicados | PCM16 mono y estéreo, 44,1 y 48 kHz, copia exacta, número de muestras, picos, mono, balance y respuesta a 80 y 2200 Hz |
| Identidad y compatibilidad | Implementada pendiente de prueba física | Paquete propio, icono, banner, API 26 y dos ABI ARM. Pendiente comparación visual con IPTV |
| Interfaz TV | Parcialmente implementada | Base Leanback, foco, escalado y organización heredados. Falta validar secciones exactas, accesibilidad y RTL |
| Vídeo y cuenta | Implementada pendiente de prueba física | Funciones heredadas sin verificación contra servicios en vivo |
| Audio | Implementada pendiente de prueba física | Panel, compresión, bandas, ganancia, volumen automático, perfiles y retardo heredado |
| Separación | Pendiente | Sin inferencia, selección automática de modelo ni compensación de latencia |
| Ajustes y copias | Parcialmente implementada | Panel, diagnóstico y selección de perfiles para copia. Falta verificar ida y vuelta |
| Estabilidad | Pendiente | Memoria, carga, recuperación y sincronización con contenido real |
| Distribución | Parcialmente implementada | Compilación automatizada. Pendientes firma, instalación y actualización |

## Matriz de aceptación pendiente

Registrar fecha, commit, versionCode, ABI, versión Android y resultado de cada prueba. No copiar tokens, códigos de autorización ni datos de cuenta a los informes.

- Emulador Android 8 · no ejecutado. Usar imagen compatible con las bibliotecas ARM. Comprobar arranque desde Leanback, recorrido completo con cruceta, OK, Atrás, búsqueda y rotación de idiomas, incluido RTL.
- Televisor físico · no ejecutado. En TCL Android 8 y un segundo dispositivo que cubra la ABI restante, instalar el APK firmado específico y después el universal con versión superior. Verificar coexistencia con SmartTube e IPTV, datos, favoritos y perfiles después de cerrar y reiniciar.
- Con una cuenta de prueba autorizada comprobar vinculación y cierre de sesión, suscripciones, listas, historial, favoritos, Ver más tarde, voz, texto y directos. Revisar publicidad y segmentos conocidos de SponsorBlock con la opción activa e inactiva.
- Reproducir vídeos con subtítulos y varias pistas, alternar velocidad, pausa, saltos, anterior, siguiente, reproducción automática, reanudación, códecs, calidad automática y resoluciones de 720p a 4K según soporte. Interrumpir y recuperar la conexión.
- Escuchar voz y fondo con cada perfil, comprobar cambios mientras sigue el vídeo, salida directa, mono, balance, retardo, persistencia, sustitución y borrado. Comparar sincronía labial al inicio y tras 30 minutos. Medir memoria con adb shell dumpsys meminfo com.mundi.tubetv y registrar cuadros perdidos y CPU. Repetir apertura y cierre del panel.
- Exportar, modificar y restaurar ajustes. Verificar contenido del diagnóstico. Comprobar certificados de los tres APK frente al APK IPTV, SHA256SUMS, actualizador y conservación de datos antes de aprobar la publicación.
