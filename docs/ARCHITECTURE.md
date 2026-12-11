# AETHERIUM-WORLDS — Arquitectura inicial

## Responsabilidades

### Paper plugin (implementado parcialmente)
- Autoridad sobre generación de islas, identidad de bloques virtuales y drops.
- Generación determinista por chunk de islas principales e islotes satélite.
- Siluetas con variación de borde de baja frecuencia.
- Selección de bloques por hash para evitar asignaciones aleatorias por voxel.
- No hay escaneos globales por tick.
- Los bloques virtuales usan estados Note Block reservados y validación por instrumento/nota.
- Las menas exigen el nivel de pico correspondiente y entregan recursos; Fortuna afecta cobre, diamante y oro, y Toque de Seda conserva el bloque.
- Se bloquea el retuneo del jugador y se protegen los bloques frente a física, pistones, explosiones y fuego.
- Los permisos administrativos controlan la creación de mundos y la entrega de bloques.

### Fabric client (pendiente)
- Renderizado avanzado, efectos visuales y sincronización con Paper.
- Nunca decide drops, recompensas, permisos ni acciones del servidor.
- El directorio actual solo contiene documentación; todavía no hay un mod compilable/publicado.

### Resource pack (implementado parcialmente)
- Blockstates, modelos y texturas de los bloques actuales.
- Los modelos de bloque no definen todavía modelos de inventario personalizados.
- Debe mantener compatibilidad con Minecraft Java 1.21.4 y el plugin.

## Mundos y biomas
- `aetherium_celestial` — Islas Celestiales, usa `Biome.PLAINS` como bioma vanilla base.
- `aetherium_draconic` — Islas Dracónicas, usa `Biome.BADLANDS` como bioma vanilla base.
- No son biomas nativos personalizados ni perfiles de región persistidos todavía.

## Seguridad de bloques y drops
- Cada bloque virtual se identifica mediante una combinación reservada de instrumento y nota.
- El estado powered no cambia su identidad; ambos estados tienen modelo asignado.
- Las interacciones de retuneo y las actualizaciones de física se cancelan para los bloques reconocidos.
- Pistones, explosiones y fuego no deben mover ni destruir bloques AETHERIUM.
- Un estado desconocido no debe generar drops personalizados.

## Rendimiento
- Generación determinista basada en semilla y coordenadas.
- Trabajo acotado por chunk.
- Sin escaneo de todos los bloques ni tareas costosas cada tick.
- Las entidades personalizadas están fuera del alcance de esta fase.
