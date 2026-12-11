# AETHERIUM-WORLDS

Repositorio central de los dos nuevos mundos flotantes de AETHERIUM: sus generadores, bloques, minerales, decoraciones, objetos y recursos visuales.

## Mundos de la primera etapa

### Islas Celestiales
- Islas flotantes verdes de distintos tamaños y alturas.
- Capas de césped y tierra, piedra, calcita y cristales de amatista.
- Minerales de cobre y diamante, además de bloques luminosos.
- Bioma visual base: llanuras.

### Islas Dracónicas
- Islas flotantes rocosas y volcánicas.
- Suelo árido, terracota, piedra negra y roca profunda.
- Minerales de oro y recursos raros profundos.
- Zonas luminosas y material volcánico.
- Bioma visual base: tierras baldías.

## Alcance actual
- Dos generadores deterministas de islas flotantes.
- Comando administrativo para crear los mundos.
- Sin criaturas ni entidades personalizadas en esta etapa.
- Sin depender de escaneos por tick.
- La lógica de generación se ejecuta al generar chunks.

## Componentes
- **plugin-paper/** — lógica autoritativa del servidor Paper 1.21.4.
- **mod-fabric/** — renderizado avanzado y sincronización del cliente Fabric 1.21.4.
- **resource-pack/** — texturas, modelos, sonidos y recursos visuales.
- **shared-data/** — identificadores y definiciones compartidas.
- **docs/** — arquitectura e instalación.

## Requisitos objetivo
- Minecraft: 1.21.4
- Servidor: Paper 1.21.4
- Cliente: Fabric 1.21.4
- Java: 21

## Compilar
La acción de GitHub compila el módulo Paper con Java 21 y publica el JAR como artefacto de Actions cuando se ejecuta correctamente.

## Crear los mundos
Con el plugin instalado y permisos de operador:
- `/aetheriumworld create celestial`
- `/aetheriumworld create draconic`

Los nombres internos serán `aetherium_celestial` y `aetherium_draconic`.

## Importante sobre los bloques
Esta primera iteración usa materiales vanilla como bloques portadores para probar la generación del terreno. Los identificadores, texturas y drops personalizados AETHERIUM todavía deben implementarse; no se deben confundir los materiales portadores con el sistema final de bloques personalizados.

Paper no registra IDs nativos personalizados de bloques o biomas. La implementación final será híbrida: servidor autoritativo, resource pack para texturas/modelos y mod Fabric para renderizado avanzado cuando sea necesario.
