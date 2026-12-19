# Integración con AETHERIUM-PORTALES-DEL-MUNDO

## Responsabilidad
AETHERIUM-WORLDS conserva la propiedad de los mundos Celestial y Dracónico, sus generadores, bloques, lobbies y reglas ambientales. El módulo de portales es propietario del registro de conexiones, permisos de tránsito y ciclo de vida de portales/Grietas.

## Contrato de llegada
- Los mundos deben exponerse mediante IDs estables, no por nombres visibles traducidos.
- El destino se resuelve con el punto de llegada configurado para el mundo o civilización.
- Si el mundo no está cargado, se solicita su carga antes del teletransporte.
- Si no existe un punto de llegada válido, el tránsito se cancela de forma segura y se registra el motivo.
- Los portales intermundos principales son permanentes/fijos.
- Las Grietas son conexiones temporales y su expiración es responsabilidad de AETHERIUM-PORTALES-DEL-MUNDO/AETHERIUM-GRIETAS.

## Campo dimensional y presentación
El servidor decide si el portal está activo, quién puede usarlo y cuál es su destino. AETHERIUM-VISUALS dibuja el campo dimensional y los efectos de tránsito a partir de snapshots validados; Aetherium-3D puede aportar anillos, partículas y animaciones.

## Seguridad
El cliente no puede enviar coordenadas de destino ni declarar que un portal fue atravesado. El servidor valida mundo de origen, portal, destino, permisos, estado y cooldown antes de completar el viaje.
