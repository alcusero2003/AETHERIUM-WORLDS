# AETHERIUM — Sistema de naturaleza, madera y alimentos

Objetivo: que los recursos nuevos se comporten como sistemas de Minecraft, no como simples modelos decorativos.

## Regla de arquitectura

Los bloques personalizados actuales usan Note Block como bloque portador. Eso permite identificar IDs en Paper y cambiar el modelo con el resource pack, pero conserva la colisión cúbica del Note Block y no aporta por sí solo estados nativos de hojas, ejes de tronco, orientación, agua, crecimiento ni colocación vegetal. No se deben simular hojas o flores como bloques cúbicos y declarar que su comportamiento es vanilla.

La implementación completa debe coordinar el mod Fabric AETHERIUM-VISUALS (bloques registrados, geometría/colisión y renderizado cliente), el plugin Paper (permisos, drops, recetas, persistencia y generación) y el resource pack (texturas/modelos).

## Restricción técnica Paper + Fabric (decisión obligatoria antes de implementar bloques naturales)

El mod AETHERIUM-VISUALS que existe hoy es **solo cliente**. Un mod cliente no puede añadir IDs de bloques al registro de un servidor Paper. Paper tampoco permite registrar bloques nuevos con estados y colisiones nativas mediante su API pública. Por lo tanto, no se debe afirmar que el cliente por sí solo puede crear bloques reales sincronizados con Paper.

Hay dos arquitecturas válidas, con compromisos distintos:

1. **Conservar Paper (recomendado para no romper los plugins actuales):** usar bloques vanilla como portadores cuando sus propiedades físicas sean adecuadas, y entidades visuales/interactivas para decoraciones no sólidas. El plugin debe gestionar identidad, drops, persistencia, colocación y rotura. No se puede prometer comportamiento idéntico al de un bloque nativo para todos los tipos.
2. **Usar un servidor Fabric modificado:** registrar bloques reales, estados de tronco/hojas, colisiones, recetas y generación como contenido nativo. Esto requiere convertir o reemplazar el servidor Paper y revisar la compatibilidad de los plugins existentes; un mod Fabric de cliente no basta.

No se debe implementar una mezcla que muestre hojas como cubos sólidos, troncos sin orientación o flores con colisión completa y llamarla comportamiento vanilla. Antes de elegir, mantener el generador actual y los bloques existentes intactos.

## Dirección artística obligatoria

Todo el contenido nuevo debe respetar el lenguaje visual de Minecraft: geometría cúbica, siluetas escalonadas, caras planas, texturas pixel-art y proporciones construidas por bloques. Los árboles tendrán troncos cuadrados y copas por capas de bloques; nada de troncos cilíndricos, copas esféricas ni superficies suaves/anime. Las nuevas piezas deben tener siluetas y funciones propias, no ser simples recolores.

## Árboles y madera

Especies iniciales:
- Árbol Nimbo, Islas Celestiales: tronco y madera pálidos con nudos; hojas en capas de copa nubosa.
- Árbol Brasaférrea, Islas Dracónicas: tronco retorcido carbonizado con vetas de brasa; follaje anguloso y espinoso.

Cada especie debe tener:
- Tronco orientable en ejes X/Y/Z, con variante pelada.
- Bloque de madera (seis caras de corteza), madera pelada y tablones.
- Hojas con distancia al tronco, persistencia y decaimiento; tijeras y Toque de Seda recogen el bloque de hojas.
- Recetas completas equivalentes a la madera vanilla: tablones, palos, mesa de trabajo, losas, escaleras, vallas, puertas, trampillas, botones, placas de presión, carteles y carteles colgantes. Añadir barcos y cofres-barco solo si la mecánica de navegación se puede reproducir sin exploits.
- Hacha para cortar y pelar; sonidos, partículas, velocidad y drops coherentes con madera vanilla.
- Hojas con transparencia/cutout, colisión no sólida y colocación válida.

## Generación de árboles

Tomar como referencia la arquitectura de árboles vanilla de Minecraft: configuración de árbol (tronco, follaje, tamaño y decoradores), colocador de tronco, colocador de follaje y comprobación de espacio/suelo. Reproducir esa lógica en el generador determinista de AETHERIUM, no colocar una columna fija.

Variantes por especie:
- Árbol pequeño, mediano y grande con alturas y radios de copa distintos.
- Variación determinista por semilla y coordenadas para que dos chunks vecinos no generen árboles diferentes al cruzar su borde.
- Validar suelo, espacio libre, altura de mundo y límites de chunk antes de colocar.
- No generar dentro de ruinas, minerales expuestos, agua/lava ni zonas de spawn.
- La generación debe ejecutarse durante generación de chunks, sin escaneos por tick.

## Flora

Diseñar especies con siluetas y funciones diferentes, no recolores:
- Flores de tallo corto y alto.
- Flores agrupadas de pétalos.
- Hierbas y helechos de distintas alturas.
- Plantas colgantes para bordes de islas.
- Brotes/arbustos y plantas luminosas propias de cada mundo.

Reproducir reglas vanilla según la planta: soporte válido, colocación, rotura al perder soporte, drop, posibilidad de propagación/crecimiento cuando aplique y renderizado no cúbico. Las flores decorativas no deben emitir luz salvo que su especie lo justifique.

## Alimentos

Alimentos iniciales propuestos:
- Celestial: fruto de nube y baya de rocío.
- Dracónico: fruto de brasa y hongo volcánico.

Cada alimento debe definir hambre, saturación, tiempo de consumo, animación, sonido, stack máximo y efectos (si corresponde). Los efectos deben ser moderados y tener duración/recarga definida; no aplicar efectos permanentes por comer repetidamente. Añadir drops y recetas vinculados a la flora, sin reemplazar alimentos vanilla.

## Compatibilidad y validación

- Minecraft Java 1.21.4, Java 21, Paper + Fabric.
- El mod debe ser la fuente de bloques/estados y geometría cliente; el plugin valida y sincroniza acciones del servidor.
- Resource pack contiene modelos/texturas, no lógica de colisión.
- No cambiar IDs, CustomModelData ni recetas vanilla existentes.
- Compilar plugin y mod; validar JSON/modelos; probar colocación, rotura, tijeras, decaimiento, recetas, hambre/saturación, crecimiento y generación cruzando límites de chunk.
- Mantener el coste de generación bajo para el hardware modesto y una beta de 20–30 jugadores.
