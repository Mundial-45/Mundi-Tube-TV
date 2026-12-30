# Reglas del repositorio

## Publicación
- Las versiones se publican con el workflow Android TV, con la ejecución manual y `validated` marcado.
- Firmar solo con la clave permanente de Mundi IPTV Player. La huella de referencia está en `ci/signing.sha256`. No usar otra clave ni cambiar esa referencia.
- Las preliminares se publican como preliminar. La quinta preliminar seguida sale como versión estable y *latest*, según `.github/workflows/android.yml`.
- Los secretos de firma son `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_PASSWORD` y `ANDROID_KEY_ALIAS`.

## Commits
- Autor y committer: `Mundial-45 <190404374+Mundial-45@users.noreply.github.com>`.
- Rama de trabajo: `main`.

## Seguridad
- No subir claves, almacenes, contraseñas ni archivos de propiedades al repositorio.
- No pegar secretos en issues, commits ni mensajes de release.

## Documentación
- Mantener `CHANGELOG.md` y `PRUEBAS.md` al día con cada versión publicada.
