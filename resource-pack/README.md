# AETHERIUM-WORLDS Resource Pack

Paquete visual para Minecraft Java 1.21.4 (pack format 46).

## Texturas iniciales
- 12 texturas pixel-art de 32×32 generadas de forma determinista.
- Paletas diferenciadas: piedra celeste, tierra verde, cristal violeta, piedra profunda celeste, cobre y diamante aetéricos; roca volcánica, magma, oro, núcleo y piedra profunda dracónica.
- Modelos cúbicos para los 12 identificadores de bloque.
- Los estados Note Block usados como portadores se redirigen a modelos AETHERIUM; los demás estados mantienen el modelo vanilla.

## Compilación
Ejecutar `python tools/generate_textures.py` desde la raíz del repositorio.
El workflow **Build AETHERIUM resource pack** genera los PNG y empaqueta el ZIP descargable como artefacto de GitHub Actions.

Estas texturas son una primera base visual ligera. Se pueden sustituir por arte final de mayor detalle sin cambiar los IDs, drops ni la lógica del servidor.
