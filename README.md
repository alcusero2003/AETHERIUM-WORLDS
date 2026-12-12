# AETHERIUM-WORLDS

**Versiones actuales:** Paper plugin `1.0.1` · Resource pack `0.6.0` · Cliente Fabric `AETHERIUM-VISUALS 0.6.1` · Minecraft Java 1.21.4

Repositorio de mundos flotantes, bloques, minerales, herramientas, decoraciones y recursos visuales de AETHERIUM.

## Menú de AETHERIUM
- `/aetherium` envía la señal al mod Fabric AETHERIUM-VISUALS para abrir el menú de cliente.
- El comando verifica que el cliente haya registrado el canal compatible antes de enviar el mensaje.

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

## Bloques y objetos decorativos de los dos mundos
### Islas Celestiales
- Ladrillos de Mármol Celestial: mampostería clara para templos y caminos.
- Pilar Rúnico Celestial: columna ornamental con fuste y capiteles.
- Pedestal de Jade Celestial: soporte para reliquias y decoración.
- Farol de los Cielos: farol arquitectónico de tonos azulados y luz dorada.

### Islas Dracónicas
- Ladrillos de Basalto Dracónico: mampostería volcánica oscura.
- Losas de Obsidiana Dracónica: pavimento oscuro con vetas rojizas.
- Pilar de Escamas Dracónicas: columna con remates inspirados en escamas.
- Brasero de Brasas Dracónicas: objeto ornamental con forma de brasero.

Los ocho elementos reutilizan el registro de bloques AETHERIUM existente: no crean mundos ni entidades adicionales. Se entregan mediante `/aetheriumblock give <id>`, se colocan como bloques y mantienen identidad persistente del plugin.

## Árboles propios de cada mundo
### Árbol Nimbo — Islas Celestiales
- Tronco con corteza pálida estriada, ramificación horizontal y nudos.
- Hojas de copa en capas, con silueta de nube y destellos de floración.

### Árbol Brasaférrea — Islas Dracónicas
- Tronco retorcido y carbonizado, con vetas de savia incandescente.
- Hojas angulosas y espinosas con puntas de brasa.

Cada especie tiene bloques independientes de tronco y hojas, modelos geométricos distintos y texturas propias; no son recolores de una misma pieza. Se pueden combinar manualmente para construir árboles personalizados.

## Lámparas dracónicas
- Farol del Dragón Ancestral: farol enjaulado con núcleo luminoso.
- Antorcha Cabeza de Dragón: cabeza mural con cuernos y ojos.
- Lámpara Corazón Dracónico: núcleo con silueta de corazón.
- Las tres lámparas se pueden colocar sobre el suelo o colgar desde la cara inferior de un bloque sólido; conservan el mismo objeto y cambian de modelo automáticamente.
- Las lámparas suspendidas tienen cadenas propias y colocan la luz auxiliar debajo del modelo.

## Viajes y spawns de mundos
Los mundos se cargan automáticamente desde sus carpetas guardadas. Solo se generan la primera vez que se accede a ellos; volver a entrar no regenera ni borra el terreno.

| Comando | Función |
|---|---|
| `/aw celestial` | Viajar al lobby Celestial |
| `/aw draconic` | Viajar al lobby Dracónico |
| `/aw tp celestial` | Teletransportarse al Celestial |
| `/aw tp draconic` | Teletransportarse al Dracónico |
| `/aw setspawn` | Fijar el lobby del mundo en el que estás |
| `/aw setspawn celestial` | Fijar el lobby Celestial (debes estar allí) |
| `/aw setspawn draconic` | Fijar el lobby Dracónico (debes estar allí) |
| `/aetheriumworld create celestial` | Cargar o crear el Celestial (administradores) |
| `/aetheriumworld create draconic` | Cargar o crear el Dracónico (administradores) |
| `/aw help` | Ver ayuda |

### Cómo establecer los lobbies
1. Entra al mundo correspondiente con `/aw celestial` o `/aw draconic`.
2. Construye el lobby y colócate exactamente donde quieres que aparezcan los jugadores, mirando hacia la dirección deseada.
3. Ejecuta `/aw setspawn` (o indica el mundo después del comando).
4. El punto queda guardado en `plugins/AETHERIUM-WORLDS/config.yml`, incluyendo posición y orientación.

Desde entonces, los comandos de viaje llevan directamente al lobby guardado. Además, si un jugador entra por primera vez a uno de esos mundos mediante otro portal o teletransporte, el plugin lo envía a su lobby y registra esa primera visita en los datos persistentes del jugador. Esa primera visita se registra por mundo y no se repite al volver a entrar.

El alias corto `/aw` equivale a `/aetheriumworld`. El permiso `aetherium.worlds.teleport` está habilitado por defecto para jugadores. La creación y configuración de lobbies requiere `aetherium.worlds.admin` (OP por defecto).

Otros comandos administrativos:
- `/aetheriumtool give draconita espada`
- `/aetheriumtool give auralita pico`
- `/aetheriumblock giveitem draconita ingot`

Materiales: `auralita`, `nebularis`, `vulkarita`, `draconita`.
Categorías: `pico`, `hacha`, `pala`, `azada`, `espada`.

## Sincronización visual Paper + Fabric
El plugin Paper registra el canal `aetherium:world_theme` y envía un byte al cliente al entrar, cambiar de mundo o reaparecer:
- `0`: mundo normal; efectos AETHERIUM desactivados.
- `1`: `aetherium_celestial`; activa el tinte arcoíris del agua y partículas ambientales celestiales.
- `2`: `aetherium_draconic`; activa el tinte de brasas de la lava y partículas de ceniza dracónica.

El mod cliente `AETHERIUM-VISUALS 0.4.0` recibe ese mensaje y limita cada efecto a su mundo correspondiente. Las teclas `V` y `B` permiten desactivar o reactivar manualmente cada efecto. El mod reutiliza las texturas vanilla y no requiere shaders ni GeckoLib.

**Instalación:** colocar `plugin-paper-0.8.1.jar` en `plugins/` del servidor Paper 1.21.4 y `aetherium-visuals-0.4.0.jar` en `mods/` del cliente Fabric 1.21.4, junto con Fabric API 0.119.2+1.21.4. Instalar también el resource pack `0.4.2` para los modelos y texturas personalizados.

## Compilación
- Paper: workflow **Build AETHERIUM-WORLDS** con Java 21.
- Resource pack: workflow **Build AETHERIUM resource pack**.
- Cliente: repositorio **AETHERIUM-VISUALS**, workflow **Build AETHERIUM VISUALS**.

## Limitación técnica
Paper no registra IDs nativos personalizados de bloques o biomas. Los bloques usan Note Block como portador y los ítems usan materiales vanilla con PDC y CustomModelData. Los modelos requieren el resource pack. Los efectos de agua y lava se representan en el cliente Fabric; la generación y las mecánicas siguen bajo autoridad del servidor Paper.
