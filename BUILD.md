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

El flujo de firma de Tube TV admite el mismo PKCS#12 de IPTV. Para usarlo desde Actions se necesitan ANDROID_KEYSTORE_BASE64 y ANDROID_KEYSTORE_PASSWORD en los secretos del destino. Si cambian los valores por defecto configura ANDROID_KEY_ALIAS (mundi) y ANDROID_KEY_PASSWORD (por defecto ANDROID_KEYSTORE_PASSWORD). Solo el propietario debe trasladarlos desde el almacén original. GitHub impide recuperar el contenido de secretos guardados. No subas el almacén, valores, capturas ni archivos de propiedades. Conserva la copia privada original.

La huella en ci/signing.sha256 procede de [la referencia de IPTV](https://github.com/Mundial-45/Mundi-IPTV-Player/blob/main/ci/signing.sha256). Comprueba de forma independiente el APK de IPTV con apksigner verify --print-certs. La huella del certificado y la suma del archivo son distintas. No actualices la referencia para hacer pasar un fallo.

## Publicación

El workflow Android TV prueba y compila al enviar a desarrollo o main. La ejecución manual de main con validación confirmada habilita la publicación. No marques esa opción sin completar PRUEBAS.md. El número de ejecución da el versionCode. Para futuras migraciones mantén el workflow y garantiza un código estrictamente creciente. El trabajo de firma se ejecuta separado de Gradle. Se detiene si faltan secretos o falla alguna comprobación. Publica v0.1.N con tres APK, SHA256SUMS y update.json. Android exige el mismo certificado y paquete para actualizar sin desinstalar. Guarda una copia privada antes de ensayar la actualización.

En main, ejecuta manualmente Android TV sin marcar la validación para obtener el artefacto interno verified firmado sin publicar. Caduca en siete días. Usa ci/sign.sh solo en un entorno seguro con las mismas variables del workflow, RUNNER_TEMP privado, APK en input y MUNDI_CODE idéntico al de compilación. No actives trazas del shell. El resultado queda en dist.

## Candidatos de desarrollo

La rama desarrollo compila sin secretos. El trabajo candidate conserva los binarios sin firmar en ci/candidate-N para su traslado al entorno de firma. La versión 0.1.4 se firmó en el entorno privado de Mundi, sin enviar la clave al repositorio. La disponibilidad de secretos en GitHub Actions para la publicación estable no está confirmada. La publicación preliminar no se ofrece como actualización estable. No cambies el almacén, el alias, la huella ni el identificador de aplicación.

Para reproducir el ensayo de duración del DSP con JDK 17 en Linux ejecuta

```sh
out=$(mktemp -d)
javac -d "$out" $(find src -name DialogueDsp.java) ci/BenchAudio.java
java -cp "$out" BenchAudio
```

El ensayo alterna dos configuraciones cada cinco segundos simulados y comprueba la longitud de cada bloque. No reproduce vídeo ni utiliza el reloj de un televisor.

Para instalar el APK universal desde Windows activa la depuración del dispositivo, autoriza el ordenador, abre la terminal de Android Studio en la carpeta de descarga y ejecuta `adb devices` y `adb install -r Mundi-Tube-TV.apk`. Elige solo el archivo que corresponda a tu dispositivo. Para compilar desde Windows prepara el árbol con Bash y JDK 17 y abre la carpeta android con Android Studio. La compilación de referencia se realizó en Linux.

La prueba de actualización usa una rama auxiliar ci/android8 con dos compilaciones x86 aisladas para el emulador. No distribuyas esos archivos como versiones ARM.

El selector manual de 0.1.5 consulta las 30 publicaciones recientes. Acepta etiquetas v0.1.N con código positivo y creciente y omite borradores. Requiere el campo digest SHA-256 de GitHub y los nombres publicados Mundi-Tube-TV.apk, Mundi-Tube-TV-armv7.apk y Mundi-Tube-TV-arm64.apk. Al cambiar el esquema de versiones hay que migrar el selector antes de dejar de publicar etiquetas compatibles. El permiso de instalación y la confirmación corresponden a Android. El proveedor privado solo expone el directorio de caché tube-update mediante permisos temporales de lectura.

Para la estimación de voz instala GCC en Linux y el NDK de Android para Linux x86_64. Exporta ANDROID_NDK_HOME con la ruta del NDK o instala uno en ANDROID_HOME/ndk. prepare.sh compila ambas bibliotecas nativas para API 26 y copia la licencia. Las pruebas locales compilan también el puente JNI del equipo.
