# AETHERIUM-WORLDS

**Versión actual: 0.2.0** · Minecraft Java 1.21.4 · Paper + resource pack

Plugin Paper: `plugin-paper/VERSION` · Resource pack: `resource-pack/VERSION`.

Consulta [CHANGELOG.md](CHANGELOG.md) para ver cambios y [VERSION](VERSION) para identificar la versión instalada.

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

- Todas las menas exigen un pico de netherite. Con cualquier pico inferior, la rotura se cancela y no se pierde el bloque.
- Sin Toque de Seda, la mena entrega su material en bruto AETHERIUM.
- El horno y el alto horno convierten el material en bruto en su lingote.
- Fortuna aumenta la cantidad de Auralita, Nébularis y Vulkarita; la Draconita se mantiene como recurso raro.
- Los materiales tienen identificadores PDC propios y modelos/texturas de inventario independientes.
- Estos lingotes son la base prevista para la siguiente etapa: herramientas y equipo superiores a la netherite. Esas herramientas todavía no están implementadas en 0.2.0.

## Estado de desarrollo
- Generación determinista de islas principales y pequeños islotes satélite a distintas alturas y tamaños.
- Siluetas irregulares con variación de borde de baja frecuencia, sin generación aleatoria por bloque.
- Superficies con variación de relieve y capas de suelo, roca y piedra profunda.
- Cavernas interiores y vetas minerales agrupadas.
- Jardines de cristales, pozas celestiales, respiraderos de magma y agujas volcánicas.
- 15 identidades de bloques AETHERIUM: 12 bloques de terreno/minerales y 3 lámparas dracónicas.
- 15 modelos de bloque; texturas pixel-art de 32×32 generadas por script.
- Las lámparas usan un bloque de luz auxiliar cuando el espacio superior está libre.
- Sin criaturas ni entidades personalizadas por ahora.
- Generación limitada a la creación de chunks; no hay escaneos por tick.

## Comandos
Con el plugin instalado y permisos de operador:
- `/aetheriumworld create celestial`
- `/aetheriumworld create draconic`
- `/aetheriumblock give celestial_crystal`
- `/aetheriumblock give draconic_lantern`
- `/aetheriumblock give draconic_wall_lamp`
- `/aetheriumblock give draconic_heart_lamp`
- `/aetheriumblock giveitem auralita raw`
- `/aetheriumblock giveitem auralita ingot`
- Los IDs de minerales para `giveitem` son `auralita`, `nebularis`, `vulkarita` y `draconita`.

## Compilar
- Paper: el workflow **Build AETHERIUM-WORLDS** compila el plugin con Java 21 y publica el JAR.
- Resource pack: **Build AETHERIUM resource pack** genera las texturas PNG y publica un ZIP instalable.

## Crear mundos
Nombres internos: `aetherium_celestial` y `aetherium_draconic`.

## Limitación técnica actual
Paper no registra IDs nativos personalizados de bloques o biomas. Los 15 bloques usan estados Note Block como portadores, con identidad validada por el servidor y modelos/texturas del resource pack. Los mundos usan los biomas vanilla base Plains y Badlands como aproximación visual; todavía no existen biomas nativos AETHERIUM ni un mod Fabric funcional. Los ítems de mineral se basan en PAPER con CustomModelData y PDC para mantener su identidad y recetas en servidor.
