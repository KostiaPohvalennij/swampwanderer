---
trigger: glob
description: Enforces optional Epic Fight 21.17.3.1 compatibility and non-interference with third-party weapon animations.
globs: "**/*Compat*.java, **/*CurioRenderer*.java, **/SwampWandererMod.java, **/capabilities/**/*.json, **/animmodels/**/*.json, **/item_skins/**/*.json"
---

# Epic Fight & Weapons of Miracles Compatibility

1. **Опціональна залежність:** `epicfight` має залишатись необов'язковим у `META-INF/neoforge.mods.toml`. Усі звернення до класів Epic Fight тримай виключно в `com.swampwanderer.compat.EpicFightCompat` та `EpicFightClientCompat`, і викликай їх лише під `ModList.get().isLoaded("epicfight")`.
2. **Недоторканність чужих анімацій:** Ніколи не змінюй і не перевизначай вбудовані файли `epicfight:*` або `wom:*`. Усі кастомні анімації, шари (`data/`), `item_skins` та пресет `swampwanderer:twin_fangs` мають жити лише під `swampwanderer`.
3. **Швидкість і шарування:** `BASIS_ATTACK_SPEED` виступає дільником швидкості атаки гравця (~2.35f), а living-анімації вимагають відповідних `data/*.json` масок.
