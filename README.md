# Mundi Tube TV

Cliente Android TV en desarrollo para Android 8 o posterior. Paquete `com.mundi.tubetv`. El perfil Original conserva las muestras PCM. En el reproductor, el icono turquesa de ecualizador abre Audio. Hay textos en español, francés, árabe e inglés.

**Estado** · No hay versión estable aprobada. Los artefactos internos sin firma no son instaladores. Consulta [validación](PRUEBAS.md) antes de distribuir.

- [Uso con mando y perfiles](MANUAL.md)
- [Procesamiento y límites de audio](AUDIO.md)
- [Android Studio, firma y publicación](BUILD.md)
- [Cambios](CHANGELOG.md)

## Procedencia

Derivado independiente de [SmartTube 32.99s](https://github.com/yuliskov/SmartTube/tree/c056940aa7074b767f610992f6b4c1b0c6f49c24), © 2020-present yuliskov, bajo [MIT](LICENSE). Sin afiliación oficial con Google, YouTube ni SmartTube. El repositorio conserva los archivos modificados completos en src. El script prepare.sh descarga el árbol original y sus submódulos fijados, aparta la configuración Firebase ajena, superpone src y genera los recursos gráficos. Se conservan las licencias y avisos del árbol, incluido ExoPlayer. La distribución debe acompañarse de los avisos de todas las bibliotecas incorporadas y del código correspondiente cuando su licencia lo requiera.

No introduzcas tu contraseña de Google en la aplicación. Usa únicamente el flujo de autorización oficial en un dispositivo de confianza. Trata las copias de ajustes como privadas.
