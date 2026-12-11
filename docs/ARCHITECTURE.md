# AETHERIUM-WORLDS — Arquitectura inicial

## Responsabilidades

### Paper plugin
- Autoridad sobre generación, identidad de bloques virtuales, drops, interacciones y recompensas.
- Persistencia versionada de datos.
- Validación de permisos y protecciones.
- Sincronización de perfiles visuales con clientes compatibles.
- Sin tareas de escaneo global por tick.

### Fabric client
- Presentación de recursos especiales y efectos que no puede resolver el pack.
- Lectura de datos sincronizados desde el servidor.
- Nunca decide drops, recompensas, permisos ni teletransportes.

### Resource pack
- Texturas, modelos, blockstates, sonidos y modelos de objetos.
- Debe mantener compatibilidad con la versión exacta del plugin y del mod.

## Biomas virtuales iniciales
- aetherium:dragon_wastes — Yermos Dracónicos.
- aetherium:jade_forest — Bosque de Jade Susurrante.
- aetherium:celestial_garden — Jardines Celestiales.

Estos perfiles no son biomas nativos registrados por Paper. Se asignan mediante datos de región/chunk y una representación compatible con el motor vanilla.

## Seguridad de bloques y drops
- Cada bloque virtual tendrá una clave AETHERIUM estable y un estado portador reservado.
- No se identificará un bloque personalizado únicamente por su material vanilla.
- Un bloque vanilla no debe entregar drops personalizados.
- Un estado desconocido o no registrado no debe generar drops personalizados.
- Las operaciones de rotura, explosión, pistones, fuego y colocación deben preservar la identidad o cancelar la acción de forma segura.

## Rendimiento
- Generación determinista basada en semilla y coordenadas.
- Trabajo por chunk y en lotes.
- Sin escaneo de todos los bloques ni tareas costosas cada tick.
- Cachés acotadas y persistencia fuera de memoria.
