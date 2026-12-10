## 1.0.2 — PrimeAPI integration

- Added optional PrimeAPI NavigationService provider registration.
- Exposed homes and warps through the shared PRIME navigation contract.
- Enforced NAVI permissions and destination safety for API-triggered operations.
- Kept PrimeAPI optional; standalone operation remains supported.

# Changelog

## Branding update — PRIME Navigation (NAVI)

- Full product name: **PRIME Navigation**.
- Short name: **NAVI**.
- Preserved `P-NAVIGATION` as the technical plugin/repository identifier.
- Added `/navi` and `/navigation` aliases while keeping `/pnav` and `/p-navigation` compatibility.
- Updated the in-game prefix and product documentation to use NAVI.

## [1.0.2] — Warps and PNAV identity

### Added
- Added public server warps with `/setwarp`, `/warp`, `/warps`, and `/delwarp`.
- Added collision-safe aliases `/psetwarp`, `/pwarp`, `/pwarps`, and `/pdelwarp` for servers where another plugin already owns common warp command labels.
- Added persistent global warp storage in `plugins/P-NAVIGATION/warps.yml`.
- Added safe-destination validation before warp teleportation.
- Added warp permissions and tab completion.
- Added `/pnav` help/version command and the short product name **NAVI**.

### Improved
- Updated in-game prefix and documentation to use PNAV as the short brand while preserving P-NAVIGATION as the plugin identity.

### Compatibility
- Java 21, Paper API 1.20.6 baseline.
- Standalone operation; PrimeX, PrimeMenu, and PrimeAPI are not required.

## [1.0.1] — Homes module

### Added
- Added persistent personal homes with `/sethome`, `/home`, `/delhome`, and `/homes`.
- Added configurable per-player home limit and bypass permission.
- Added destination safety checks before teleportation.
- Added permissions and tab completion for home names.

### Compatibility
- Java 21, Paper API 1.20.6 baseline.
- Standalone operation; PrimeX and PrimeAPI are not required.
