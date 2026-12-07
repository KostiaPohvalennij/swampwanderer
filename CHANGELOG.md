# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [1.0.0] - 2026-12-07

### Added
- **Forgotten Swamp Wanderer** boss entity with two phases, threat-weighted skill scheduling, custom GeckoLib `128×128` model/animations, and `/bossarena` command.
- **Twin Bog-Iron Fangs** dual-wielded weapon with 5-stack combo scaling, armor shred, and optional **Epic Fight 21.17.3.1** preset (`swampwanderer:twin_fangs`).
- **Forgotten Crown Mask** Curios head item with `EpicFightClientCompat` animated `Head` joint alignment.
- Architecture documentation (`docs/ARCHITECTURE.md`), MIT `LICENSE`, and `.gitattributes`.
- Pre-deployment JAR verification gate (`verify_128_jar.py --jar-only`), `.bak` backup before modpack ZIP updates, and `PreToolUse` JSON syntax gate (`validate_json_hook.py`).

### Fixed
- Prevented unintended boss despawning (`removeWhenFarAway = false`, `requiresCustomPersistence = true`, and `setPersistenceRequired()` in `/bossarena spawn`).
- Restricted Twin Bog-Iron Fangs combo scaling in `WeaponEvents` to direct melee hits (`source.isDirect() && source.getDirectEntity() == player`).
- Closed offhand duplication vector across `containerMenu.getCarried()` and external container slots.
- Tightened dependency version bounds in `neoforge.mods.toml` (`neoforge >= 21.1.268`, `geckolib [4.9,5)`, `epicfight [21.17,22)`).
- Localized weapon tooltips, combo/warning messages, `/bossarena` command responses, `root_stun` effect, and projectile/bud entity names (`en_us`, `uk_ua`).
- Deduplicated `scripts/javac_classpath.txt` (removed stale Forge 1.20.1 / installer JARs and older duplicate artifacts).
