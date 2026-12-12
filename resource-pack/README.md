# AETHERIUM-WORLDS Resource Pack\n\n**Versión del paquete: 0.1.1**

Paquete visual para Minecraft Java 1.21.4 (pack format 46).

## Bloques y lámparas
- 12 texturas de terreno y minerales de los mundos celestiales y dracónicos.
- Los cristales celestial y dracónico ahora tienen geometría de racimos 3D, con varias puntas y una base pétrea; dejan de ser cubos recoloreados.
- 3 lámparas dracónicas con modelos 3D de bloque:
  - **Farol del Dragón Ancestral**: farol de pie con estructura metálica, cuernos y núcleo ígneo.
  - **Antorcha Cabeza de Dragón**: aplique mural con hocico, ojos encendidos y cresta.
  - **Lámpara Corazón Dracónico**: brasero ceremonial con un núcleo de fuego suspendido.
- Las lámparas emiten luz de nivel 14 mediante un bloque de luz auxiliar invisible administrado por el plugin.
- Los estados Note Block reservados para AETHERIUM se redirigen a sus modelos; el resto conserva el modelo vanilla.

## Iconos de inventario y mano
- Los 15 bloques usan modelos propios también como objetos en inventario, mano, suelo y marcos.
- El plugin asigna `custom_model_data` del 1001 al 1015; `assets/minecraft/items/note_block.json` selecciona el modelo correspondiente con `range_dispatch`.
- El modelo de reserva mantiene el aspecto vanilla de Note Block para cualquier Note Block sin metadatos AETHERIUM.
- Compatible con el sistema de definiciones de objetos introducido en Minecraft Java 1.21.4 (pack format 46).

## Módulo Fabric
El módulo `mod-fabric` sigue siendo un esqueleto de documentación: todavía no hay un JAR cliente. Los modelos actuales se muestran mediante el paquete de recursos y el plugin Paper; no requieren instalar un mod Fabric.

## Compilación
Ejecutar `python tools/generate_textures.py` desde la raíz del repositorio.
El workflow **Build AETHERIUM resource pack** genera las texturas y empaqueta el ZIP como artefacto de GitHub Actions.

Las texturas actuales son una base pixel-art ligera de 32×32. Los modelos pueden recibir más geometría y arte final sin cambiar la identidad de los bloques.
