# AETHERIUM-WORLDS

**Versiones actuales:** Paper plugin `1.0.1` · Resource pack `0.6.1` · Cliente Fabric `AETHERIUM-VISUALS 0.19.0` · Minecraft Java 1.21.4 · Java 21.

Repositorio de mundos flotantes, minerales, herramientas, bloques decorativos y recursos visuales de AETHERIUM.

## Integración del ecosistema

- AETHERIUM-WORLDS funciona como plugin Paper y mantiene la autoridad del servidor.
- Declara AETHERIUM-CORE como dependencia opcional de carga; WORLDS sigue funcionando sin CORE.
- La API compartida de CORE todavía no se invoca desde WORLDS: la integración runtime queda pendiente de publicar y conectar el artefacto estable de Core API.
- El mod AETHERIUM-VISUALS 0.19.0 recibe los mensajes visuales del servidor.
- El comando del menú es `/aetheriummenu`. Se usa ese nombre para no colisionar con `/aetherium`, reservado por AETHERIUM-CORE.

## Mundos y minerales

- **Islas Celestiales:** Auralita y Nébularis.
- **Islas Dracónicas:** Vulkarita y Draconita.
- Las menas exigen un pico de netherite como mínimo. Sin Toque de Seda entregan material en bruto; horno y alto horno lo funden en lingotes.

## Herramientas AETHERIUM

20 herramientas: pico, hacha, pala, azada y espada para cada uno de los cuatro materiales.

| Familia | Especialidad |
|---|---|
| Auralita | Minería veloz: Eficiencia VII, Fortuna III en pico |
| Nébularis | Equilibrio y resistencia: Irrompibilidad VIII, Fortuna II en pico |
| Vulkarita | Combate ígneo: Filo VII–VIII y Aspecto ígneo II en armas |
| Draconita | Máximo poder: Eficiencia VIII, Irrompibilidad IX, Filo X en espada |

Fabricación: herramienta de netherite correspondiente + cuatro lingotes auténticos del material. Las recetas son shapeless y comprueban los datos internos del lingote.

Las herramientas usan ítems netherite como soporte técnico, con PDC, encantamientos y modelos/texturas personalizados.

## Bloques y objetos decorativos

### Islas Celestiales
- Ladrillos de Mármol Celestial.
- Pilar Rúnico Celestial.
- Pedestal de Jade Celestial.
- Farol de los Cielos.

### Islas Dracónicas
- Ladrillos de Basalto Dracónico.
- Losas de Obsidiana Dracónica.
- Pilar de Escamas Dracónicas.
- Brasero de Brasas Dracónicas.

Los ocho elementos reutilizan el registro de bloques AETHERIUM existente, se entregan mediante `/aetheriumblock give <id>`, se colocan como bloques y mantienen identidad persistente del plugin.

## Árboles propios de cada mundo

- **Árbol Nimbo — Islas Celestiales:** tronco de corteza pálida estriada y copa en capas con silueta de nube.
- **Árbol Brasaférrea — Islas Dracónicas:** tronco carbonizado con vetas incandescentes y follaje anguloso con puntas de brasa.

Cada especie tiene bloques independientes de tronco y hojas, modelos geométricos distintos y texturas propias.

## Lámparas dracónicas

- Farol del Dragón Ancestral.
- Antorcha Cabeza de Dragón.
- Lámpara Corazón Dracónico.

Se pueden colocar sobre el suelo o colgar desde la cara inferior de un bloque sólido; conservan el mismo objeto y cambian de modelo automáticamente. Las lámparas suspendidas tienen cadenas propias y colocan la luz auxiliar debajo del modelo.

## Viajes y spawns de mundos

Los mundos se cargan automáticamente desde sus carpetas guardadas. Solo se generan la primera vez que se accede a ellos; volver a entrar no regenera ni borra el terreno.

| Comando | Función |
|---|---|
| `/aw celestial` | Viajar al lobby Celestial |
| `/aw draconic` | Viajar al lobby Dracónico |
| `/aw tp celestial` | Teletransportarse al Celestial |
| `/aw tp draconic` | Teletransportarse al Dracónico |
| `/aw setspawn` | Fijar el lobby del mundo en el que estás |
| `/aw setspawn celestial` | Fijar el lobby Celestial |
| `/aw setspawn draconic` | Fijar el lobby Dracónico |
| `/aetheriumworld create celestial` | Cargar o crear el Celestial (administradores) |
| `/aetheriumworld create draconic` | Cargar o crear el Dracónico (administradores) |
| `/aw help` | Ver ayuda |
| `/aetheriummenu` | Abrir el menú del cliente AETHERIUM-VISUALS |

El permiso `aetherium.worlds.teleport` está habilitado por defecto para jugadores. La creación y configuración de lobbies requiere `aetherium.worlds.admin` (OP por defecto).

## Sincronización visual Paper + Fabric

El plugin Paper registra el canal `aetherium:world_theme` y envía un byte al cliente al entrar, cambiar de mundo o reaparecer:

- `0`: mundo normal; efectos AETHERIUM desactivados.
- `1`: `aetherium_celestial`; activa el tinte arcoíris del agua y partículas ambientales celestiales.
- `2`: `aetherium_draconic`; activa el tinte de brasas de la lava y partículas de ceniza dracónica.

El mod cliente AETHERIUM-VISUALS 0.19.0 recibe ese mensaje y limita cada efecto a su mundo correspondiente. Las teclas `V` y `B` permiten desactivar o reactivar manualmente cada efecto.

## Instalación

- Servidor: `AETHERIUM-WORLDS-1.0.1.jar` en `plugins/` de Paper 1.21.4.
- Cliente: `aetherium-visuals-0.19.0.jar` en `mods/` de Fabric 1.21.4, junto con Fabric API 0.119.2+1.21.4.
- Recursos: instalar el resource pack AETHERIUM-WORLDS 0.6.1.

## Compilación y validación

- Paper: workflow **Build AETHERIUM-WORLDS**, Java 21.
- Resource pack: workflow **Build AETHERIUM resource pack**.
- La compilación CI no sustituye una prueba en un servidor y cliente Minecraft reales.

## Limitación técnica

Paper no registra IDs nativos personalizados de bloques o biomas. Los bloques usan Note Block como portador y los ítems usan materiales vanilla con PDC y CustomModelData. Los modelos requieren el resource pack. Los efectos de agua y lava se representan en el cliente Fabric; la generación y las mecánicas siguen bajo autoridad del servidor Paper.
