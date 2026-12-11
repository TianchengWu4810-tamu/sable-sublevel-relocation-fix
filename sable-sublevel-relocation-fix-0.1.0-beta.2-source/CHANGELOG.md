# Changelog

## 0.1.0-beta.2

- Allow Sable 2.0.5 through 2.0.6 (inclusive).
- Compared 2.0.5 phase1-skyphysics1 and 2.0.6: all relocation hook/API classes are byte-identical.
- No Java bytecode, mixin, or blueprint marker changes.
- Sable 2.0.6 in-game verification pending.

## 0.1.0-beta.1

- Initial public beta based on the in-game-tested 0.1.0-test1 binary.
- Repairs supported Create Display Link references through Sable serialization and placement hooks.
- Includes optional Photomancy mapper compatibility.
- Release metadata and documentation updated; Java bytecode and mixin configuration unchanged.
- Existing broken blueprints without relocation markers are not automatically repaired.
