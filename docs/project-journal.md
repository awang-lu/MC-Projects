# Project Journal

## 2026-06-23

初始讨论和方向确认。

已确认：

- 项目目标是做一个 Minecraft RPG Mod 服，用来和朋友一起玩。
- 用户希望从第一个 Mod 开始，边学习边开发。
- 用户希望把项目决策和计划写成文档，方便回溯，也方便交给其他模型执行代码。
- 技术路线选择 NeoForge。
- 版本路线选择 Minecraft 1.21.11、NeoForge 26.1、Java 25。
- 第一个 Mod 选择 `RPGCore`。
- 第一阶段选择最小可玩等级核心，而不是先做物品、Boss、职业或完整 UI。

第一阶段设计：

- 玩家击杀敌对生物获得 10 RPG XP。
- 玩家有 `level`、`xp`、`totalXp` 三个核心数据。
- 等级从 1 开始。
- 升到下一级需要 `100 * 当前等级` XP。
- 需要提供 `/rpg level` 和 `/rpg addxp <amount>` 命令帮助测试。
- 玩家退出重进后数据必须保留。

当前产物：

- 创建项目文档结构。
- 写入项目简介、技术决策、第一阶段设计、术语表和执行模型交接模板。
- 写入 `docs/plans/phase-1-implementation-plan.md`，作为后续执行模型的详细实施计划。

下一步：

- 用户 review 实施计划。
- 实施计划通过后，再创建 NeoForge `rpgcore/` 工程并开始写代码。

## 2026-07-13

Implemented RPGCore phase 1.

Completed:

- Generated `rpgcore/` as a NeoForge 1.21.11 project.
- Added persistent player RPG data with `level`, `xp`, and `totalXp`.
- Added pure leveling logic with automated tests.
- Added `/rpg level`.
- Added operator-only `/rpg addxp <amount>`.
- Added hostile mob kill XP rewards.
- Verified client startup.
- Verified dedicated server startup.
- Verified data persistence after leaving and rejoining.
- Verified data survives player death.

Notes:

- Phase 1 still intentionally excludes professions, skills, custom UI, custom items, custom mobs, config files, and production server packaging.
- Minecraft 1.21.5+ API changes encountered: permission system moved from `hasPermission(int)` to `PermissionSet`/`PermissionLevel`/`Permission.HasCommandLevel`; `Enemy` interface moved to `net.minecraft.world.entity.monster.Enemy`; Gradle 9.x requires explicit `junit-platform-launcher` dependency.
- All 10 acceptance criteria verified: client/server startup, `/rpg level`, `/rpg addxp`, hostile mob XP, passive entity no XP, data persistence, death preservation.
- 9 unit tests passing (4 PlayerRpgData + 5 LevelingService).
- Source files: 7 production classes + 2 test classes, under `rpgcore/src/main/java/com/awang/rpgcore/`.

下一步：

- 用户决定 Phase 2 方向（职业、技能、自定义物品、Boss、自定义 UI 等）。

## 2026-07-28

Planned RPGCore phase 2.

Confirmed direction:

- Phase 2 should add a class and attribute foundation, not full skills or weapons yet.
- First playable classes are Swordsman and Mage.
- Swordsman focuses on Strength and Vitality.
- Mage focuses on Intelligence and lower Vitality.
- Weapons are important for the long-term design, but sword/staff/orb implementation is deferred to Phase 3.

Created:

- `docs/design/rpgcore-phase-2-classes-attributes.md`
- `docs/plans/phase-2-classes-attributes-implementation-plan.md`

Implemented RPGCore phase 2.

Completed:

- Added `RpgClass` with `none`, `swordsman`, and `mage`.
- Extended player RPG data with persistent selected class.
- Added class-based attribute calculations.
- Added `/rpg class`.
- Added `/rpg class choose swordsman`.
- Added `/rpg class choose mage`.
- Added `/rpg stats`.
- Verified class selection persists after leaving and rejoining.
- Verified selected class survives death.

Notes:

- Phase 2 intentionally does not change real combat damage.
- Phase 2 intentionally does not add weapons, skills, mana, custom UI, config files, or class reset.

下一步:

- Phase 3 should add combat formulas and class weapons.

## 2026-07-28 Phase 3 Planning

Reviewed Phase 2 implementation and documentation.

Findings:

- Phase 2 code matched the approved design and passed automated verification.
- `./gradlew test --rerun-tasks` passed with 23 tests.
- `./gradlew clean build` passed and produced `rpgcore-1.0.0.jar`.
- Handoff and walkthrough documents still referenced Phase 1 assumptions and needed synchronization.

Documentation updated:

- Rewrote `docs/handoff/coding-model-handoff-template.md` for the current Phase 2 project state.
- Replaced the old MDK-style `rpgcore/README.md` with an RPGCore-specific README.
- Updated `docs/code-walkthrough.md` and `docs/code-walkthrough.html` to describe Phase 1 and Phase 2.

Phase 3 direction:

- Add starter class weapons: Apprentice Sword and Apprentice Staff.
- Apply calculated `maxHealth` to the real player max health attribute.
- Apply `physicalAttack` or `magicAttack` as a real damage bonus when the player uses the correct class weapon.
- Add `/rpg weapon` and `/rpg weapon give`.

Created:

- `docs/design/rpgcore-phase-3-combat-weapons.md`
- `docs/plans/phase-3-combat-weapons-implementation-plan.md`

Phase 3 non-goals:

- No spells, mana, projectiles, recipes, loot tables, custom mobs, Bosses, dungeons, custom UI, networking packets, config files, or production server packaging.

下一步:

- Give `docs/plans/phase-3-combat-weapons-implementation-plan.md` to a coding model and ask it to implement task-by-task.

## 2026-07-28

Implemented RPGCore phase 3.

Completed:

- Added starter class weapons: Apprentice Sword and Apprentice Staff.
- Registered items with translations and model files.
- Mapped registered items to RPG weapon types via `RpgWeaponService`.
- Applied calculated `maxHealth` to real player max health via transient attribute modifier.
- Re-applied max health on login, respawn, class selection, and level-up.
- Applied `physicalAttack` or `magicAttack` as a real damage bonus when using the correct class weapon.
- Added `/rpg weapon` and `/rpg weapon give`.
- Updated `/rpg stats` to show held weapon and correct-weapon status.
- Verified no RPG damage bonus for wrong class weapon or player targets.
- Verified data persistence after leaving/rejoining and surviving death.
- 40 tests passing: 7 RpgWeaponRules + 7 CombatService + 3 RpgHealthService + 23 existing Phase 2 tests.

Notes:

- Phase 3 intentionally does not add spells, mana, projectiles, custom damage types, recipes, loot tables, weapon restrictions, armor, custom mobs, bosses, custom UI, config files, or production server packaging.

下一步:

- Phase 4 can choose: Mage active spell and mana, weapon restrictions and recipes, enemy scaling, or lightweight HUD overlay.
