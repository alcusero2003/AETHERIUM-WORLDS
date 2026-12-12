# AETHERIUM-WORLDS

**Versión del repositorio: 0.2.1** · Minecraft Java 1.21.4

- Plugin Paper: `0.2.1`
- Resource pack: `0.2.0`

Consulta [CHANGELOG.md](CHANGELOG.md) para ver cambios.

Repositorio central de los dos mundos flotantes de AETHERIUM: generadores, bloques, minerales, cuevas, decoraciones y recursos visuales.

## Mundos
- **Islas Celestiales:** islas verdes de piedra fría, tierra celeste, cristales violetas y minerales aetéricos.
- **Islas Dracónicas:** islas volcánicas de roca oscura, tierra rojiza, vetas de Vulkarita y Draconita.

## Minerales AETHERIUM
| Mundo | Mena | Material en bruto | Lingote |
|---|---|---|---|
| Celestial | Mena de Auralita | Auralita en bruto | Lingote de Auralita |
| Celestial | Mena de Nébularis | Nébularis en bruto | Lingote de Nébularis |
| Dracónico | Mena de Vulkarita | Vulkarita en bruto | Lingote de Vulkarita |
| Dracónico | Mena de Draconita | Draconita en bruto | Lingote de Draconita |

- Todas las menas exigen un pico de netherite en supervivencia/aventura. Con cualquier pico inferior, la rotura se cancela y no se pierde el bloque.
- En creativo se pueden retirar libremente y no sueltan materiales.
- Sin Toque de Seda, la mena entrega su material en bruto AETHERIUM.
- El horno y el alto horno convierten el material en bruto en su lingote.
- Fortuna aumenta la cantidad de Auralita, Nébularis y Vulkarita; la Draconita se mantiene como recurso raro.
- Los materiales tienen identificadores PDC propios y modelos/texturas de inventario independientes.
- Estos lingotes son la base prevista para la siguiente etapa: herramientas y equipo superiores a la netherite. Esas herramientas todavía no están implementadas.

## Lámparas dracónicas
- **Farol del Dragón Ancestral:** estructura enjaulada con núcleo luminoso y remate dorado.
- **Antorcha Cabeza de Dragón:** cabeza proyectada desde una placa mural, con ojos y cuernos.
- **Lámpara Corazón Dracónico:** núcleo con silueta escalonada de corazón.

## Comandos
Con el plugin instalado y permisos de operador:
- `/aetheriumworld create celestial`
- `/aetheriumworld create draconic`
- `/aetheriumblock give draconic_lantern`
- `/aetheriumblock give draconic_wall_lamp`
- `/aetheriumblock give draconic_heart_lamp`
- `/aetheriumblock giveitem auralita raw`
- `/aetheriumblock giveitem auralita ingot`
- Los IDs para `giveitem` son `auralita`, `nebularis`, `vulkarita` y `draconita`.

## Compilar
- Paper: workflow **Build AETHERIUM-WORLDS** con Java 21.
- Resource pack: workflow **Build AETHERIUM resource pack**, genera texturas y ZIP instalable.

## Limitación técnica
Paper no registra IDs nativos personalizados de bloques o biomas. Los bloques usan estados Note Block como portadores, con identidad validada por el servidor y modelos/texturas del resource pack. Los mundos usan biomas vanilla base como aproximación; todavía no existen biomas nativos AETHERIUM ni un mod Fabric funcional.
