# AETHERIUM-WORLDS

Repositorio central de los dos mundos flotantes de AETHERIUM: generadores, bloques, minerales, cuevas, decoraciones y recursos visuales.

## Mundos
- **Islas Celestiales:** islas verdes de piedra fría, tierra celeste, cristales violetas y minerales aetéricos.
- **Islas Dracónicas:** islas volcánicas de roca oscura, tierra rojiza, vetas de oro, magma y núcleo dracónico.

## Estado de desarrollo
- Generación determinista de islas flotantes a distintas alturas y tamaños.
- Superficies con variación de relieve y capas de suelo, roca y piedra profunda.
- Cavernas interiores y vetas minerales agrupadas.
- Jardines de cristales, pozas celestiales, respiraderos de magma y agujas volcánicas.
- Cintas colgantes de agua/lava conectadas al borde de algunas islas.
- Ruinas antiguas pequeñas y poco frecuentes, distintas en cada mundo.
- 12 identidades de bloques AETHERIUM mediante estados portadores Note Block.
- Resource pack inicial con 12 modelos y texturas pixel-art de 32×32 generadas por script.
- Sin criaturas ni entidades personalizadas por ahora.
- Generación limitada a la creación de chunks; no hay escaneos por tick.

## Componentes
- **plugin-paper/** — lógica autoritativa del servidor Paper 1.21.4.
- **mod-fabric/** — futura integración visual y sincronización del cliente Fabric 1.21.4.
- **resource-pack/** — modelos y texturas.
- **shared-data/** — identificadores y definiciones compartidas.
- **tools/** — generadores de assets.
- **docs/** — arquitectura e instalación.

## Compilar
- Paper: el workflow **Build AETHERIUM-WORLDS** compila el plugin con Java 21 y publica el JAR.
- Resource pack: **Build AETHERIUM resource pack** genera las texturas PNG y publica un ZIP instalable.

## Crear mundos
Con el plugin instalado y permisos de operador:
- `/aetheriumworld create celestial`
- `/aetheriumworld create draconic`

Nombres internos: `aetherium_celestial` y `aetherium_draconic`.

## Bloques de prueba
- `/aetheriumblock give celestial_crystal`
- `/aetheriumblock give draconic_core_ore`

**Nota técnica:** Paper no registra IDs nativos personalizados de bloques o biomas. Los bloques actuales usan estados Note Block como portadores, con identidad del servidor y modelos/texturas del resource pack. El mod Fabric permitirá ampliar la presentación y sincronización visual. No son todavía bloques nativos registrados por Minecraft.
