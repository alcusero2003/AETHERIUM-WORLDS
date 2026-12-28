# AETHERIUM-WORLDS Resource Pack

**Versión:** 0.6.1  
**Minecraft Java:** 26.4.1 · **Resource pack format:** 104.0 (min/max)

Paquete visual para los mundos Celestial y Dracónico. Las texturas se generan de forma determinista con pixel-art de 32×32 para mantener un tamaño ligero y un estilo coherente.

## Materiales incluidos
- Tierra, piedra y piedra abisal Celestial.
- Cristal Celestial facetado y minerales de Auralita y Nébularis.
- Tierra, piedra y piedra abisal Dracónica.
- Cristal Dracónico, minerales de Vulkarita y Draconita.
- Tres lámparas dracónicas con geometría 3D en variantes apoyadas y suspendidas: farol ancestral, aplique mural y corazón dracónico.
- Texturas de minerales en bruto, lingotes y herramientas AETHERIUM.
- Ocho nuevos bloques/objetos decorativos: mármol, pilar rúnico, pedestal de jade y farol celestial; ladrillos de basalto, losas de obsidiana, pilar de escamas y brasero dracónico.
- Modelos 3D de pilares, pedestales, faroles y braseros; texturas deterministas de 32×32.
- Dos especies de árboles con geometrías independientes: Árbol Nimbo (tronco y copa nubosa) y Árbol Brasaférrea (tronco retorcido y follaje espinoso).

## Integración técnica
- Los bloques del servidor usan Note Block como bloque portador. En las lámparas, `powered=false` selecciona el modelo apoyado y `powered=true` el modelo colgante; el plugin decide el estado según la cara de colocación.
- Los objetos usan Custom Model Data del 1001 al 1027.
- En Minecraft 26.4.1, los materiales (2001–2008) y las 20 herramientas (3001–3020) usan definiciones modernas en `assets/minecraft/items/` con `range_dispatch`; no dependen únicamente de los antiguos `overrides`.
- Los Note Blocks normales mantienen su representación vanilla.
- El plugin Paper 1.0.0 administra la identidad, colocación, drops y efectos de interacción.
- El mod cliente AETHERIUM-VISUALS 0.6.1 agrega partículas ambientales y efectos de fluidos sincronizados por mundo.
- No requiere shaders ni GeckoLib.

## Generación y validación
Desde la raíz del repositorio:
```bash
python tools/generate_textures.py
```
El workflow **Build AETHERIUM resource pack** genera las imágenes PNG, valida los JSON y empaqueta el ZIP como artefacto de GitHub Actions.

El paquete se publica como artefacto independiente: `AETHERIUM-WORLDS-Resource-Pack-0.6.1`.
