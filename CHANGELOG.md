# Cambios

## Aviso de athan
Horarios de oración de Mundi IPTV Player: aviso a pantalla completa a cada hora, cuenta atrás de 5 minutos y ajustes en Ajustes → Reproductor. Sin Saudi Quran, tablas de Habous ni horario de Murillo; en Marruecos se usa el cálculo 19°/17°.

## Series: orden de episodios
En el menú de un episodio puedes subirlo o bajarlo dentro de la serie, y eliminarlo como antes. La playlist completa se importa con todas sus páginas.

## Series: final y playlists
En cada serie puedes elegir también cuántos segundos saltar al final del episodio, además de la intro. Desde el menú de una playlist, «Guardar playlist en Series» crea una serie con todos sus vídeos.

## Series en el menú lateral
Series pasa de Ajustes al menú lateral. El ecualizador se abre desde Ajustes → Reproductor. Guardar en Series entra con Aceptar seleccionado y reconoce temporadas en árabe como «الموسم الثاني».

## Preliminar de controles de salto
Menú Saltos junto a Reproducir, avance manual de 5 segundos, ajuste automático dentro de Reproductor y etiqueta explícita para el instalador.

## Preliminar de intro por serie
Duración propia por serie, con opción para desactivar el salto o heredar el ajuste general.

## Preliminar de saltos y Series
Saltos manuales de intro y final con el mando, salto automático configurable al empezar y cierre de las sugerencias entre episodios.

## Preliminar de búsqueda y listas
Búsquedas complementarias de canales y listas en resultados generales. Carga de más contenido al desplazarse con el dedo cerca del final de una lista.

## Preliminar de reproducción continua en Series
Marcado al finalizar y avance al siguiente episodio pendiente cuando la reproducción empezó desde Series.

## Preliminar de Series
Biblioteca local con alta manual, sugerencias multilingües, orden por temporada y episodio y control de vistos.

## Preliminar del actualizador
Progreso y cancelación de descarga, reintento tras fallos y descarte de APK incompletos.

## Preliminar de continuidad de audio
Conversión de 44,1 kHz para RNNoise con bloques de 10 ms y conservación de las tramas originales.

## Preliminar de audio avanzado
Nivelador LUFS a corto plazo opcional, modo nocturno y refuerzo de graves en ajustes detallados. Pruebas de continuidad PCM al cambiar de procesamiento.

## Preliminar de audio rápido
Seis niveles de procesamiento y un interruptor independiente de volumen automático durante la reproducción.

## Preliminar de rendimiento en TV
Modo automático, normal o ligero, reducción temporal de carga de audio por presión crítica de memoria y cancelación de comprobaciones de actualización cuando se abandona Inicio.

## Preliminar de rendimiento de audio
Medición de inferencia por frecuencia de muestreo y diagnóstico del cambio al motor ligero.

## Preliminar de audio
Selección del motor ligero por perfil, comparación A/B en directo e indicación de muestras retenidas en milisegundos.

## 0.1.13 preliminar
El filtro recupera antes la señal original cuando baja la energía estimada de la voz. La reducción vuelve gradualmente para proteger las sílabas débiles. Puede quedar más fondo.

## 0.1.12 preliminar
Reducción de fondo con transiciones suaves y protección de voz y picos. Cuatro correcciones de SmartTube para el retardo, las listas y los directos.


- Priorizar diálogos con reducción local del fondo, ajustes avanzados plegados y retorno al modo ligero si la inferencia es demasiado lenta.

## 0.1 · Desarrollo

Integración de SmartTube 32.99s, identidad Mundi, procesamiento PCM y perfiles locales.

## 0.1.4 · Preliminar

Reducción de la señal lateral en estéreo, compatibilidad con los perfiles guardados de diez parámetros y corrección de la selección automática entre vídeos. Validación con señales generadas en Java. Pendiente validación física en ARM y TCL Android 8.

## 0.1.5 · Preliminar

- Ajustes → Actualizaciones con filtro opcional de versiones preliminares, notas de versión y confirmación de instalación.
- Verificación de SHA-256, paquete, firma y versión antes de abrir el instalador.
- Copias independientes de Personalizado y recuperación del foco al cambiar el procesamiento o Mono.

## 0.1.6 · Preliminar

Ecualizador de diez bandas, ajuste del perfil Diálogos claros, diagnóstico de RAM y CPU, reducción automática de la memoria destinada a imágenes y aviso de actualización configurable al iniciar.

## 0.1.9 · Preliminar

- Pulsar una cuenta de la barra lateral ya no cierra la aplicación. La cuenta activa no hace nada; otra cuenta cambia el perfil y actualiza Inicio.
- Las cuentas quedan ancladas al borde inferior de la barra lateral, una por fila, con el nombre y el icono personalizados. El mando baja desde Paramètres y la lista se desplaza si hay muchas secciones.

## 0.1.8 · Preliminar

- Nombre visible de la aplicación: MundiTube.
- Icono PNG del lanzador en las densidades habituales y banner de Android TV, para que el instalador muestre MundiTube.
- Barra de búsqueda superior de aproximadamente un tercio del ancho, con foco de mando y textos Buscar / Search / Rechercher / بحث. Apertura y cierre de la búsqueda sin el salto entre tareas.
- El icono de cuenta sale de la barra superior. Las cuentas añadidas aparecen al final de la barra lateral, una por fila, y al pulsarlas se cambia de cuenta.
- Ajustes → Cuentas permite cambiar el nombre y el icono de cada cuenta. Esos datos se guardan en app_prefs.

## 0.1.7 · Preliminar

- Arranque más resistente en televisores con poca memoria: Conscrypt antes de Glide, cancelación de la salida diferida al reabrir y registro local del último cierre inesperado en el diagnóstico de Audio.
- Lista negra estricta en Inicio, Búsqueda y recomendaciones, con coincidencia por identificador y nombre normalizado. Persistencia inmediata y entrada Ajustes → Lista negra.
- El actualizador heredado de SmartTube queda desactivado. Ajustes → Actualizaciones es el único canal.
- El modo ligero ya no se activa solo por tener dos núcleos.
