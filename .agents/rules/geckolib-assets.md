---
trigger: glob
description: Protects 128x128 GeckoLib textures, UV bounds, and animation bone/cube integrity during model or asset edits.
globs: "**/*.geo.json, **/*.animation.json, **/*.png, **/upgrade_textures_128.py"
---

# GeckoLib & Blockbench Asset Invariants

1. **Роздільність 128×128:** `forgotten_swamp_wanderer.png`, `forgotten_crown_mask.png` і `twin_bog_iron_fangs.png` використовують формат `128×128` з `texture_width: 128` та `texture_height: 128` у відповідних `.geo.json`.
2. **Збереження кісток і форм:** Редагуючи UV або текстури, не змінюй імена кісток, `pivot`, `origin`, `size` чи `rotation` кубів, щоб зберегти повну сумісність із `forgotten_swamp_wanderer.animation.json`.
3. **Математична перевірка:** Після будь-якої зміни `.geo.json` або текстур запускай `python scripts/build_all.py --skip-zip`, щоб зібрати JAR і пройти перевірку меж UV `[0, 128]` та цілісності анімацій у `scripts/verify_128_jar.py`.
