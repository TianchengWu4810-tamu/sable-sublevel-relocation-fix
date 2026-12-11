# Sable SubLevel Relocation Fix

![Project icon](src/main/resources/icon.png)

Maintainer: 名字代替谢指教

**Sable 子结构重定位修复** | 0.1.0-beta.3 | Minecraft 1.21.1 · NeoForge

An unofficial compatibility patch that repairs Create Display Link references when Sable sublevels are copied, stored or reconstructed. It uses shared Sable serialization hooks instead of depending on individual copying tools. An optional Photomancy mapper is included.

## Installation

Back up your world. Install the JAR on the server and all clients. Remove the old `photomancy-displaylinkfix-1.0.1-test1.jar` if present. No original mod JARs need to be modified.

| Dependency | Version / status |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.228+ |
| Sable | 2.0.5 or later (2.0.5 development baseline: phase1-skyphysics1; 2.0.6 statically checked; later versions allowed but not individually verified) |
| Create | 6.0.10 |
| Sable Photomancy | 1.0.1, optional |

Toolgun 0.3.5 is an analyzed integration, not a required dependency. Other tools using the same serialization paths may benefit; compatibility with every tool and version is not guaranteed.

## Usage and limits

Export or capture a structure whose links already work while this patch is installed, then place it again. Old broken blueprints without the reference markers are not automatically repaired. Only Create Display Links targeting supported block entities are in scope. Unmapped or invalid references are skipped. The patch does not continuously scan ships or run a tick-based repair loop.

The test1 binary received successful in-game feedback from the project tester. Individual tool, rotation, restart and unloaded-structure test outcomes were not supplied; do not interpret this as a comprehensive compatibility certification. This beta preserves the tested Java class files and mixin configuration byte for byte. The startup message still says `0.1.0-test1` intentionally; NeoForge metadata identifies the beta.

## Development

The source is under `src/main/java`. `build_offline.py` requires Python 3 and JDK 21 and generates narrow API signature stubs for offline compilation. It is not a full NeoForge ModDevGradle project. The stubs are not distributed in the mod JAR. Use real dependency artifacts for future production development. Historical simulation results and injection signatures are included in `test-results.txt` and `injection-signatures.txt`.

## Reporting issues

Use the repository Issues tab. Include Minecraft, NeoForge, Sable, Create and copying-tool versions, the operation that failed, a minimal reproduction, and relevant `[SableRelocationFix]` logs. Remove personal information from logs and do not upload private world saves without checking them.

## License and development disclosure

MIT (see LICENSE; copyright notice: 名字代替谢指教). The project is independent of Sable, Create, Photomancy and Toolgun and does not bundle their JARs. The optional mapper preserves the earlier MIT-marked patch protocol. Third-party dependency licenses remain separate. Implementation and documentation were developed with substantial AI assistance; requirements and in-game testing were provided by the project owner. No affiliation or endorsement is implied.

The icon is AI-generated conceptual artwork, not an in-game screenshot. See [THIRD_PARTY.md](THIRD_PARTY.md) for dependency notices.
