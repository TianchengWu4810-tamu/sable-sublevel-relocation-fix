# Release verification: 0.1.0-beta.3

- Base: archived public 0.1.0-beta.1 JAR, whose 13 class files match the supplied 0.1.0 test1 JAR byte-for-byte.
- Only META-INF/neoforge.mods.toml differs from the public beta.1 JAR: version and Sable dependency range. ZIP integrity and TOML parsing passed.
- Compared supplied Sable 2.0.6 against archived 2.0.5 phase1-skyphysics1: both contain 826 top-level Java classes, 825 identical, one changed (TheFasterEntityCollisionContext). All eight inspected relocation-related classes and the nested Sable Companion JAR are byte-identical. Nested Rapier JAR version differs.
- Mixin config and blueprint markers unchanged. The startup message retains the historical test1 version string.
- No NeoForge runtime or in-game test performed for 2.0.6. Static equality does not certify behavioral compatibility with other mods or native physics changes.

Original bounded beta.2 SHA-256: `d3a7a816785119bdd10f61e4fcb04eab824ccd5a80f8d8e4008b7fe87d251aa2`

- Offline JDK 21 rebuild reproduced all 13 class files byte-for-byte. Existing RelocationCoreTest suite executed against the candidate JAR with signature stubs: 20 checks passed. This is a simulated regression test, not a real Minecraft runtime test.

## Open-ended dependency revision (beta.3)

- Sable version range changed from `[2.0.5,2.0.6]` to `[2.0.5,)` in the JAR and source metadata. Only the mod version and Sable dependency range differ from the bounded beta.2; all other JAR entries are byte-identical. ZIP integrity and TOML parsing checked again.
- Previous build and simulation results refer to the unchanged core code of the bounded beta.2; no new runtime or simulated tests performed for this metadata-only revision. Future versions are permitted, not individually certified.
- Beta.3 JAR SHA-256: `eb82dbaa38f1a4f7ad12e6bd8e6984a24d2455a349d62d0cb43e0b829174d372`.
