# Compilación

En Linux con Git, Bash, JDK 17 y Android SDK Platform 34, Build Tools 30.0.3 y Platform Tools, exporta ANDROID_HOME y JAVA_HOME. Instala también Build Tools 35.0.0 para verificar la firma. Desde la raíz de desarrollo ejecuta

```sh
bash ci/test.sh
bash prepare.sh
cd android
./gradlew --max-workers=3 :smarttubetv:assembleStstableRelease
```

Android Studio debe abrir la carpeta android generada. Selecciona Gradle JDK 17, usa el wrapper 7.5, sincroniza y elige ststableRelease en Build Variants. Los APK sin firma aparecen en smarttubetv/build/outputs/apk/ststable/release. Los otros sabores son del proyecto original. Conserva tus cambios en src antes de repetir la preparación, que sobrescribe los archivos correspondientes. Brand.java genera el icono y el banner en el equipo de compilación.

## Identidad de firma

Mundi IPTV Player usa un almacén PKCS#12 que reconstruye en el directorio temporal del runner. Se reutilizan KEYSTORE_BASE64 y STORE_PASS en los secretos Actions del destino. Si cambian los valores por defecto configura KEY_ALIAS (mundi) y KEY_PASS (por defecto STORE_PASS). Solo el propietario debe trasladarlos desde el almacén original. GitHub impide recuperar el contenido de secretos guardados. No subas el almacén, valores, capturas ni archivos de propiedades. Conserva la copia privada original.

La huella en ci/signing.sha256 procede de [la referencia de IPTV](https://github.com/Mundial-45/Mundi-IPTV-Player/blob/main/ci/signing.sha256). Comprueba de forma independiente el APK de IPTV con apksigner verify --print-certs. La huella del certificado y la suma del archivo son distintas. No actualices la referencia para hacer pasar un fallo.

## Publicación

El workflow Android TV prueba y compila al enviar a desarrollo o main. La ejecución manual de main con validación confirmada habilita la publicación. No marques esa opción sin completar PRUEBAS.md. El número de ejecución da el versionCode. Para futuras migraciones mantén el workflow y garantiza un código estrictamente creciente. El trabajo de firma se ejecuta separado de Gradle. Se detiene si faltan secretos o falla alguna comprobación. Publica v0.1.N con tres APK, SHA256SUMS y update.json. Android exige el mismo certificado y paquete para actualizar sin desinstalar. Guarda una copia privada antes de ensayar la actualización.

En main, ejecuta manualmente Android TV sin marcar la validación para obtener el artefacto interno verified firmado sin publicar. Caduca en siete días. Usa ci/sign.sh solo en un entorno seguro con las mismas variables del workflow, RUNNER_TEMP privado, APK en input y MUNDI_CODE idéntico al de compilación. No actives trazas del shell. El resultado queda en dist.
