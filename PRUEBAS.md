# Registro de validación

La rama de desarrollo no constituye una versión estable. La [primera ejecución de integración](https://github.com/Mundial-45/Mundi-Tube-TV/actions/runs/51921137726) completó el test Java, la preparación desde cero y assembleStstableRelease. No utilizó secretos ni publicó una versión.

| Área | Estado | Alcance |
|---|---|---|
| DSP en JVM | Completada y probada para los casos indicados | PCM16 mono y estéreo, 44,1 y 48 kHz, copia exacta, número de muestras, picos, mono, balance y respuesta a 80 y 2200 Hz |
| Identidad y compatibilidad | Implementada pendiente de prueba física | Paquete propio, icono, banner, API 26 y dos ABI ARM. Pendiente comparación visual con IPTV |
| Interfaz TV | Parcialmente implementada | Base Leanback, foco, escalado y organización heredados. Falta validar secciones exactas, accesibilidad y RTL |
| Vídeo y cuenta | Implementada pendiente de prueba física | Funciones heredadas sin verificación contra servicios en vivo |
| Audio | Implementada pendiente de prueba física | Panel, compresión, bandas, ganancia, volumen automático, perfiles y retardo heredado |
| Separación | Pendiente | Estimación neuronal de voz disponible. Pendiente separar efectos y música entre sí y medir sincronía en televisor |
| Ajustes y copias | Parcialmente implementada | Panel, diagnóstico y selección de perfiles para copia. Falta verificar ida y vuelta |
| Estabilidad | Pendiente | Memoria, carga, recuperación y sincronización con contenido real |
| Distribución | Parcialmente implementada | Compilación automatizada. Pendientes firma, instalación y actualización |

## Matriz de aceptación pendiente

Registrar fecha, commit, versionCode, ABI, versión Android y resultado de cada prueba. No copiar tokens, códigos de autorización ni datos de cuenta a los informes.

- Emulador Android 8 · consultar los resultados de 0.1.4 al final. Usar imagen compatible con las bibliotecas ARM. Comprobar arranque desde Leanback, recorrido completo con cruceta, OK, Atrás, búsqueda y rotación de idiomas, incluido RTL.
- Televisor físico · no ejecutado. En TCL Android 8 y un segundo dispositivo que cubra la ABI restante, instalar el APK firmado específico y después el universal con versión superior. Verificar coexistencia con SmartTube e IPTV, datos, favoritos y perfiles después de cerrar y reiniciar.
- Con una cuenta de prueba autorizada comprobar vinculación y cierre de sesión, suscripciones, listas, historial, favoritos, Ver más tarde, voz, texto y directos. Revisar publicidad y segmentos conocidos de SponsorBlock con la opción activa e inactiva.
- Reproducir vídeos con subtítulos y varias pistas, alternar velocidad, pausa, saltos, anterior, siguiente, reproducción automática, reanudación, códecs, calidad automática y resoluciones de 720p a 4K según soporte. Interrumpir y recuperar la conexión.
- Escuchar voz y fondo con cada perfil, comprobar cambios mientras sigue el vídeo, salida directa, mono, balance, retardo, persistencia, sustitución y borrado. Comparar sincronía labial al inicio y tras 30 minutos. Medir memoria con adb shell dumpsys meminfo com.mundi.tubetv y registrar cuadros perdidos y CPU. Repetir apertura y cierre del panel.
- Exportar, modificar y restaurar ajustes. Verificar contenido del diagnóstico. Comprobar certificados de los tres APK frente al APK IPTV, SHA256SUMS, actualizador y conservación de datos antes de aprobar la publicación.

## Evidencia 0.1.4

- [Compilación ARM](https://github.com/Mundial-45/Mundi-Tube-TV/actions/runs/51923587559) de a3fe30e. Tres salidas de release. Verificados el paquete, la versión, el mínimo de API y el certificado con las herramientas del SDK 35.0.0. Misma huella que el APK Lite firmado de IPTV 0.1.33.
- Pruebas Java locales con las dos velocidades de muestreo y con reducción de señal lateral al 0, 50 y 100 %. A igual señal en ambos canales se conservó el centro. Con señales opuestas se obtuvo la atenuación esperada.
- BenchAudio procesó 180 000 bloques de 10 ms a 48 kHz en 6649 ms en el servidor JVM. No hubo variación del número de muestras. No mide la latencia audiovisual ni el consumo del TCL.

| Petición | Situación en la versión preliminar |
|---|---|
| Búsqueda por texto y voz, historial, suscripciones, listas y cuenta | Heredado. Inicio de sesión y servicios externos sin probar |
| Directos, calidad, códecs, subtítulos, velocidad, pistas y reanudación | Heredado. Pendiente reproducción real y medición de sincronía |
| Publicidad y SponsorBlock | Heredado. No se garantiza el comportamiento del servicio |
| Panel lateral, balance, ganancia, compresión, limitación, mono, graves, medios y agudos | Implementado, validación de señal en Java. Interacción durante reproducción pendiente |
| Perfiles por canal, vídeo, tipo y global | Implementado. Persistencia y exportación en dispositivo pendientes |
| Música y efectos independientes, separación avanzada y compensación automática | Pendiente. Las bandas y la señal lateral no son fuentes aisladas |
| Firma permanente, tres APK, sumas y distribución preliminar | Completada y probada para 0.1.4. Descargas comparadas byte a byte |
| Actualizaciones estables y restauración en TCL | Pendiente. No hay publicación estable |

### Android 8 en emulador x86

[Compilación x86](https://github.com/Mundial-45/Mundi-Tube-TV/actions/runs/51923789491) y [resultado con ADB](https://github.com/Mundial-45/Mundi-Tube-TV/actions/runs/51924924158). Se instaló la variante de ensayo 0.1.2 y después 0.1.4 mediante instalación de reemplazo. Se conservaron identificador de instalación, fecha inicial y una preferencia de AppOps. No se comprobó la persistencia de un perfil concreto. Android mostró inicialmente la ayuda del modo inmersivo. El ensayo final la gestionó y verificó la presencia de BrowseActivity y al menos dos posiciones de foco distintas tras enviar flechas. Se enviaron OK y Atrás. El proceso seguía activo tras OK. PSS final de 106237 KiB con el emulador en orientación horizontal. No extrapolar a ARM, reproducción prolongada o navegación de todos los menús. El ensayo no utilizó cuentas privadas.

## 0.1.5

[Compilación ARM](https://github.com/Mundial-45/Mundi-Tube-TV/actions/runs/51936946229) y [ensayo instrumentado API 26](https://github.com/Mundial-45/Mundi-Tube-TV/actions/runs/51937407718). Variante de prueba x86 con código adicional únicamente para el emulador. Instalación de 0.1.4 y actualización con adb install -r a 0.1.5 conservando identificador y hora inicial. Se guardó una asociación personalizada, se inició un segundo proceso de instrumentación y se comprobó su contenido después de modificar el ajuste general. Se verificó la vuelta al perfil manual en otro vídeo.

Con un WAV sintético de 48 kHz se observó recepción de PCM en MundiProcessor, se cambió de perfil y se comprobó que la marca de recepción siguió avanzando. No hubo escucha física. El selector distinguió versiones estables, preliminares y borradores en datos de prueba y evitó ofrecer la misma versión. Se comprobó la generación de una URI privada del proveedor. Falta validar la descarga y el diálogo final de instalación dentro de la aplicación con una versión superior real. No se probaron YouTube con cuenta, un televisor físico ni audio en ARM.

## 0.1.6

- [Compilación ARM](https://github.com/Mundial-45/Mundi-Tube-TV/actions/runs/51940378301). Se verificó el certificado de cada archivo firmado y la identidad com.mundi.tubetv con versionCode 6.
- En la JVM se midieron las diez frecuencias centrales a −12, 0 y +12 dB con error inferior a 0,1 dB por banda aislada. El ensayo BenchAudio con argumento eq procesó 180 000 bloques estéreo de 10 ms a 48 kHz alternando las diez bandas en 9636 ms en el servidor. No hubo variación del número de muestras. El resultado no representa la CPU de un televisor.
- La política de pocos recursos usa RAM total de hasta 2048 MiB, límite de memoria por aplicación de hasta 96 MiB o indicación de RAM baja de Android. Se activa si se cumple cualquiera de las condiciones. El número de procesadores no activa el modo ligero por sí solo. No evalúa la capacidad para inferencia de IA.
- Aviso al inicio al entrar en la pantalla principal con foco, tras 7 segundos en modo ligero o 3,5 segundos en los demás casos. Intervalo de un día por comprobación satisfactoria, una hora ante error de red. La comprobación manual sigue disponible. El aviso no inicia automáticamente la descarga.
- [Actualización en API 26](https://github.com/Mundial-45/Mundi-Tube-TV/actions/runs/51940944869). En emulador x86 de 1512 MiB y dos núcleos se instaló la 0.1.5, se guardó un perfil y se reemplazó con la 0.1.6 mediante ADB. Coincidieron la identidad de instalación y los valores antiguos con bandas nuevas planas. Pasaron el modo ligero, el cambio de perfil durante un WAV generado y la lectura de diez bandas activas. PSS tras abrir la aplicación de 116766 KiB. La prueba no verifica la instalación desde el aviso, el ahorro relativo de RAM ni la claridad percibida de la voz. La validación en TCL físico sigue pendiente.

## Validación de voz sintética
En Linux x86_64, ci/TestSpeech.java comprueba el conteo de muestras con paquetes irregulares, el drenaje, el reinicio, la atenuación de un tono y la transparencia a 0 % y a 32 kHz. Para reproducir las medidas instala NumPy, SciPy y eSpeak y ejecuta desde la raíz

```sh
espeak -v es -w /tmp/voice.wav 'Cuando el volumen de la música sube demasiado, es difícil escuchar la conversación. Esta es una prueba para nuestra televisión.'
bash ci/measure.sh /tmp/voice.wav
```

En 0.1.11 con mezcla al 85 %, la proyección sobre la voz cambió entre −0,74 y −0,82 dB. La proyección del fondo bajó 5,66 dB para tonos sostenidos, 4,99 dB para tonos modulados y 13,75 dB para ruido sintético. Se midió en mono, sin ecualización adicional. Falta validar calidad subjetiva, latencia y coste en TCL Android 8 con vídeos reales.

En 0.1.12 se midió el recorrido Java y JNI en Linux con voz sintética española. Al máximo, 3 de 355 ventanas activas de 20 ms perdieron más de 10 dB frente a 24 en la anterior. Al 85 % pasó de cero a una. Al 85 %, la atenuación del fondo fue de 5,84 dB en tonos sostenidos, 4,51 en tonos modulados y 7,60 en ruido. La voz perdió entre 0,81 y 0,94 dB. La prueba mide niveles, sin evaluar comprensión oral ni separación musical real.

En TV, comparar el mismo diálogo con música a 0, 70, 85 y 100 %. Escuchar finales de frase, consonantes débiles y pausas. Comprobar directos largos, paginación y retardo con coma decimal. Pendientes las pruebas JUnit de SmartTube incorporadas en esta revisión.

## 0.1.13 — continuidad con voz árabe

Muestra sintética mono con eSpeak NG 1.52.0, voz ar a velocidad normal. Para comparar, ejecutar `bash ci/measure.sh /tmp/ar.wav` en cada versión con el mismo WAV de esta frase.

> هل تسمع صوتي بوضوح؟ خرج خالد في الصباح الباكر، وشاهد عصفوراً صغيراً على الشجرة. عندما ترتفع الموسيقى يصعب علينا سماع الحوار. أريد أن أسمع كل كلمة حتى نهاية الجملة.

De 710 ventanas activas de 20 ms de voz sola, las caídas superiores a 10 dB pasaron de 19 a 0 al máximo y de 2 a 0 al 85 %. En español se observaron 0 de 355 a ambos niveles. En la mezcla de voz árabe con tonos constantes al 85 %, la atenuación de los tonos pasó de 5,98 a 5,26 dB. La medida de energía no garantiza una voz natural. Pendiente escuchar diálogo real en TV.

## Motores de audio y comparación A/B

En Linux x86_64, la prueba Java/JNI comprobó que la salida A/B en modo Original
reproduce todas las muestras PCM en orden, también con paquetes irregulares,
drenaje y formatos mono y estéreo. La prueba incluye 44,1 kHz, 48 kHz y un
formato que debe pasar sin procesamiento.

En voz sintética se midió la proyección del fondo a 85 % con tonos sostenidos,
tonos modulados y ruido blanco. Las caídas se midieron sobre voz sola en
ventanas activas de 20 ms, tanto a 85 % como a 100 %.

| Idioma | Ventanas activas | Caídas mayores de 10 dB en ambos ajustes | Atenuación del fondo al 85 % |
| --- | ---: | ---: | ---: |
| Español | 355 | 0 | 4,16 a 6,42 dB |
| Árabe | 710 | 0 | 4,20 a 6,32 dB |
| Francés | 299 | 0 | 4,17 a 6,43 dB |
| Inglés | 337 | 0 | 4,29 a 6,41 dB |

Queda pendiente evaluar habla natural, artefactos, cambio de motor y A/B durante
la reproducción con mando, carga en ARMv7 y ARM64 y sincronización tras 30,
60 y 120 minutos. El ensayo sintético no sustituye esas pruebas.

## Comprobación básica de TV mediante ADB

Con una TV de pruebas conectada, ejecutar
`bash ci/tv-smoke.sh SERIAL /tmp/munditube-tv` desde la raíz.
La prueba reinicia MundiTube, registra el arranque en frío, envía pulsaciones
D-pad y guarda informes de memoria y tramas. Para comparar rendimiento,
usar el mismo televisor y repetir con ambas versiones. El informe de
tramas mide la interfaz. La prueba básica no verifica cada destino del foco
ni mide cuadros descartados por el decodificador de vídeo.
