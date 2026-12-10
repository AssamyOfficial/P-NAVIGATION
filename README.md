# PRIME Navigation (NAVI) 1.0.2

**PRIME Navigation** is the full product name of the standalone navigation plugin for the PRIME ecosystem, developed by PrimeDev. **NAVI** is its short name used in-game and in messages. `P-NAVIGATION` remains the technical plugin/repository identifier for compatibility.

## Current features

### Homes
- `/sethome [name]` — save your current location (default name: `home`).
- `/home [name]` — teleport to a saved home; with no argument, teleports if you have one home or lists choices.
- `/homes` — list saved homes.
- `/delhome <name>` — delete a saved home.
- Persistent UUID-based storage in `plugins/P-NAVIGATION/homes.yml`.
- Configurable home limit and safe-destination checks.

### Warps
- `/setwarp <name>` (alias `/psetwarp`) — create or update a public server warp at your current location.
- `/warp <name>` (alias `/pwarp`) — teleport to a server warp; with no argument, show the warp list.
- `/warps` (alias `/pwarps`) — list all public server warps.
- `/delwarp <name>` (alias `/pdelwarp`) — delete a server warp.
- Persistent global storage in `plugins/P-NAVIGATION/warps.yml`.
- Safe-destination checks are applied before teleportation. The `p` aliases are available as collision-safe alternatives when another plugin already owns a common command label.

### Plugin information
- `/navi`, `/navigation`, `/pnav`, or `/p-navigation` — show PRIME Navigation commands.
- `/pnav version` — show the installed version.

## Permissions

| Permission | Default | Purpose |
|---|---|---|
| `prime.navigation.home.set` | Everyone | Save a home |
| `prime.navigation.home.teleport` | Everyone | Teleport home |
| `prime.navigation.home.delete` | Everyone | Delete own home |
| `prime.navigation.home.list` | Everyone | List own homes |
| `prime.navigation.home.bypass.limit` | OP | Bypass home limit |
| `prime.navigation.warp.set` | OP | Create/update warps |
| `prime.navigation.warp.teleport` | Everyone | Use warps |
| `prime.navigation.warp.delete` | OP | Delete warps |
| `prime.navigation.warp.list` | Everyone | List warps |

## Requirements

- Java 21
- Paper 1.20.6 baseline
- Maven

## Build

```bash
mvn -B -ntp clean verify
```

JAR: `target/p-navigation-1.0.2.jar`

PRIME Navigation works without PrimeX, PrimeMenu, or PrimeAPI. When PrimeX is installed alongside PNAV, PrimeX routes navigation commands to this specialist provider to avoid a second navigation store.

## PrimeDev

- VK: https://vk.ru/pro100_3abei
- Telegram: https://t.me/pro100_3abei
- Discord: https://discord.gg/hy5MCU4pa
- Discord username: `assamy_`


## PrimeAPI integration

When PrimeAPI is installed, NAVI registers itself as the `NavigationService` provider with provider ID `P-NAVIGATION`. The integration exposes homes and warps to compatible PRIME plugins and routes supported operations through NAVI's existing managers, preserving its permission checks and destination-safety validation.

PrimeAPI remains optional: without it, NAVI starts normally and all native commands continue to work. The API is resolved at runtime through the PrimeAPI plugin class loader. NAVI has no compile-time PrimeAPI dependency and does not bundle API classes.

Supported service actions: set, teleport and delete homes; set, teleport and delete warps. Spawn, back, random teleport and player-request actions are not implemented by NAVI yet.
