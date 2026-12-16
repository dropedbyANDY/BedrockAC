# BedrockAC v1.2 - DADOBOX - Con GUI de Alertas

AntiCheat **solo Bedrock** para Paper 1.21.11. Java es ignorado.

## GUI - Menu de alertas

Comando: `/bedrockac alertas` (tambien `/bedrockac gui` o `/bedrockac menu`)
Permiso: `bedrockac.gui`

Menu principal **DADOBOX | Alertas** con secciones separadas:

- **Jugadores** - Todos los jugadores con alertas
- **KillAura** - CPS alto, giro brusco, multi-target
- **Reach** - Golpes desde mas de 4.5 bloques
- **Hitbox** - Pega sin mirar / hitbox expandida
- **WallHit / Pared** - Pega a traves de pared o telarana
- **Movimiento** - Fase, velocidad, atravesar pared
- **Todas las alertas** - Ultimas 45 alertas de cualquier tipo

Click en un jugador = ver su detalle con sus ultimas alertas, detalle y hace cuanto fue.
Todo 100% en espanol, custom DADOBOX, profesional.

El GUI es solo lectura: no toca la deteccion. Si el GUI fallara, el anticheat sigue funcionando igual.

## Que detecta

**Movimiento:** Fase, velocidad, retroceso fuerte configurable
**Combate:** Reach, KillAura, Hitbox, WallHit, regla de telarana (si estas adentro de 1, puedes pegar a traves de 1 mas)

## Comandos

- `/bedrockac reload` - recarga config
- `/bedrockac alertas` - abre el GUI
- `/bedrockac limpiar` - limpia alertas
