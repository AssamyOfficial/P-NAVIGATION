# P-NAVIGATION Architecture

## Product responsibility

P-NAVIGATION is the authoritative owner of navigation and teleportation behavior. It must remain fully usable without PrimeMenu or PrimeAPI.

Planned feature areas:
- Homes: set, list, teleport to, and delete personal homes.
- Warps: create, list, teleport to, and delete server warps.
- Player teleport requests: request, accept, deny, and timeout handling.
- Spawn: configurable server spawn and safe return.
- Back: return to a valid previous location after supported teleports/deaths.
- Random teleport: configurable world/border/range and safe-location search.
- Permissions, per-player limits, cooldowns, warmups, bypasses, and destination restrictions.

## Ownership boundaries

- This plugin validates and executes every navigation action.
- PrimeMenu may present buttons and collect player intent, but must never implement teleportation itself.
- PrimeMenu communicates through a documented optional PrimeAPI navigation contract when one is available.
- If PrimeMenu or PrimeAPI is absent, commands and P-NAVIGATION's own interfaces continue to work.
- Third-party integrations must be optional and isolated behind adapters.

## Safety and reliability

- Validate world availability, destination safety, player state, permissions, cooldowns, and configured restrictions before teleporting.
- Never trust a GUI action as authorization; validate every request again in P-NAVIGATION.
- Cancel pending requests and tasks when players disconnect or the plugin disables.
- Persist player/server data safely and handle corrupt or outdated data with actionable diagnostics.
- Do not claim Folia support until all scheduling and world/player access are region-safe and tested on Folia.

## Development sequence

1. Establish lifecycle, configuration, logging, CI, and docs.
2. Define a small stable navigation service contract in PrimeAPI before GUI integration.
3. Implement and test the core command/service layer.
4. Add persistent homes/warps and request workflows.
5. Add spawn/back/RTP and safety restrictions.
6. Integrate PrimeMenu as an optional presentation layer.
