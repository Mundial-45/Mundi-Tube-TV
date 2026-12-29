# Motor de audio

La cadena predeterminada de DefaultAudioSink inserta MundiProcessor después de Sonic. Recibe PCM16 mono o estéreo. La salida directa codificada, multicanal y rutas de coma flotante pueden evitar la cadena. El panel indica si no hubo muestras recientes. El modo opcional Priorizar diálogos añade una estimación neuronal de voz antes del ecualizador.

DialogueDsp usa filtros de primer orden a 220, 950 y 4000 Hz y recompone cuatro bandas. El control de voces recorta hasta 5 dB en graves y añade hasta 7 dB de presencia. Modifica también instrumentos en esas frecuencias. El control de medios actúa en dos bandas. El compresor enlaza ambos canales, regula umbral y proporción y suaviza la ganancia. La normalización sigue la amplitud media y limita su corrección entre 0,4 y 3. No mide LUFS. El limitador actúa por muestra a 32000 y no garantiza picos entre muestras. Mono promedia L y R. Balance atenúa el canal opuesto.

La configuración cambia por bloque mediante una copia publicada con volatile. No se asignan objetos por muestra. Se conserva el número de tramas en el ecualizador. Esto no sustituye la medición de latencia extremo a extremo. Original copia bytes sin limitador.

## Priorizar diálogos
El botón activa Reducir fondo al 85 %. En PCM16 mono o estéreo a 48 o 44,1 kHz, SpeechFocus procesa bloques de 480 muestras, sin conexión. RNNoise v0.1 estima la voz sobre la media de los canales. Una sola máscara suavizada atenúa componentes persistentes. Se conserva al menos el 12 % de la señal directa incluso al máximo y se aumenta esa fracción si la estimación pierde demasiada energía. Los picos se comprimen progresivamente. Las voces fuera del centro, la música cantada y los sonidos cambiantes pueden confundirse. La red se entrenó a 48 kHz. A 44,1 kHz se usa la misma ventana con menor resolución en frecuencia.

La retención máxima es de 959 tramas, unos 20 ms a 48 kHz o 22 ms a 44,1 kHz. Al finalizar se entrega la cola sin procesar. Al buscar se reinicia el estado. Si seis bloques seguidos superan 6,5 ms de inferencia, o se acumulan retrasos equivalentes, vuelve al procesado ligero hasta reiniciar el flujo. El panel indica la ruta activa. Los perfiles de 10, 11 y 21 valores conservan sus ajustes con reducción cero. El parámetro 22 es la reducción.

## Evaluación para una versión avanzada

[Demucs](https://github.com/facebookresearch/demucs) separa música por fuentes y requiere evaluar memoria, ventanas y solapamiento. La pista vocal de canciones no equivale al diálogo cinematográfico. [DeepFilterNet](https://github.com/Rikorose/DeepFilterNet) está orientado a supresión de ruido en voz. No proporciona tres pistas de diálogo, música y efectos. Ninguno se ha ejecutado en el TCL. Para cine se necesita un modelo entrenado con esas tres clases, pesos redistribuibles, inferencia local sostenida por debajo de la duración de cada bloque y medición de latencia con compensación del reloj de vídeo. Una pista central 5.1 tampoco garantiza voces aisladas. La estimación de voz no genera tres pistas distintas. No hay controles independientes de música o efectos.

## Reducción de los laterales estéreo

El control de 0 a 100 % atenúa la diferencia L−R y deja intacto el centro L+R. En estéreo con diálogos centrados prueba 35 % y Diálogos claros. Al 100 % se oye la media de ambos canales. Puede reducir también las voces descentradas. Una mezcla mono o una banda sonora en el centro no se atenúan con este control. El modo Mono ya hace la suma y por eso oculta el ajuste.

Los perfiles de diez valores se leen con reducción cero. El perfil aplicado automáticamente a un vídeo deja de sobrescribir el último seleccionado manualmente. El procesamiento se aplica exclusivamente en rutas PCM16 compatibles.

### Modos y limitaciones

La ruta sin reducción de fondo utiliza la cadena ligera. Detecta la recepción reciente de PCM y muestra el estado de memoria reducida en el diagnóstico. No elige automáticamente un modelo de IA. La capacidad de ejecutar un modelo depende también del coste por bloque, la ventana temporal y la disponibilidad real del acelerador. La cantidad de RAM por sí sola no acredita esa capacidad.

## Ecualizador 0.1.6

El ecualizador encadena diez filtros de pico biquad de Q 1,41 para cada canal. Centros en 31, 63, 125, 250 y 500 Hz y 1, 2, 4, 8 y 16 kHz. Rango de −12 a +12 dB por banda. El ajuste modifica también frecuencias vecinas. Los coeficientes se reutilizan hasta que cambian los parámetros o la frecuencia de muestreo. Las bandas planas y las que alcanzan o superan Nyquist no se procesan. La etapa precede a la reducción estéreo y al limitador. Original conserva la salida sin filtrar.

Diálogos claros atenúa 250 Hz en 2 dB y realza 2 y 4 kHz en 2 y 1 dB. Reduce la diferencia estéreo un 20 %. Son cambios de timbre y posición, sin separación de fuentes. La ventaja subjetiva depende de la mezcla. Los perfiles anteriores de 10 u 11 parámetros se leen con las diez bandas en cero.

## Motores y comparación A/B

El modo ligero ejecuta el DSP de ecualización y dinámica. El modo inteligente usa RNNoise cuando Priorizar diálogos está activado y el formato PCM es compatible. Si la inferencia acumula bloques lentos, el procesador pasa al DSP hasta que se reinicie el flujo. La selección de motor ligero se guarda con el perfil. A/B reproduce el PCM original con el mismo orden y retención de tramas. Al cerrar el panel se recupera el procesamiento del perfil.

El valor en milisegundos indica las muestras retenidas en ese instante. Faltan medir el retardo hasta el altavoz, la compensación de timestamps y la sincronización en sesiones de 30, 60 y 120 minutos. El cálculo de retención se conserva al alternar A/B durante la inferencia.

### Evaluación para el motor avanzado

BandIt es un candidato de investigación para separar diálogos, música y efectos. Conviene verificar los permisos de los pesos y datos, además de la licencia del código. El modelo y su coste deben validarse antes de incorporarlos al APK. [BandIt](https://github.com/kwatcharasupat/bandit)

Para evaluar ONNX Runtime Mobile y LiteRT, comparar cobertura de operadores, memoria pico, tamaño de binarios para ARMv7 y ARM64 y tiempo por bloque solapado. Medir INT8 frente a flotante con atención a consonantes y artefactos. Probar primero CPU en Android 8 y activar aceleradores únicamente cuando las medidas en el dispositivo justifiquen su uso. Sigue pendiente seleccionar y ejecutar un modelo DME en Android.

El código de BandIt declara Apache-2.0. El benchmark publicado de la variante
DnR ERB48 usa 32,6 millones de parámetros y registra unos 2,45 s de
inferencia por bloque de 3 s en un Intel Core i9-11900K. La cifra no incluye
una medición del pipeline completo de MundiTube en Android. El solapamiento
reduce el tiempo disponible entre bloques, además del coste del remuestreo
y la mezcla. La cuantización INT8 y el rendimiento en ARM quedan pendientes
de medir antes de habilitar un motor avanzado.
[Benchmark de CPU de BandIt](https://github.com/kwatcharasupat/bandit/blob/main/benchmarks/dnr-3s-erb48-l1snr-cpu.json)

## Diagnóstico de inferencia

El informe de Audio muestra el motor activo, el tiempo medio de inferencia,
su presupuesto por bloque y el PCM retenido. El presupuesto usa el 65 % de
la duración del bloque PCM. El procesador pasa al motor ligero si seis
bloques consecutivos exceden el presupuesto o si lo exceden al menos diez
de los últimos dieciséis. La decisión se reinicia al vaciar el procesador.
El tiempo medio mide la llamada a RNNoise, incluida la espera por su bloqueo.

En **Audio → Ajustes avanzados → Modo de rendimiento**, Automático usa la
política de memoria del dispositivo para la caché de imágenes. Ligero reduce
esa caché y selecciona el DSP para audio. Normal usa la caché normal. Una
notificación crítica de memoria activa temporalmente el DSP durante 60 s,
sin cambiar el perfil guardado. Sigue pendiente medir memoria y CPU en Android
8 y comprobar la recuperación tras el aviso de memoria en un televisor.

## Controles rápidos del reproductor

El panel permite elegir Original, Simple, Ligero, Medio, Medio alto o Alto.
Simple y Ligero usan el DSP. Medio, Medio alto y Alto aumentan el tratamiento
con RNNoise cuando el formato y el dispositivo lo permiten. Original deja
el audio sin efectos. El interruptor Volumen automático es independiente
y se conserva al cambiar de nivel. Los ajustes detallados siguen en la
pantalla de Audio de los ajustes generales.

## Sonoridad a corto plazo

El nivelador avanzado ofrece RMS y LUFS a corto plazo con ponderación K
según BS.1770 y ventana de 3 segundos. En estéreo suma la energía de ambos
canales ponderados. Reutiliza el límite de ±3 dB y la puerta conservadora
del nivelador. No calcula sonoridad integrada ni certifica cumplimiento de
EBU R128. Los seis niveles del reproductor mantienen el ajuste RMS/LUFS
cuando se cambia entre ellos.

El modo nocturno y el refuerzo de graves están en los ajustes detallados.
Usan la cadena PCM existente. Los cambios de nivel rápido seleccionan
una configuración completa de efectos y conservan el nivelador automático.

Las pruebas cuentan cada muestra al alternar A/B, activar o desactivar
RNNoise y drenar bloques parciales. El reloj de ExoPlayer consulta las
tramas reproducidas por AudioTrack. No se aplica un desplazamiento fijo
por bloque, ya que el número de tramas retenidas varía. La medición
de desfase real y la validación a 30, 60 y 120 minutos siguen pendientes.

RNNoise recibe bloques de 480 muestras a 48 kHz. Para pistas de 44,1 kHz
se convierten bloques de 441 muestras para la inferencia y se vuelven a
convertir antes de mezclarlos con el PCM original. Cada bloque conserva
10 ms y el número de tramas del formato de entrada. El máximo de PCM
retenido es inferior a 20 ms en ambos formatos. El presupuesto de inferencia
es ahora de 6,5 ms por bloque, incluida la conversión.
