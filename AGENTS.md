# Workspace Rules — `swampwanderer`

Ці базові правила діють для кореня проєкту `swampwanderer`. Спеціалізовані правила для Epic Fight та GeckoLib/Blockbench завантажуються автоматично через `.agents/rules/*.md` за glob-шаблонами.

## Основні інваріанти
- **Стек:** Minecraft `1.21.1`, NeoForge `21.1.268+`, Java 21.
- **Збірка та деплой:** Будь-яку збірку, пакування, верифікацію або деплой виконуй лише через скіл `build-and-deploy` (`.agents/skills/build-and-deploy/SKILL.md`). Не використовуй застарілі шляхи зі `scratch/`.
- **Shell (Windows PowerShell 5.1):** Розділяй команди через `;`, не використовуй `&&` або `||`. Ніколи не записуй `.json`, `.toml`, `.md` чи конфіги через `Set-Content -Encoding UTF8` або `Out-File -Encoding UTF8` — у PowerShell 5.1 це додає UTF-8 BOM (`EF BB BF`), який ламає RFC 8259 парсери (зокрема `.agents/hooks.json`). Використовуй `write_file`/`edit_file` або Python з `encoding="utf-8"`.
