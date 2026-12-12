# AETHERIUM-WORLDS\n\n**Versión actual: 0.1.2** · Minecraft Java 1.21.4 · Paper + resource pack\n\nPlugin Paper: `plugin-paper/VERSION` · Resource pack: `resource-pack/VERSION`.\n\nConsulta [CHANGELOG.md](CHANGELOG.md) para ver cambios y [VERSION](VERSION) para identificar la versión instalada.

Repositorio central de los dos mundos flotantes de AETHERIUM: generadores, bloques, minerales, cuevas, decoraciones y recursos visuales.

## Mundos
- **Islas Celestiales:** islas verdes de piedra fría, tierra celeste, cristales violetas y minerales aetéricos.
- **Islas Dracónicas:** islas volcánicas de roca oscura, tierra rojiza, vetas de oro, magma y núcleo dracónico.

## Estado de desarrollo
- Generación determinista de islas principales y pequeños islotes satélite a distintas alturas y tamaños.
- Siluetas irregulares con variación de borde de baja frecuencia, sin generación aleatoria por bloque.
- Superficies con variación de relieve y capas de suelo, roca y piedra profunda.
- Cavernas interiores y vetas minerales agrupadas.
- Jardines de cristales, pozas celestiales, respiraderos de magma y agujas volcánicas.
- Cintas colgantes de agua/lava y ruinas antiguas poco frecuentes.
- 15 identidades de bloques AETHERIUM: 12 bloques de terreno/minerales y 3 lámparas dracónicas.
- 15 modelos de bloque y 15 texturas pixel-art de 32×32 generadas por script.
- Las lámparas usan un bloque de luz auxiliar cuando el espacio superior está libre.
- Las cuatro menas entregan recursos al picarlas con el nivel de pico requerido; Fortuna mejora cobre, diamante y oro, mientras Toque de Seda conserva el bloque AETHERIUM.
- Los bloques portadores están protegidos frente a retuneo, actualizaciones de física, pistones, explosiones y fuego.
- Sin criaturas ni entidades personalizadas por ahora.
- Selección de terreno optimizada con hashes deterministas para evitar crear un objeto aleatorio por bloque.
- Generación limitada a la creación de chunks; no hay escaneos por tick.

## Componentes
- **plugin-paper/** — lógica autoritativa del servidor Paper 1.21.4.
- **mod-fabric/** — esqueleto documental; el mod cliente todavía no está implementado ni publicado.
- **resource-pack/** — modelos, blockstates y texturas.
- **shared-data/** — futuras definiciones compartidas.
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
- `/aetheriumblock give draconic_lantern`
- `/aetheriumblock give draconic_wall_lamp`
- `/aetheriumblock give draconic_heart_lamp`

## Limitación técnica actual
Paper no registra IDs nativos personalizados de bloques o biomas. Los 15 bloques usan estados Note Block como portadores, con identidad validada por el servidor y modelos/texturas del resource pack. Los mundos usan los biomas vanilla base Plains y Badlands como aproximación visual; todavía no existen biomas nativos AETHERIUM ni un mod Fabric funcional. Los ítems personalizados también conservan el icono de Note Block en el inventario en esta versión inicial.
