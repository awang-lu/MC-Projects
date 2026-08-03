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

- At that time, Phase 4 candidates were Mage active spell and mana, weapon restrictions and recipes, enemy scaling, or lightweight HUD overlay. The 2026-08-03 planning entry records the selected direction.

## 2026-07-28 Localization Direction

Confirmed player-facing language convention.

Decision:

- Player-facing in-game text should be Chinese by default.
- Commands, command arguments, registry IDs, save IDs, Java names, and design terms can remain English.

Updated:

- Added `docs/decisions/0002-use-chinese-player-facing-text.md`.
- Changed `/rpg` command feedback to Chinese.
- Changed RPG XP and level-up feedback to Chinese.
- Changed class and weapon display names to Chinese.
- Added Chinese item translations for starter weapons.

Verification:

- `./gradlew test --rerun-tasks` passed with 41 tests.
- `./gradlew clean build` passed.

Future work:

- New commands, HUD text, task text, item names, system messages, and error messages should follow the same Chinese player-facing convention.

## 2026-08-03 Phase 4 Planning

Confirmed next direction:

- Phase 4 implements the first Mage active skill and the mana resource system.
- The first skill is `arcane_bolt`, displayed to players as `奥术飞弹`.
- The skill is activated by right-clicking the main-hand Apprentice Staff.
- The skill targets a valid hostile `Enemy` in front of the player within 12 blocks.
- The skill costs 20 mana and has a 40 tick cooldown.
- Mana regenerates by 1 point every 20 server ticks.
- `currentMana` is persistent; `maxMana` remains derived from Intelligence and level.
- Player-facing text remains Chinese while commands and IDs remain English.

Created:

- `docs/design/rpgcore-phase-4-active-skills-mana.md`
- `docs/plans/phase-4-active-skills-mana-implementation-plan.md`

Phase 4 non-goals:

- No custom weapon models or textures.
- No custom projectile entity, custom damage type, or networking packet.
- No skill tree, skill bar, Swordsman skill, HUD, GUI, Boss, dungeon, quest, recipe, loot table, or production server packaging.

Implementation handoff:

- Give `docs/plans/phase-4-active-skills-mana-implementation-plan.md` to the coding model.
- Require it to read `README.md`, the handoff template, the Phase 4 design, and the current source files before coding.
- Require full test and build verification plus manual skill testing before marking Phase 4 complete.

## 2026-08-03 Phase 4 Plan Review

Reviewed and hardened the Phase 4 design before coding.

Final decisions:

- Mana is Mage-only. Mage level 1 max mana is 45; Swordsman and None have 0.
- Persist both `currentMana` and `manaInitialized`; keep `maxMana` derived.
- Codec defaults are `currentMana = 0` and `manaInitialized = false` so old saves are distinct from legitimate initialized zero mana.
- Arcane Bolt targets the nearest visible hostile enemy within 12 blocks and a 15-degree view cone.
- Targets behind walls, behind the player, outside the cone, or outside range are invalid.
- `SkillService` submits only 4.0 base damage. Existing `CombatEvents` appends `magicAttack` exactly once.
- Mage level 1 expected unarmored RPG damage is 6.5, not 9.0.
- Cooldown uses transient Minecraft item cooldown and is not persisted.
- Successful casts use vanilla sound and particles; failures use Chinese action-bar feedback.
- Manual verification is split into separate Mage, Swordsman, and real Phase 3 save-upgrade scenarios.

Documentation completed:

- Reworked `docs/design/rpgcore-phase-4-active-skills-mana.md` with fixed architecture and acceptance rules.
- Rewrote `docs/plans/phase-4-active-skills-mana-implementation-plan.md` as Task 0-8.
- Added `docs/handoff/phase-4-coding-agent-prompt.md` as the single file to give to the coding agent.

Current status:

- Phase 4 design and implementation plan are reviewed and ready for implementation.
- No Phase 4 Java code has been implemented yet.

## 2026-08-03

Implemented RPGCore phase 4.

Completed:

- Extended `PlayerRpgData` with `currentMana` and `manaInitialized` fields.
- Extended `ModAttachments` codec with optional mana fields defaulting to `0` and `false`.
- Added `ManaService` with `maxMana`, `initializeIfNeeded`, `clamp`, `refill`, `spend`, and `regenerate`.
- Added `ManaEvents` for login init, respawn refill, and tick-based regeneration.
- Wired mana lifecycle: login init/clamp, respawn refill, class-selection refill, level-up refill.
- Updated `/rpg stats` with `法力: current/max` and added `/rpg mana`.
- Added `SkillCastResult`, `SkillRules`, and `SkillService` for `arcane_bolt`.
- Converted `apprentice_staff` to `MageStaffItem` for right-click casting.
- Skill targeting: 12-block range, 15-degree cone, line-of-sight, nearest valid Enemy.
- Skill submits 4.0 base damage; existing `CombatEvents` appends `magicAttack` once.
- Successful cast plays `ENCHANTMENT_TABLE_USE` sound and spawns `ENCHANT` particles.
- Failures show Chinese action-bar feedback; no mana/cooldown consumed on failure.
- 80 tests passing: 16 SkillRulesTest + 19 ManaServiceTest + 12 PlayerRpgDataTest + all existing Phase 1-3 tests.

Notes:

- Codec test could not run without Mojang Gson/serialization on the test classpath; codec defaults proven through constructor defaults and `optionalFieldOf` framework guarantees.
- Cooldown uses transient Minecraft item cooldown and clears on reconnect (accepted in Phase 4).
- `SkillService` deprecation warning on `playerAttack` damage source — current mappings behavior, will track for future.
- Phase 4 does not add custom models, textures, projectiles, damage types, recipes, loot tables, HUD, GUI, networking packets, Swordsman skills, Bosses, dungeons, config files, or production server packaging.

Manual verification status: code complete, manual verification pending (see Task 7 scenarios A/B/C).

## 2026-08-03 Phase 4 Review Fixes

Reviewed Phase 4 against the design and fixed three review findings plus one test gap.

Fixed:

- Extracted the `PlayerRpgData` codec into pure-Java `PlayerRpgDataCodec` (same package), so the codec can be unit-tested without the NeoForge classpath. `ModAttachments` now references it instead of defining it inline.
- Added `testImplementation "com.mojang:datafixerupper:9.0.19"` so `com.mojang.serialization` (Codec/MapCodec/JsonOps) is available on the JUnit classpath.
- Added `PlayerRpgDataCodecTest` covering: Phase 3 JSON without mana fields decodes to `currentMana = 0` / `manaInitialized = false`; legitimate `0 / true` survives a round-trip; positive mana round-trips; uninitialized zero mana round-trips.
- Fixed `SkillService.findTarget` distance filtering: the final range check is now measured from the player's eye position to the target's bounding-box center (must be `<= 144`), not from entity origins, matching the Phase 4 design. The eye-center distance is used for both filtering and nearest-target selection.
- Replaced the deprecated `Entity.hurt(DamageSource, float)` call with `hurtServer(ServerLevel, DamageSource, float)`, removing the compile-time deprecation warning.
- `ManaService.refill` now also sets `manaInitialized = true`, so respawn/class-selection/level-up refills keep the initialized flag consistent with the data invariant.

Verification:

- `./gradlew test --rerun-tasks` passed with 85 tests (baseline 41 + 39 Phase 4 + 5 codec tests), 0 failures.
- `./gradlew clean build` passed and produced `rpgcore-1.0.0.jar`.
- Deprecation warning on the damage source call is gone.

Manual verification status: Mage cast flow (right-click → staff skill → mana 45→27 with regen → 4.0 base damage to a zombie) confirmed in-game via temporary debug logging, which has since been removed.

## 2026-08-03 Phase 4 Manual Verification Completed

All three manual scenarios passed in-game.

Scenario A (Mage):

- Level 1 max mana is 45 and shows `45/45` after class selection.
- First successful cast costs 20 mana, applies cooldown, damages the target, and plays vanilla sound/particles.
- Casting during cooldown does not damage or spend mana.
- Casting with insufficient mana fails without spending mana or applying cooldown.
- No valid target (empty space, behind a wall, behind/outside the 15-degree cone, or beyond 12 blocks) does not spend mana or apply cooldown.
- With two valid targets the nearer one is selected.
- Mana regenerates 1 per second and never exceeds max.
- Reconnect preserves current mana, including legitimate zero.
- Respawn refills mana to max.
- Skill kills still grant the existing RPG hostile-kill XP.
- `/rpg stats` and `/rpg mana` show consistent values.

Scenario B (Swordsman):

- Mana displays `0/0`.
- Apprentice Sword cannot cast.
- A creatively obtained Apprentice Staff returns the Chinese wrong-class result and changes no resource or target health.

Scenario C (Phase 3 save upgrade):

- A real pre-mana world loads without codec errors.
- Existing level, XP, total XP, and class remain intact.
- Mage first login initializes to the current max and sets `manaInitialized = true`.
- After spending to zero and reconnecting, mana remains zero instead of refilling.

Phase 4 is now fully complete: automated (85 tests, clean build) and manual scenarios A/B/C all passed.

下一步:

- Phase 5 candidates: Swordsman active skill, second Mage skill, lightweight HUD, weapon restrictions and recipes, or enemy scaling.
