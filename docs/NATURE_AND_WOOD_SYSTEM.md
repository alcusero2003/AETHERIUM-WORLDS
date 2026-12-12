# AETHERIUM — Sistema de naturaleza, madera y alimentos

Objetivo: que los recursos nuevos se comporten como sistemas de Minecraft, no como simples modelos decorativos.

## Regla de arquitectura

Los bloques personalizados actuales usan Note Block como bloque portador. Eso permite identificar IDs en Paper y cambiar el modelo con el resource pack, pero conserva la colisión cúbica del Note Block y no aporta por sí solo estados nativos de hojas, ejes de tronco, orientación, agua, crecimiento ni colocación vegetal. No se deben simular hojas o flores como bloques cúbicos y declarar que su comportamiento es vanilla.

La implementación completa debe coordinar el mod Fabric AETHERIUM-VISUALS (bloques registrados, geometría/colisión y renderizado cliente), el plugin Paper (permisos, drops, recetas, persistencia y generación) y el resource pack (texturas/modelos).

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
