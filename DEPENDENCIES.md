# Procedencia y distribución

El código base de SmartTube utiliza la licencia MIT reproducida en LICENSE. El script prepare.sh comprueba la revisión exacta antes de copiar los cambios. La base incluye los submódulos SharedModules y MediaServiceCore. Los avisos de la aplicación original deben permanecer junto a las modificaciones. La etiqueta de la versión hace reproducible la selección de los archivos fuente, sin garantizar APK idénticos bit a bit.

| Componente | Uso | Referencia |
|---|---|---|
| SmartTube 32.99s | Cliente, ajustes, cuenta y TV | [MIT y fuentes](https://github.com/yuliskov/SmartTube/tree/c056940aa7074b767f610992f6b4c1b0c6f49c24) |
| AndroidX Leanback y RecyclerView | Interfaz y mando | [AndroidX](https://developer.android.com/jetpack/androidx) |
| ExoPlayer Amazon 2.10.6 | Reproducción y cadena PCM adaptada | [Fuentes integradas](https://github.com/yuliskov/SmartTube/tree/c056940aa7074b767f610992f6b4c1b0c6f49c24/exoplayer-amzn-2.10.6) |
| Glide y WebP | Miniaturas | [Glide](https://github.com/bumptech/glide/blob/master/LICENSE) |
| RxJava y RxAndroid | Trabajo asíncrono | [ReactiveX](https://github.com/ReactiveX/RxJava) |
| Conscrypt, Cronet y J2V8 | Bibliotecas nativas heredadas | [Conscrypt](https://github.com/google/conscrypt), [Cronet](https://chromium.googlesource.com/chromium/src/+/main/components/cronet/), [J2V8](https://github.com/eclipsesource/J2V8) |

El listado resume las bibliotecas principales. Para revisar el árbol completo ejecuta en android el comando `./gradlew :smarttubetv:dependencies --configuration ststableReleaseRuntimeClasspath`. Antes de una edición estable deben cotejarse los avisos transitivos y los de las bibliotecas nativas con los archivos distribuidos.

## Audio local
[RNNoise v0.1](https://github.com/xiph/rnnoise/tree/cdf196b1e9de2f8ff1003328ebf9a4316477429d) incluye el modelo compilado en rnn_data.c. Se conservan las cabeceras y la [licencia BSD](native/rnnoise/COPYING), incluida también en assets/licenses/RNNoise.txt. Los cambios de Mundi en denoise.c añaden seguimiento de potencia y atenuación por frecuencia.

### Correcciones adaptadas de SmartTube tras 32.99s
Se mantiene la base estable. Cambios del proyecto original bajo su licencia en https://github.com/yuliskov/SmartTube/commit/ seguidos del identificador indicado.

- cb0f6a6ba27f59d32907cb3456288d02c470577b — coma decimal en el retardo.
- 909a62ecc6bcda32e909cc6da87b4acee6746323 — paginación y deduplicación, conservando el filtro de Mundi.
- b7e1d6a45c08ebf9a88225b2d6df511c138bf103 — memoria de respuestas SABR.
- b9b28f5cb1682edea35ca3a38d4248887896b0cb — evitar peticiones repetidas de directos.
