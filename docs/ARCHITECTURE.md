# PNAV (P-NAVIGATION) Architecture

## Product responsibility

PNAV is the short product name for P-NAVIGATION, the standalone specialist navigation plugin for the PRIME ecosystem. It must remain fully usable without PrimeX, PrimeMenu, or PrimeAPI.

It implements the same public navigation specification as the built-in navigation module in PrimeX. The two implementations must provide equivalent behavior and compatible data semantics.

## Provider selection and PrimeX coexistence

- PNAV is the preferred active navigation provider when it is installed and successfully initialized.
- PrimeX contains its own complete navigation implementation and acts as the fallback provider when PNAV is absent.
- When both plugins are installed, only one provider may execute navigation operations or own the active navigation state. PrimeX must delegate to PNAV rather than run a competing implementation.
- Commands exposed by either plugin must route to the active provider. Duplicate command labels must not result in different data stores or different behavior.
- Provider registration must be removed on disable. If the active provider disappears, a remaining provider may take over only after it has safely initialized and loaded compatible data.

PNAV does not depend on PrimeX and must not disable its standalone functionality merely because PrimeX is absent.

## Feature areas and parity

**Implemented in 1.0.1:** personal homes — set, list, teleport to, and delete. Home data is stored by player UUID, with configurable limits and destination safety checks.

**Implemented in 1.0.2:** public server warps — create/update, list, teleport to, and delete. Warps are stored globally in `warps.yml`; teleport destinations are validated before use.

Both implementations must reach feature parity for the remaining features:
- Player teleport requests: request, accept, deny, and timeout handling.
- Spawn: configurable server spawn and safe return.
- Back: return to a valid previous location after supported teleports/deaths.
- Random teleport: configurable world/border/range and safe-location search.
- Permissions, per-player limits, cooldowns, warmups, bypasses, and destination restrictions.
- Persistent storage, migration/versioning, and recovery from invalid data.

## Ownership boundaries

- The active navigation provider validates and executes every navigation action.
- PrimeMenu may present buttons and collect player intent, but must never implement teleportation itself.
- PrimeMenu communicates through the optional PrimeAPI navigation contract when available.
- If PrimeMenu or PrimeAPI is absent, PNAV commands and standalone interfaces continue to work.
- Third-party integrations must be optional and isolated behind adapters.

## Safety and reliability

- Validate world availability, destination safety, player state, permissions, cooldowns, and configured restrictions before teleporting.
- Never trust a GUI action as authorization; validate every request again in the active provider.
- Cancel pending requests and tasks when players disconnect or the plugin disables.
- Persist player/server data safely and handle corrupt or outdated data with actionable diagnostics.
- Do not claim Folia support until all scheduling and world/player access are region-safe and tested on Folia.

## Development sequence

1. Establish lifecycle, configuration, logging, CI, and docs.
2. Agree on the shared navigation specification and stable PrimeAPI service contract.
3. Implement the standalone provider, command routing, persistent homes, and public warps.
4. Implement the remaining navigation features with parity against PrimeX.
5. Integrate PrimeMenu as an optional presentation layer.
6. Test both plugin load orders, provider handover, duplicate command labels, data compatibility, permissions, and missing optional dependencies.
