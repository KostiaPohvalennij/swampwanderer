---
name: build-and-deploy
description: Compiles Swamp Wanderer Java sources, optionally regenerates 128x128 textures or Epic Fight animations, packages the NeoForge 1.21.1 JAR, deploys to PrismLauncher and vst_modpack (3).zip, and verifies the archive. Do NOT use for general Minecraft gameplay questions or editing external mods like Weapons of Miracles.
---

# Build & Deploy Workflow (`swampwanderer`)

Use this skill when modifying `src/main/java/`, `src/main/resources/`, or `scripts/` inside `swampwanderer`.

## Quick Runbook
1. **Standard full build, deploy, and verification:**
   ```powershell
   python scripts/build_all.py
   ```
   Optional flags:
   - `--regen-anims` — regenerate Epic Fight dual-blade animations via [generate_twin_fangs_anims.py](./../../../scripts/generate_twin_fangs_anims.py)
   - `--regen-textures` — regenerate `128×128` textures via [upgrade_textures_128.py](./../../../scripts/upgrade_textures_128.py)
   - `--skip-zip` — skip rewriting `vst_modpack (3).zip` during rapid local testing in PrismLauncher
2. **Verify `JAVAC_EXIT: 0`**, identical SHA-256 across all deployment targets, and `verify_128_jar.py` passing all 128×128 UV/PNG assertions.

## Reference
- Deployment paths, modpack targets, and asset layout: [deploy-targets.md](./references/deploy-targets.md)
