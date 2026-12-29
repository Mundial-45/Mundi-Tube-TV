# Mundi Tube TV

**Priorizar diálogos** reduce el fondo mediante estimación local de voz. Se activa desde Audio durante un vídeo. Consulta el [manual](MANUAL.md).

Cliente Android TV en desarrollo para Android 8 o posterior. Paquete `com.mundi.tubetv`. El perfil Original conserva las muestras PCM. En el reproductor, el icono turquesa de ecualizador abre Audio. Hay textos en español, francés, árabe e inglés.

**Estado** · No hay versión estable aprobada. Los artefactos internos sin firma no son instaladores. Consulta [validación](PRUEBAS.md) antes de distribuir.

- [Uso con mando y perfiles](MANUAL.md)
- [Procesamiento y límites de audio](AUDIO.md)
- [Android Studio, firma y publicación](BUILD.md)
- [Cambios](CHANGELOG.md)
- [Dependencias y procedencia](DEPENDENCIES.md)

## Descarga preliminar 0.1.6

[Universal](https://github.com/Mundial-45/Mundi-Tube-TV/releases/download/v0.1.6/Mundi-Tube-TV.apk) · [ARM64](https://github.com/Mundial-45/Mundi-Tube-TV/releases/download/v0.1.6/Mundi-Tube-TV-arm64.apk) · [ARMv7](https://github.com/Mundial-45/Mundi-Tube-TV/releases/download/v0.1.6/Mundi-Tube-TV-armv7.apk) · [Sumas SHA-256](https://github.com/Mundial-45/Mundi-Tube-TV/releases/download/v0.1.6/SHA256SUMS)

Elige Universal si desconoces la arquitectura del sistema Android. Las tres ediciones tienen la misma identidad y certificado. No hace falta instalar las tres. Para instalar por ADB usa `adb install -r Mundi-Tube-TV.apk`. Acepta la instalación en el televisor y abre Mundi Tube TV desde Aplicaciones. La versión preliminar permite evaluar audio y navegación. Antes de vincular una cuenta revisa las limitaciones de validación.

## Procedencia

Derivado independiente de [SmartTube 32.99s](https://github.com/yuliskov/SmartTube/tree/c056940aa7074b767f610992f6b4c1b0c6f49c24), © 2020-present yuliskov, bajo [MIT](LICENSE). Sin afiliación oficial con Google, YouTube ni SmartTube. El repositorio conserva los archivos modificados completos en src. El script prepare.sh descarga el árbol original y sus submódulos fijados, aparta la configuración Firebase ajena, superpone src y genera los recursos gráficos. Se conservan las licencias y avisos del árbol, incluido ExoPlayer. La distribución debe acompañarse de los avisos de todas las bibliotecas incorporadas y del código correspondiente cuando su licencia lo requiera.

No introduzcas tu contraseña de Google en la aplicación. Usa únicamente el flujo de autorización oficial en un dispositivo de confianza. Trata las copias de ajustes como privadas.

Desde 0.1.5 entra en **Ajustes → Actualizaciones → Buscar ahora**. Para recibir las versiones de desarrollo, marca **Incluir versiones preliminares**. Si aún usas 0.1.4, instala la nueva versión manualmente sobre la anterior una vez.
