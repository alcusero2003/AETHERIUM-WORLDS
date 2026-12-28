# Changelog — AETHERIUM-WORLDS

## 1.0.2 — Paper plugin
- Restringida la detección de bloques personalizados a mundos cuyo nombre comienza con `aetherium_`.
- Los Note Blocks vanilla en otros mundos ya no pueden confundirse con bloques AETHERIUM por coincidencia de instrumento y nota.
- Se conservan los identificadores, modelos y CustomModelData existentes.

## 1.0.0 — Paper plugin / 0.6.0 — Resource pack
- Añadidas dos especies arbóreas completas: Árbol Nimbo y Árbol Brasaférrea.
- Cada especie tiene bloques independientes de tronco y hojas, modelos 3D propios y texturas específicas de corteza y follaje.
- Se agregan cuatro identificadores nuevos sin alterar los IDs ni CustomModelData de los bloques anteriores.
- Las variantes Note Block y los modelos de inventario quedan registrados para ambas especies.


## 0.9.0 — Paper plugin / 0.5.0 — Resource pack
- Añadidos cuatro bloques y objetos decorativos para Islas Celestiales: mármol, pilar rúnico, pedestal de jade y farol arquitectónico.
- Añadidos cuatro elementos para Islas Dracónicas: ladrillos de basalto, losas de obsidiana, pilar de escamas y brasero ornamental.
- Se amplía el registro Paper, los estados Note Block, los modelos de inventario y la generación de texturas 32×32.
- Se conservan los IDs y los CustomModelData existentes; los ocho nuevos modelos se agregan al final del registro.


## 0.8.1 — Paper plugin / 0.4.2 — Resource pack
- Las tres lámparas dracónicas ahora se colocan normalmente sobre superficies y se suspenden al hacer clic en la cara inferior de un bloque sólido.
- Se agregaron modelos colgantes independientes y una textura pixel-art de cadena metálica.
- La luz auxiliar se coloca debajo de las lámparas suspendidas y encima de las apoyadas, y se retira al romperlas.
- Se conserva el mismo objeto de inventario: la orientación se determina al colocarlo.


## 0.8.0 — Paper plugin
- Añadido `/aw setspawn [celestial|draconic]` para fijar los lobbies desde la ubicación y orientación actuales del administrador.
- Las posiciones de lobby se guardan en config.yml y persisten tras reinicios.
- Los viajes `/aw celestial`, `/aw draconic` y `/aw tp <mundo>` llevan al spawn personalizado.
- Añadido control de primera entrada por mundo: jugadores que lleguen inicialmente mediante portales o teletransportes externos son enviados al lobby correspondiente.
- El registro de primera visita se guarda en los datos persistentes del jugador.

## 0.7.0 — Paper plugin
- Añadido el alias corto `/aw`.
- Añadido teletransporte a los mundos con `/aw celestial`, `/aw draconic` y `/aw tp <mundo>`.
- El comando de viaje carga las carpetas de mundos guardadas después de reiniciar el servidor y solo genera el mundo cuando todavía no existe.
- Los mundos existentes conservan terreno y punto de aparición; ya no es necesario ejecutar `create` para volver a entrar.
- Separado el permiso de viaje (jugadores por defecto) del permiso administrativo de creación.
- Añadida autocompletación de comandos y subcomandos.

## 0.4.1 — Resource pack QA
- Corregidas las definiciones modernas de objetos de Minecraft 1.21.4 para los 20 modelos de herramientas y los 8 materiales en bruto/lingotes.
- Se agregaron validaciones automáticas de referencias a modelos y texturas AETHERIUM en el workflow.

## 0.6.0 — Paper plugin / 0.4.0 — Resource pack
- Efectos de partículas y sonido al colocar o romper cristales celestiales y dracónicos.
- Texturas de cristales con facetas, fracturas luminosas y vetas de piedra volcánica refinadas.
- Versionado y guía de instalación sincronizados con AETHERIUM-VISUALS 0.4.0.

## 0.3.1 — Paper plugin
- Compatibilidad corregida con Paper 1.21.4: las herramientas usan los nombres modernos de encantamientos de Bukkit.

## 0.3.0
- Añadidas 20 herramientas AETHERIUM con estadísticas y recetas diferenciadas.

## 0.2.1
- En creativo se pueden retirar menas AETHERIUM sin necesitar un pico de netherite.

## 0.2.0
- Rediseño de lámparas dracónicas y nuevos minerales originales.

## 0.1.0
- Primera versión de mundos flotantes, bloques personalizados y resource pack.
