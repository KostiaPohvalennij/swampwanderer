# Workspace Rules — `swampwanderer`

Ці базові правила діють для кореня проєкту `swampwanderer`. Спеціалізовані правила для Epic Fight та GeckoLib/Blockbench завантажуються автоматично через `.agents/rules/*.md` за glob-шаблонами.

## Основні інваріанти
- **Стек:** Minecraft `1.21.1`, NeoForge `21.1.268+`, Java 21.
- **Збірка та деплой:** Будь-яку збірку, пакування, верифікацію або деплой виконуй лише через скіл `build-and-deploy` (`.agents/skills/build-and-deploy/SKILL.md`). Не використовуй застарілі шляхи зі `scratch/`.
- **Shell (Windows PowerShell 5.1):** Розділяй команди через `;`, не використовуй `&&` або `||`.
