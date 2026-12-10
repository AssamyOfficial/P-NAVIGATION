# P-NAVIGATION 1.0.1

**P-NAVIGATION** is the standalone navigation plugin for the PRIME ecosystem, developed by PrimeDev.

## Current features

- `/sethome [name]` — save your current location (default name: `home`).
- `/home [name]` — teleport to a saved home; with no argument, teleports if you have one home or lists choices.
- `/homes` — list saved homes.
- `/delhome <name>` — delete a saved home.
- Persistent UUID-based storage in `plugins/P-NAVIGATION/homes.yml`.
- Configurable home limit and safe-destination checks.

## Requirements

- Java 21
- Paper 1.20.6 baseline
- Maven

## Build

```bash
mvn -B -ntp clean verify
```

JAR: `target/p-navigation-1.0.1.jar`

P-NAVIGATION works without PrimeX, PrimeMenu, or PrimeAPI. When PrimeX is installed alongside P-NAVIGATION, PrimeX routes its home commands to this specialist provider to avoid a second home store.

## PrimeDev

- VK: https://vk.ru/pro100_3abei
- Telegram: https://t.me/pro100_3abei
- Discord: https://discord.gg/hy5MCU4pa
- Discord username: `assamy_`
