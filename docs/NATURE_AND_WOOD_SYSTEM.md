# AETHERIUM — Sistema de naturaleza, madera y alimentos

Objetivo: que los recursos nuevos se comporten de forma coherente con Minecraft y que el servidor conserve Paper 1.21.4.

## Decisión de arquitectura: Paper 1.21.4 + Fabric cliente

La arquitectura queda fijada: **no se migra el servidor a Fabric**. Se conserva Paper para proteger los plugins y sistemas existentes. AETHERIUM-VISUALS seguirá siendo un mod Fabric de cliente y el resource pack aportará los modelos y texturas.

Límites técnicos que deben respetarse:
- El mod Fabric de cliente no registra bloques en el servidor Paper.
- La API pública de Paper no permite registrar nuevos tipos de bloque con estados, colisiones y física propios.
- Los bloques NoteBlock portadores actuales tienen colisión cúbica completa. No sirven como hojas, flores ni plantas no sólidas.
- Los bloques vanilla de hojas tienen sus propias reglas de decaimiento y reconocimiento de troncos. Un NoteBlock personalizado no cuenta como tronco vanilla para esas reglas.
- No se debe presentar una entidad visual como si fuera un bloque nativo con colisión, soporte y física vanilla.

## Estrategia de implementación para Paper

Se utilizará una solución híbrida, con funciones separadas:
1. **Troncos y madera sólida:** bloques portadores cúbicos del plugin, con modelos del resource pack. Se gestionarán colocación, orientación visual, rotura, drops y protección desde Paper.
2. **Copas y follaje no sólido:** prototipo mediante entidades de visualización ligeras (ItemDisplay) con modelos cúbicos de copa, no mediante NoteBlocks sólidos. El plugin será dueño de su persistencia y de su interacción. Se agrupará el follaje por copa o sección para evitar una entidad por hoja.
3. **Interacción:** las zonas de interacción se implementarán de forma explícita y acotada; no se añadirán hitboxes enormes ni entidades por cada píxel. La rotura de un segmento deberá actualizar su visual y sus drops sin borrar árboles vecinos.
4. **Generación:** los árboles se generarán de forma determinista durante la generación del mundo para decidir especie, posición, altura y forma. La creación/restauración de las entidades visuales se hará en el ciclo de carga del chunk, en el hilo principal y con etiquetas persistentes para no duplicarlas.
5. **Persistencia y limpieza:** las entidades se identificarán con PersistentDataContainer y UUID/clave de árbol estable. Al descargar y volver a cargar un chunk no deben duplicarse; al romper un árbol deben limpiarse solo sus propias piezas.
6. **Rendimiento:** priorizar copas agrupadas, pocos elementos por árbol, sin tareas por tick ni escaneos globales. Probar primero en un mundo de desarrollo con una densidad baja.

Esta estrategia **no equivale a bloques de hojas vanilla**: el follaje será una decoración interactiva gestionada por el plugin. Si una prueba de Paper 1.21.4 demuestra que el modelo agrupado o la persistencia no son fiables, se detiene esa vía y se corrige antes de expandirla; no se sustituye silenciosamente por hojas sólidas.

## Dirección artística obligatoria

Todo el contenido nuevo debe respetar el lenguaje visual de Minecraft: geometría cúbica, siluetas escalonadas, caras planas, texturas pixel-art y proporciones construidas por bloques. Los árboles tendrán troncos cuadrados y copas por capas de bloques; nada de troncos cilíndricos, copas esféricas ni superficies suaves/anime. Las nuevas piezas deben tener siluetas y funciones propias, no ser simples recolores.

## Árboles y madera

Especies iniciales:
- **Árbol Nimbo**, Islas Celestiales: tronco y madera pálidos con nudos; copa en capas escalonadas, clara y ligera.
- **Árbol Brasaférrea**, Islas Dracónicas: tronco cuadrado carbonizado con vetas de brasa; copa angulosa y espinosa.

Cada especie debe tener:
- Tronco orientable visualmente en X/Y/Z, con variante pelada.
- Bloque de madera (seis caras de corteza), madera pelada y tablones.
- Copa visual no sólida, agrupada por secciones y con interacción controlada.
- Tijeras y Toque de Seda con drops definidos por el plugin.
- Recetas de tablones, palos, mesa de trabajo, losas, escaleras, vallas, puertas, trampillas, botones, placas de presión, carteles y carteles colgantes. Barcos y cofres-barco solo si se puede reproducir su mecánica sin exploits.
- Hacha para cortar y pelar; sonidos, partículas, velocidad y drops coherentes con madera vanilla.

No se habilitará decaimiento vanilla en follaje personalizado mientras sus troncos no sean bloques vanilla reconocidos por el motor. El plugin deberá controlar explícitamente la integridad de las secciones de copa y sus drops.

## Prototipo obligatorio antes de ampliar

Primero se implementará **un único árbol Nimbo de prueba**, con estas fases:
1. Modelo de copa cúbico agrupado y liviano en el resource pack.
2. Tronco sólido con el portador actual, sin cambiar IDs ya publicados.
3. Creación de la copa visual al cargar el chunk, con etiqueta persistente y protección contra duplicados.
4. Interacción/rotura controlada, drops y limpieza de las piezas asociadas.
5. Prueba de descarga y recarga de chunk, reinicio del servidor y cruce de límites de chunk.
6. Revisión del coste de entidades y del aspecto en cliente Fabric 1.21.4.

El prototipo no se considera terminado hasta superar todas esas pruebas. Después se añade Brasaférrea y recién entonces se expande la generación natural.

## Generación de árboles

Tomar como referencia la arquitectura de árboles vanilla: configuración de árbol (tronco, follaje, tamaño y decoradores), colocador de tronco, colocador de follaje y comprobación de espacio/suelo. Adaptar esa lógica al generador determinista de AETHERIUM.

Variantes por especie:
- Árbol pequeño, mediano y grande con alturas y radios de copa distintos.
- Variación determinista por semilla y coordenadas para que chunks vecinos no generen árboles diferentes al cruzar su borde.
- Cada árbol tendrá un chunk ancla y un volumen acotado. No se cortará una copa arbitrariamente al borde del chunk.
- Validar suelo, espacio libre, altura de mundo y límites de chunk antes de colocarlo.
- No generar dentro de ruinas, minerales expuestos, agua/lava ni zonas de spawn.
- La generación se ejecutará durante la generación de chunks; no habrá escaneos por tick.

## Flora

Diseñar especies con siluetas y funciones diferentes, no recolores:
- Flores de tallo corto y alto.
- Flores agrupadas de pétalos.
- Hierbas y helechos de distintas alturas.
- Plantas colgantes para bordes de islas.
- Brotes/arbustos y plantas luminosas propias de cada mundo.

Las plantas no sólidas utilizarán el mismo principio de visualización agrupada e interacción acotada, con reglas de soporte, colocación, rotura, drops y propagación gestionadas por el plugin. No usar NoteBlocks sólidos para simular plantas.

## Alimentos

Alimentos iniciales propuestos:
- Celestial: fruto de nube y baya de rocío.
- Dracónico: fruto de brasa y hongo volcánico.

Cada alimento debe definir hambre, saturación, tiempo de consumo, animación, sonido, stack máximo y efectos (si corresponde). Los efectos deben ser moderados y tener duración/recarga definida; no aplicar efectos permanentes por comer repetidamente. Añadir drops y recetas vinculados a la flora, sin reemplazar alimentos vanilla.

## Compatibilidad y validación

- Minecraft Java 1.21.4, Java 21, Paper + Fabric cliente.
- No cambiar IDs, CustomModelData ni recetas vanilla existentes.
- Compilar el plugin; validar JSON/modelos y revisar el registro de entidades.
- Probar colocación, rotura, herramientas, drops, persistencia, duplicación tras recarga y rendimiento.
- Mantener el coste de generación bajo para el hardware modesto y una beta de 20–30 jugadores.
- No fusionar el PR ni instalar en el servidor de producción sin aprobación.