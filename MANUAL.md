# Uso con mando

**Para oír la conversación**, abre el ecualizador turquesa durante el vídeo y pulsa **Priorizar diálogos**. Comienza en 85 %. Baja **Reducir fondo** si la voz pierde naturalidad. La música y los efectos bajan juntos. Prueba Original para comparar. Si aparece «Sin señal PCM16», elige una pista estéreo y evita el paso directo de audio. Los controles de perfil, ecualización y diagnóstico están en Ajustes avanzados.

1. Navega con las flechas y confirma con OK. En Ajustes de interfaz configura las secciones disponibles y el tamaño. El diseño y las opciones de la barra lateral proceden de SmartTube.
2. Durante un vídeo abre los controles y selecciona el ecualizador turquesa. El panel derecho no solicita pausa. Atrás cierra el panel. En Ajustes también encontrarás Audio · Ecualizador.
3. Pulsa el nombre del perfil y prueba Diálogos claros. Usa arriba y abajo para elegir el ajuste e izquierda y derecha para cambiarlo. Si el sonido resulta áspero reduce voces y ganancia. Para recuperar el sonido sin procesar selecciona Original.
4. Al modificar ajustes se actualiza Personalizado. Guarda con un nombre para conservar una copia independiente. Repetir el nombre sustituye los valores. Eliminar perfil permite borrar los guardados por el usuario.
5. Pulsa Vídeo, Canal, Tipo de contenido o Aplicación para asociar el perfil actual. Repetir con el mismo perfil quita esa asociación. La prioridad sigue ese orden y luego se usa el último perfil. Los tipos son directo, vídeo corto y vídeo convencional. Sin identificador de canal no se ofrece su asociación. Restablecer vuelve a Original sin borrar asociaciones.
6. Si falta señal PCM, reanuda el vídeo y vuelve a abrir Audio. Prueba una pista estéreo y desactiva la salida directa al receptor si está disponible. Ajusta el retardo en las opciones de audio heredadas del reproductor.
7. Compartir diagnóstico muestra el contenido antes de abrir el selector de Android. No incluye cuentas, direcciones, títulos, identificadores ni historial. Hace falta un destino de texto compatible.
8. Usa Copia de seguridad para exportar y restaurar los ajustes. En Acerca de se comprueban las actualizaciones. No desinstales durante una actualización.

9. En una pista estéreo, selecciona Diálogos claros y ajusta Reducción de los laterales estéreo con izquierda y derecha. Empieza por 35 %. Si baja la voz principal, vuelve a cero. El control actúa sobre la posición estéreo de todos los sonidos.

## Comprobación rápida en TCL

1. Si no conoces la arquitectura, descarga el universal. Elige el APK de 32 bits únicamente para Android ARM de 32 bits y ARM64 para un sistema de 64 bits. El modelo del procesador por sí solo no indica qué sistema instaló el fabricante.
2. Prueba primero sin cuenta. Busca un vídeo autorizado que ya conozcas con diálogo y música. Mantén la misma pista de audio y el volumen del televisor durante la comparación.
3. En Audio compara Original, Diálogos claros y Modo nocturno en el mismo fragmento. Si hay saltos, indica la resolución, el códec y el perfil activo. En salida directa el receptor puede recibir el audio sin el procesamiento de Mundi.
4. Guarda el ajuste con un nombre, asígnalo a un vídeo, abre otro y vuelve al primero. Cierra la aplicación y comprueba la selección tras volver a abrirla.
5. Comprueba subtítulos, cambios de calidad y sincronización. En caso de fallo copia el diagnóstico de Audio. No compartas códigos de acceso, enlaces privados ni copias de seguridad.

## Actualizar desde la aplicación (0.1.5 y posteriores)

Instala la 0.1.5 sobre la 0.1.4 una vez desde el APK, sin desinstalar. Abre Ajustes → Actualizaciones. Activa **Incluir versiones preliminares** si deseas seguir el desarrollo. Pulsa **Buscar ahora**. El canal predeterminado solo ofrece versiones estables.

Si hay una versión superior verás el número, el nombre del archivo y las notas. Selecciona Descargar. La aplicación elige el APK para la arquitectura de Android y recurre al universal si falta. Acepta Instalar en Android después de la verificación. Si Android exige autorización, habilita la instalación desde Mundi Tube TV, vuelve al menú y repite la búsqueda. Puedes revocar el permiso después. No borres los datos ni desinstales durante el proceso.

La consulta manual usa la API pública de GitHub. Si falla, revisa la red y la fecha del televisor. El servicio puede limitar las solicitudes. Si no hay una versión posterior, el menú lo indica sin reinstalar la actual.

## Perfiles independientes

Cuando asocias Personalizado a un vídeo, canal, tipo o toda la aplicación, se guarda una copia de los valores actuales. Modificar otro vídeo no cambia esa copia. Un perfil con nombre sigue vinculado por nombre para poder actualizar todas sus asociaciones al sobrescribirlo. Las antiguas asociaciones a Personalizado siguen apuntando al ajuste compartido hasta que las vuelvas a asignar.

## Versión 0.1.6

- En 0.1.5 marca **Incluir versiones preliminares** y pulsa **Buscar ahora**. Elige Descargar y confirma la instalación en Android. En la nueva versión el aviso de inicio respeta ese mismo canal y se puede desactivar en Actualizaciones.
- Durante un vídeo abre Audio y elige Diálogos claros. Pulsa **+ Ecualizador de 10 bandas** y ajusta cada frecuencia con izquierda y derecha. Guarda un perfil por nombre para recuperarlo. **Poner bandas a cero** conserva los demás ajustes.
- Si el diálogo suena áspero baja 4 kHz. Si se pierde con los graves prueba −2 dB en 250 Hz antes de subir la ganancia. Si el canal de voz está a un lado, reduce la atenuación lateral a cero.
- El diagnóstico de Audio muestra memoria total, procesadores disponibles y estado del modo ligero. Con memoria limitada se reducen las cachés de Glide y se retrasa el aviso de actualización. No cambia la resolución del vídeo.

## Series

Mantén pulsado **OK** en un vídeo y elige **Guardar en Series**. Confirma el
nombre de la serie, la temporada y el episodio. Si el título contiene
un patrón reconocible como S02E03 o Temporada 2, Episodio 3, la app propone
los campos. También puedes escribirlos y corregirlos manualmente.

Abre **Ajustes → Series** para ver los episodios ordenados por temporada y
número. Puedes reproducirlos, editar su agrupación, marcarlos como vistos
u ocultar los vistos. **Continuar viendo** abre el primer episodio sin
marcar de la serie. La biblioteca queda guardada en el dispositivo.

Si abres un episodio desde **Series**, al llegar al final se marca como
visto y se abre el siguiente episodio pendiente de la misma serie. Los
errores de reproducción y los saltos manuales no marcan episodios como
vistos. La cola de Series termina cuando no quedan episodios posteriores.

## Saltar intro y final

En los controles del reproductor, abre **Saltos** junto a Reproducir.
**Saltar intro (+5 s)** avanza cinco segundos y **Saltar al final** lleva al final del vídeo
y permite que la cola de Series avance si la reproducción empezó desde ella.

En **Ajustes → Reproductor → Saltar intro automáticamente**, puedes elegir
5, 15, 30, 60 o 90 segundos. Viene desactivado y se aplica al comenzar desde el principio,
incluso sin marcas de intro. La reanudación, los directos y los vídeos sin
duración suficiente conservan su posición habitual. SponsorBlock sigue
gestionando las marcas de intro y créditos disponibles.

En **Ajustes → Series → [serie] → Saltar intro automáticamente**, guarda
una duración para todos los episodios registrados de esa serie. Puedes
desactivarla solo para esa serie o volver a usar el ajuste general.
