# Motor de audio

La cadena predeterminada de DefaultAudioSink inserta MundiProcessor después de Sonic. Recibe PCM16 mono o estéreo. La salida directa codificada, multicanal y rutas de coma flotante pueden evitar la cadena. El panel indica si no hubo muestras recientes. No hay un modelo de separación activo.

DialogueDsp usa filtros de primer orden a 220, 950 y 4000 Hz y recompone cuatro bandas. El control de voces recorta hasta 5 dB en graves y añade hasta 7 dB de presencia. Modifica también instrumentos en esas frecuencias. El control de medios actúa en dos bandas. El compresor enlaza ambos canales, regula umbral y proporción y suaviza la ganancia. La normalización sigue la amplitud media y limita su corrección entre 0,4 y 3. No mide LUFS. El limitador actúa por muestra a 32000 y no garantiza picos entre muestras. Mono promedia L y R. Balance atenúa el canal opuesto.

La configuración cambia por bloque mediante una copia publicada con volatile. No se asignan objetos por muestra. Se conserva el número de tramas y no se acumulan ventanas de audio. Esto no sustituye la medición de latencia extremo a extremo. Original copia bytes sin limitador.

## Evaluación para una versión avanzada

[Demucs](https://github.com/facebookresearch/demucs) separa música por fuentes y requiere evaluar memoria, ventanas y solapamiento. La pista vocal de canciones no equivale al diálogo cinematográfico. [DeepFilterNet](https://github.com/Rikorose/DeepFilterNet) está orientado a supresión de ruido en voz. No proporciona tres pistas de diálogo, música y efectos. Ninguno se ha ejecutado en el TCL. Para cine se necesita un modelo entrenado con esas tres clases, pesos redistribuibles, inferencia local sostenida por debajo de la duración de cada bloque y medición de latencia con compensación del reloj de vídeo. Una pista central 5.1 tampoco garantiza voces aisladas. Sin esas pruebas solo se ofrece el modo ligero. No hay controles independientes de música o efectos.
