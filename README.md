# AETHERIUM-WORLDS

**Versión: 0.3.0** · Minecraft Java 1.21.4 · Paper

- Plugin Paper: `0.3.0`
- Resource pack: `0.3.0`

Repositorio de los mundos flotantes, bloques, minerales, herramientas, decoraciones y recursos visuales de AETHERIUM.

## Mundos
- **Islas Celestiales:** islas verdes de piedra fría, tierra celeste, cristales y vetas de Auralita y Nébularis.
- **Islas Dracónicas:** islas volcánicas de roca oscura, tierra rojiza y vetas de Vulkarita y Draconita.

## Minerales
| Mundo | Mena | Material en bruto | Lingote |
|---|---|---|---|
| Celestial | Mena de Auralita | Auralita en bruto | Lingote de Auralita |
| Celestial | Mena de Nébularis | Nébularis en bruto | Lingote de Nébularis |
| Dracónico | Mena de Vulkarita | Vulkarita en bruto | Lingote de Vulkarita |
| Dracónico | Mena de Draconita | Draconita en bruto | Lingote de Draconita |

Las menas requieren un pico de netherite como mínimo. Sin Toque de Seda entregan su material en bruto; horno y alto horno lo funden en lingotes. Fortuna beneficia a Auralita, Nébularis y Vulkarita; Draconita permanece como recurso raro.

## Herramientas AETHERIUM
Hay 20 herramientas personalizadas: pico, hacha, pala, azada y espada para cada material.

| Familia | Especialidad | Estadísticas destacadas |
|---|---|---|
| Auralita | Minería veloz | Eficiencia VII, Fortuna III en pico |
| Nébularis | Resistencia y equilibrio | Irrompibilidad VIII, Fortuna II en pico |
| Vulkarita | Combate ígneo | Filo VII–VIII y Aspecto ígneo II en armas |
| Draconita | Máximo poder | Eficiencia VIII, Irrompibilidad IX, Filo X en espada |

Fabricación: combina la herramienta de netherite correspondiente con cuatro lingotes del material AETHERIUM. Las recetas son shapeless y reconocen los lingotes auténticos mediante sus datos internos, no por el nombre visible.

Las herramientas usan ítems de netherite como soporte técnico, con identificadores internos, encantamientos y modelos/texturas personalizados. No son materiales vanilla nuevos; el servidor valida sus datos propios.

## Lámparas dracónicas
- **Farol del Dragón Ancestral:** farol enjaulado con núcleo luminoso.
- **Antorcha Cabeza de Dragón:** cabeza mural con cuernos y ojos.
- **Lámpara Corazón Dracónico:** núcleo con silueta de corazón.

## Comandos administrativos
- `/aetheriumworld create celestial`
- `/aetheriumworld create draconic`
- `/aetheriumblock give draconic_lantern`
- `/aetheriumblock giveitem draconita ingot`
- `/aetheriumtool give draconita espada`
- `/aetheriumtool give auralita pico`

Materiales válidos: `auralita`, `nebularis`, `vulkarita`, `draconita`.
Categorías válidas: `pico`, `hacha`, `pala`, `azada`, `espada`.

## Compilación
- Paper: workflow **Build AETHERIUM-WORLDS** con Java 21.
- Resource pack: workflow **Build AETHERIUM resource pack**, genera las texturas PNG y el ZIP.

## Limitación técnica
Paper no registra IDs nativos personalizados de bloques o biomas. Los bloques usan estados Note Block como portadores y los ítems usan materiales vanilla con PDC y CustomModelData. Los modelos propios requieren el resource pack. Todavía no hay un mod Fabric funcional ni biomas nativos AETHERIUM.
