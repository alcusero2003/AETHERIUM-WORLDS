# AETHERIUM-WORLDS

Repositorio central de los nuevos biomas, decoraciones, bloques, objetos y estructuras de AETHERIUM.

## Componentes

- **plugin-paper/** — lógica autoritativa del servidor Paper 1.21.4.
- **mod-fabric/** — integración visual y sincronización del cliente Fabric 1.21.4.
- **resource-pack/** — texturas, modelos, sonidos y recursos visuales.
- **shared-data/** — identificadores y definiciones compartidas entre componentes.
- **docs/** — arquitectura, compatibilidad e instalación.

## Requisitos objetivo

- Minecraft: 1.21.4
- Servidor: Paper 1.21.4
- Cliente: Fabric 1.21.4
- Java: 21

## Principio técnico

Paper no registra identificadores nativos de bloques o biomas personalizados. La primera versión implementará bloques y biomas virtuales controlados por el servidor, con representación visual mediante el resource pack y, cuando sea necesario, el mod Fabric. Los drops, interacciones, permisos y recompensas siempre se validan en el servidor.

## Estado

Fase inicial: estructura del proyecto y contratos compartidos. Todavía no es una versión instalable ni un lanzamiento beta.
