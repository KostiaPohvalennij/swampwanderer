# Workspace Rules — `swampwanderer`

Ці базові правила діють для кореня `C:\Users\Max\Documents\MineCraft\swampwanderer`. Спеціалізовані правила для Epic Fight та GeckoLib/Blockbench завантажуються автоматично через `.agents/rules/*.md` за glob-шаблонами.

## Основні інваріанти
- **Стек:** Minecraft `1.21.1`, NeoForge `21.1.268+`, Java 21.
- **Збірка:** Завжди компілюй через `python scripts/build_all.py` (або `scripts/build_refactor.py` → `scripts/package_refactor.py` → `scripts/verify_128_jar.py`) із прапорцем `-proc:none`. Не використовуй застарілі шляхи зі `scratch/`.
- **Деплой:** Після змін коду або асетів синхронізуй JAR у PrismLauncher (`vst_modpack (3)`), локальні копії (`vst`, `vst (2)`) та `vst_modpack (3).zip` через `scripts/package_refactor.py`.
- **Shell (Windows PowerShell 5.1):** Розділяй команди через `;`, не використовуй `&&` або `||`.
- **Оптимізація контексту:** Рекомендується тримати глобальні наукові плагіни (`chemistry`, `genomics`, `science-overview`, `scientific-literature`, `structural-biology`) вимкненими в `/plugin`, щоб не витрачати 20k-токенний бюджет кастомізацій.
