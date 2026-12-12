# AETHERIUM-WORLDS

**Versiones actuales:** Paper plugin `0.3.1` · Resource pack `0.3.0` · Minecraft Java 1.21.4

Repositorio de mundos flotantes, bloques, minerales, herramientas, decoraciones y recursos visuales de AETHERIUM.

## Mundos y minerales
- **Islas Celestiales:** Auralita y Nébularis.
- **Islas Dracónicas:** Vulkarita y Draconita.
- Las menas exigen un pico de netherite como mínimo. Sin Toque de Seda entregan material en bruto; horno y alto horno lo funden en lingotes.

## Herramientas AETHERIUM
20 herramientas: pico, hacha, pala, azada y espada para cada material.

| Familia | Especialidad |
|---|---|
| Auralita | Minería veloz: Eficiencia VII, Fortuna III en pico |
| Nébularis | Equilibrio y resistencia: Irrompibilidad VIII, Fortuna II en pico |
| Vulkarita | Combate ígneo: Filo VII–VIII y Aspecto ígneo II en armas |
| Draconita | Máximo poder: Eficiencia VIII, Irrompibilidad IX, Filo X en espada |

Fabricación: herramienta de netherite correspondiente + cuatro lingotes auténticos del material. Las recetas son shapeless y comprueban los datos internos del lingote.

Las herramientas usan ítems netherite como soporte técnico, con PDC, encantamientos y modelos/texturas personalizados.

## Lámparas dracónicas
- Farol del Dragón Ancestral: farol enjaulado con núcleo luminoso.
- Antorcha Cabeza de Dragón: cabeza mural con cuernos y ojos.
- Lámpara Corazón Dracónico: núcleo con silueta de corazón.

## Comandos administrativos
- `/aetheriumworld create celestial`
- `/aetheriumworld create draconic`
- `/aetheriumtool give draconita espada`
- `/aetheriumtool give auralita pico`
- `/aetheriumblock giveitem draconita ingot`

Materiales: `auralita`, `nebularis`, `vulkarita`, `draconita`.
Categorías: `pico`, `hacha`, `pala`, `azada`, `espada`.

## Compilación
- Paper: workflow **Build AETHERIUM-WORLDS** con Java 21.
- Resource pack: workflow **Build AETHERIUM resource pack**.

## Limitación técnica
Paper no registra IDs nativos personalizados de bloques o biomas. Los bloques usan Note Block como portador y los ítems usan materiales vanilla con PDC y CustomModelData. Los modelos requieren el resource pack. Todavía no hay un mod Fabric funcional ni biomas nativos AETHERIUM.
