# Forgotten Swamp Wanderer (`swampwanderer`)

Мод для **Minecraft 1.21.1 (NeoForge 21.1.268+)** з босом **Forgotten Swamp Wanderer**, парними клинками **Twin Bog-Iron Fangs**, маскою **Forgotten Crown Mask** (Curios) та опціональною інтеграцією з **Epic Fight 21.17.3.1** (повністю сумісною з **Weapons of Miracles 2.0.178**).

---

## Архітектура проєкту

```text
C:\Users\Max\Documents\MineCraft\swampwanderer\
├── AGENTS.md                         # Базові правила робочого простору Antigravity
├── README.md                         # Документація проєкту
├── swampwanderer-neoforge-1.21.1-1.0.0.jar
├── .agents/
│   ├── hooks.json                    # PostToolUse-валідація синтаксису JSON
│   ├── rules/
│   │   ├── epicfight-compat.md       # Glob-правило для сумісності з Epic Fight
│   │   └── geckolib-assets.md        # Glob-правило для 128×128 моделей та UV
│   └── skills/
│       └── build-and-deploy/
│           ├── SKILL.md              # Скіл збірки, деплою та перевірки
│           └── references/deploy-targets.md
├── bbmodels/                         # Вихідні проєкти Blockbench (.bbmodel)
├── scripts/                          # Автономні Python-скрипти (без залежності від scratch)
│   ├── project_config.json           # Централізована конфігурація шляхів
│   ├── javac_classpath.txt           # Classpath залежностей
│   ├── build_all.py                  # Єдина точка входу збірки та деплою
│   ├── build_refactor.py             # Компіляція всіх 32 Java-файлів у build/classes
│   ├── package_refactor.py           # Пакування JAR + синхронізація у модпак і ZIP
│   ├── verify_128_jar.py             # Перевірка класів, 128×128 PNG, меж UV і JSON
│   ├── upgrade_textures_128.py       # Генератор текстур 128×128 і UV-ремапер
│   ├── generate_twin_fangs_anims.py  # Генератор плавних анімацій Epic Fight
│   └── validate_json_hook.py         # Скрипт хука перевірки JSON
└── src/main/
    ├── java/com/swampwanderer/       # 32 Java-файли (у т.ч. SwampBalance.java)
    └── resources/                    # Стандартний макет META-INF/, assets/, data/
```

---

## Основні модулі та механіки

### 1. Бос: Forgotten Swamp Wanderer
- **`BossSkill`** — декларативний реєстр атак і скілів (`CLAW_SWIPE`, `TWIN_COMBO_1..4`, `AOE_SWEEP`, `PETAL_NOVA`, `TOXIC_SPIT` — 1 снаряд на ціль, `ROOT_LASH`, `SAKURA_BLOOM`, `IMPALE_RAM`, `PHASE2_TRANSITION`).
- **`BossSkillScheduler`**, **`BossAbilityExecutor`**, **`BossTwinComboHandler`**, **`BossCombatUtils`** — планувальник кулдаунів, виконання скілів, спавн снарядів і 3D-пуп'янків `ExplosiveBudEntity`.
- **Візуал:** GeckoLib-модель [forgotten_swamp_wanderer.geo.json](src/main/resources/assets/swampwanderer/geo/entity/forgotten_swamp_wanderer.geo.json) (41 кістка) та текстура `128×128` [forgotten_swamp_wanderer.png](src/main/resources/assets/swampwanderer/textures/entity/forgotten_swamp_wanderer.png).

### 2. Парна зброя: Twin Bog-Iron Fangs
- **Комбо та баланс ([SwampBalance.java](src/main/java/com/swampwanderer/SwampBalance.java), [WeaponEvents.java](src/main/java/com/swampwanderer/event/WeaponEvents.java)):** `+15%` за удар, максимум `+75%` (5 стеків), вікно комбо 60 тіків, автоматичне екіпірування лівого клинка.
- **Epic Fight ([EpicFightCompat.java](src/main/java/com/swampwanderer/compat/EpicFightCompat.java)):** реєструється лише під `ModList.get().isLoaded("epicfight")`, не змінюючи чужі анімації; власний пресет `swampwanderer:twin_fangs` із 7 анімаціями, `data/*.json` масками/шлейфами, `item_skins` (`1.7`-блокова довжина) та текстурою `128×128` [twin_bog_iron_fangs.png](src/main/resources/assets/swampwanderer/textures/item/twin_bog_iron_fangs.png).

### 3. Маска: Forgotten Crown Mask (Curios)
- Окрема геометрія `bleeding_eyes_mask` (`128×128`) у [forgotten_crown_mask.geo.json](src/main/resources/assets/swampwanderer/geo/item/forgotten_crown_mask.geo.json) із коректним Z-виступом перед волоссям гравця.
- **`ForgottenCrownMaskCurioRenderer`** + **`EpicFightClientCompat`**: у бойовому режимі Epic Fight прив'язується до анімованого суглоба `Head` замість `Root`.

---

## Збірка, деплой та перевірка

Повний автономний цикл з кореня проєкту:
```powershell
python scripts/build_all.py
```

Додаткові прапорці `build_all.py`:
- `--regen-textures` — перегенерувати `128×128` текстури;
- `--regen-anims` — перегенерувати анімації парних клинків Epic Fight;
- `--skip-zip` — пропустити перепакування `vst_modpack (3).zip` під час швидкого тестування.
