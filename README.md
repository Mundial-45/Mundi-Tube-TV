# Mundi Tube TV

Cliente independiente para Android TV basado en SmartTube. Requiere **Android 8.0 o posterior** y usa el paquete `com.mundi.tubetv`. Disponible en español, francés, árabe e inglés.

## Descarga e instalación

**Versión estable actual · 0.1.23**

| APK | Cuándo elegirlo |
| --- | --- |
| [Universal](https://github.com/Mundial-45/Mundi-Tube-TV/releases/latest/download/Mundi-Tube-TV.apk) | Si no sabes qué arquitectura usa tu dispositivo |
| [ARM64](https://github.com/Mundial-45/Mundi-Tube-TV/releases/latest/download/Mundi-Tube-TV-arm64.apk) | Android ARM de 64 bits |
| [ARMv7](https://github.com/Mundial-45/Mundi-Tube-TV/releases/latest/download/Mundi-Tube-TV-armv7.apk) | Android ARM de 32 bits |

Instala un solo APK. Los tres usan el mismo certificado y se pueden instalar sobre una versión anterior firmada de MundiTube para conservar los ajustes. Para instalar por ADB, ejecuta `adb install -r Mundi-Tube-TV.apk` con el APK universal.

Para actualizar desde la app, abre **Ajustes → Actualizaciones → Buscar ahora**. Activa **Incluir versiones preliminares** si también quieres recibir versiones de prueba.

[Última versión estable](https://github.com/Mundial-45/Mundi-Tube-TV/releases/latest) · [Sumas SHA-256](https://github.com/Mundial-45/Mundi-Tube-TV/releases/latest/download/SHA256SUMS)

## Funciones

- **Audio**. Abre el icono del ecualizador durante la reproducción para acceder a los perfiles, al ecualizador y a **Priorizar diálogos**. La reducción de fondo estima la voz en el dispositivo y su eficacia depende de la mezcla del vídeo.
- **Volumen automático**. En **Audio → Ajustes avanzados** puedes ajustar la intensidad del nivelador RMS. Usa una ventana de 3 segundos, un objetivo inicial de −20 dBFS y una corrección máxima de ±3 dB. Viene desactivado por defecto.
- **Cuentas**. Cada cuenta tiene su propio icono junto a la lupa. Selecciona un icono para cambiar de cuenta. Para vincular una cuenta, usa el flujo oficial de autorización.

## Documentación

- [Manual de usuario](MANUAL.md)
- [Procesamiento y límites de audio](AUDIO.md)
- [Compilación, firma y publicación](BUILD.md)
- [Pruebas y validación](PRUEBAS.md)
- [Historial de cambios](CHANGELOG.md)
- [Dependencias y licencias](DEPENDENCIES.md)

## Créditos

Derivado independiente de [SmartTube 32.99s](https://github.com/yuliskov/SmartTube/tree/c056940aa7074b767f610992f6b4c1b0c6f49c24), © 2020–presente yuliskov, bajo [licencia MIT](LICENSE). Las modificaciones están en `src/`. El script `prepare.sh` fija la revisión de origen y aplica los cambios de MundiTube. Los avisos de las bibliotecas incorporadas se detallan en [DEPENDENCIES.md](DEPENDENCIES.md).
