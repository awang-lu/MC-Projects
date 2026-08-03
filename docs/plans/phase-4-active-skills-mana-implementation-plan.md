# RPGCore Phase 4 Active Skills And Mana Implementation Plan

Date: 2026-08-03

> 本文件是 Phase 4 coding agent 的执行规范。必须按 Task 0-8 顺序实现并持续完成到最终验证；遇到真实 API 阻塞时才停下报告。不要跳过测试，不要实现计划外功能，不要自行改变设计常量。

## Goal

在现有 NeoForge 1.21.11 `RPGCore` 中完成一个最小主动技能闭环：

```text
魔法师持有持久化法力
-> 主手右键学徒法杖
-> 检查职业、武器、冷却和法力
-> 锁定前方可见的最近敌对生物
-> 消耗法力并进入冷却
-> 提交一次基础伤害
-> 现有 CombatEvents 追加一次 magicAttack
-> 原版声音、粒子和中文 action bar 提供反馈
```

Phase 4 结束时，剑士和未选择职业的玩家显示 `0/0` 法力；只有魔法师拥有并回复法力。

## Source Of Truth

发生冲突时按以下优先级执行：

1. `docs/design/rpgcore-phase-4-active-skills-mana.md`
2. 本实施计划
3. `docs/decisions/0002-use-chinese-player-facing-text.md`
4. 当前代码风格
5. 当前 Minecraft 1.21.11 / NeoForge 26.1 mappings 和本地依赖源码

不要使用旧 Forge、Fabric、Paper、Spigot、Bukkit 或 Purpur 教程覆盖这些规则。

## Required Context

工作目录：

```text
/Users/awang-lu/Projects/MC-Projects
```

编码前按顺序完整阅读：

1. `README.md`
2. `docs/project-brief.md`
3. `docs/decisions/0001-use-neoforge-1.21.11.md`
4. `docs/decisions/0002-use-chinese-player-facing-text.md`
5. `docs/design/rpgcore-phase-2-classes-attributes.md`
6. `docs/design/rpgcore-phase-3-combat-weapons.md`
7. `docs/design/rpgcore-phase-4-active-skills-mana.md`
8. `docs/handoff/coding-model-handoff-template.md`
9. 本文件
10. `docs/project-journal.md`

然后阅读当前实现：

```text
rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java
rpgcore/src/main/java/com/awang/rpgcore/data/PlayerRpgData.java
rpgcore/src/main/java/com/awang/rpgcore/data/ModAttachments.java
rpgcore/src/main/java/com/awang/rpgcore/attributes/AttributeService.java
rpgcore/src/main/java/com/awang/rpgcore/attributes/RpgAttributes.java
rpgcore/src/main/java/com/awang/rpgcore/command/RpgCommands.java
rpgcore/src/main/java/com/awang/rpgcore/item/ModItems.java
rpgcore/src/main/java/com/awang/rpgcore/weapon/RpgWeaponRules.java
rpgcore/src/main/java/com/awang/rpgcore/weapon/RpgWeaponService.java
rpgcore/src/main/java/com/awang/rpgcore/event/CombatEvents.java
rpgcore/src/main/java/com/awang/rpgcore/event/KillRewardEvents.java
rpgcore/src/test/java/com/awang/rpgcore/data/PlayerRpgDataTest.java
rpgcore/src/test/java/com/awang/rpgcore/combat/CombatServiceTest.java
```

开始改代码前先报告：

- Minecraft、NeoForge、JDK 和 Java target 版本。
- Phase 4 的目标和非目标。
- 固定的法力公式、技能消耗、冷却、范围、角度和伤害。
- 当前工作树是否已有未提交修改。
- Task 0 的基线验证结果。

## Technical Baseline

- Minecraft: 1.21.11
- NeoForge docs track: 26.1
- Development JDK: 25
- Java bytecode target: 21
- Existing test count before Phase 4: 41
- Player data: NeoForge Data Attachment with codec and `copyOnDeath()`
- Player-facing text: Chinese
- Commands, IDs, package names and Java identifiers: English

## Fixed Constants And Invariants

### Mana

```text
Mage maxMana = 20 + AttributeService intelligence * 5
Swordsman maxMana = 0
None maxMana = 0
regen interval = 20 server ticks
regen amount = 1
```

Persist exactly:

```text
currentMana: int
manaInitialized: boolean
```

Codec defaults exactly:

```text
currentMana = 0
manaInitialized = false
```

Rules:

- `maxMana` is derived and must not be persisted.
- `ManaService` obtains Intelligence through `AttributeService`; it must not duplicate the Intelligence growth formula.
- `manaInitialized == false` means new or pre-Phase-4 data. Login refills to `maxMana` and changes it to `true`.
- `manaInitialized == true` preserves legitimate `currentMana = 0` across reconnects.
- Respawn, class selection and level-up refill to the current `maxMana`.
- Only Mage regenerates mana.

### Arcane Bolt

```text
skill id = arcane_bolt
display name = 奥术飞弹
required class = mage
required main-hand item = rpgcore:apprentice_staff
mana cost = 20
cooldown = 40 ticks
search range = 12 blocks
maximum view angle = 15 degrees
minimum direction dot product = cos(15 degrees), approximately 0.9659
base damage submitted by SkillService = 4.0
Mage level 1 magicAttack = 2.5
expected unarmored level 1 RPG damage = 6.5, never 9.0
```

The skill is an instant server-side hit. Do not create a projectile entity or custom damage type.

### Cooldown

Use Minecraft's per-player item cooldown for the Apprentice Staff. Do not store cooldown in `PlayerRpgData`. Reconnecting clears cooldown; this is accepted in Phase 4.

### Skill Results

Use exactly:

```java
public enum SkillCastResult {
    SUCCESS,
    WRONG_CLASS,
    WRONG_WEAPON,
    COOLDOWN,
    NOT_ENOUGH_MANA,
    NO_TARGET
}
```

Precondition order is fixed:

```text
class -> weapon -> cooldown -> mana -> target
```

## Required File Structure

Create exactly:

```text
rpgcore/src/main/java/com/awang/rpgcore/mana/ManaService.java
rpgcore/src/main/java/com/awang/rpgcore/skill/SkillCastResult.java
rpgcore/src/main/java/com/awang/rpgcore/skill/SkillRules.java
rpgcore/src/main/java/com/awang/rpgcore/skill/SkillService.java
rpgcore/src/main/java/com/awang/rpgcore/item/MageStaffItem.java
rpgcore/src/main/java/com/awang/rpgcore/event/ManaEvents.java

rpgcore/src/test/java/com/awang/rpgcore/mana/ManaServiceTest.java
rpgcore/src/test/java/com/awang/rpgcore/skill/SkillRulesTest.java
```

Also modify existing files named by each task. Do not merge all logic into `MageStaffItem`, `RpgCommands` or `RPGCore`.

## Scope Rules

Do not add:

- custom weapon models or textures
- custom projectile entities
- custom damage types
- skill trees, skill points or multiple skills
- a Swordsman active skill
- HUD, GUI or custom screens
- custom networking packets
- custom particle or sound assets
- recipes, loot tables or weapon restrictions
- custom mobs, Bosses, quests or dungeons
- config files, databases, modpack packaging or production server packaging

Use an existing Minecraft sound and existing Minecraft particles for successful casts. This does not permit adding custom assets.

Do not stage, commit, reset or revert repository changes unless the user explicitly asks. Preserve unrelated worktree changes.

## Task 0: Establish The Baseline

Do not edit code yet.

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git status --short

cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --rerun-tasks
./gradlew clean build
```

Expected before Phase 4:

- 41 tests pass.
- Build succeeds.
- Existing dirty files are recorded and preserved.

If the baseline fails, report the exact pre-existing failure before changing Phase 4 code. Do not hide a baseline failure by weakening tests.

## Task 1: Extend Player Data And Prove Old-Save Compatibility

Modify:

```text
rpgcore/src/main/java/com/awang/rpgcore/data/PlayerRpgData.java
rpgcore/src/main/java/com/awang/rpgcore/data/ModAttachments.java
rpgcore/src/test/java/com/awang/rpgcore/data/PlayerRpgDataTest.java
```

Create a codec-focused test in the same package, using a clear name such as:

```text
rpgcore/src/test/java/com/awang/rpgcore/data/PlayerRpgDataCodecTest.java
```

Implementation requirements:

- Add `int currentMana` and `boolean manaInitialized`.
- Keep the existing zero-, three- and four-argument constructors working.
- Existing constructors initialize `currentMana = 0` and `manaInitialized = false`.
- Add a constructor path containing both new fields.
- Add accessors and setters consistent with existing `PlayerRpgData` style.
- `copy()` preserves both new fields and remains independent.
- Extend the attachment codec with optional `currentMana` default `0` and optional `manaInitialized` default `false`.
- Expose the codec to the package-level test through the narrowest practical package-private accessor; do not make unrelated registration internals public.

Required tests:

- Existing constructor behavior still passes.
- New fields start as `0` and `false`.
- A Phase 4 object preserves both fields through `copy()`.
- Codec decodes Phase 3 JSON containing only `level`, `xp`, `totalXp` and `rpgClass`.
- Decoded Phase 3 data has `currentMana = 0`, `manaInitialized = false`.
- Codec round-trips `currentMana = 0`, `manaInitialized = true` without changing either value.
- Codec round-trips a positive current mana value.

Verification:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --tests com.awang.rpgcore.data.PlayerRpgDataTest --tests com.awang.rpgcore.data.PlayerRpgDataCodecTest
```

## Task 2: Implement Pure Mana Rules

Create:

```text
rpgcore/src/main/java/com/awang/rpgcore/mana/ManaService.java
rpgcore/src/test/java/com/awang/rpgcore/mana/ManaServiceTest.java
```

`ManaService` must remain free of Minecraft entity, level and event classes. It may depend on `PlayerRpgData`, `RpgClass` and `AttributeService`.

Implement behavior equivalent to:

```text
maxMana(rpgClass, level)
initializeIfNeeded(data)
clamp(data)
refill(data)
spend(data, amount) -> boolean
regenerate(data, amount)
```

Rules:

- Mage level 1 max mana is 45.
- Mage level 2 max mana is 60 because Intelligence is 8.
- Swordsman, None and null class max mana are 0.
- Invalid level uses the same level-1 clamp as `AttributeService`.
- `initializeIfNeeded` only refills when `manaInitialized` is false, then sets it true.
- Initialized zero mana remains zero when normalized or reconnected.
- `spend` succeeds only for positive cost with enough mana.
- Failed spend does not mutate data.
- Regeneration and refill never exceed `maxMana`.
- Non-Mage regeneration leaves mana at 0.

Required tests cover every rule above, including null class and invalid amounts.

Verification:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --tests com.awang.rpgcore.mana.ManaServiceTest
```

## Task 3: Wire Mana Lifecycle And Commands

Create or modify:

```text
rpgcore/src/main/java/com/awang/rpgcore/event/ManaEvents.java
rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java
rpgcore/src/main/java/com/awang/rpgcore/command/RpgCommands.java
rpgcore/src/main/java/com/awang/rpgcore/event/KillRewardEvents.java
```

`ManaEvents` responsibilities:

- On `PlayerLoggedInEvent`, server-side only: initialize uninitialized data or clamp initialized data.
- On `PlayerRespawnEvent`, server-side only: refill and mark initialized.
- On the current NeoForge 26.1 player post-tick event, server-side only: every 20 player ticks regenerate 1 mana for Mage.
- Natural regeneration sends no chat or action-bar message.

Before using a tick event name or phase, inspect the current local mappings/source. Do not copy an older NeoForge event signature.

Register each new listener exactly once in `RPGCore`.

Update progression integration:

- Successful class selection refills mana after setting the class.
- `/rpg addxp` refills mana only when the result leveled up.
- Hostile-mob XP refills mana only when the result leveled up.
- Existing max-health update behavior remains unchanged.

Update commands:

- `/rpg stats` adds `法力: current/max` without removing existing fields.
- Add `/rpg mana`, which only reads and displays `法力: current/max`.
- None and Swordsman display `0/0`.
- Command output remains in the chat area and is Chinese.

Verification:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --rerun-tasks
```

## Task 4: Implement Pure Skill Rules

Create:

```text
rpgcore/src/main/java/com/awang/rpgcore/skill/SkillCastResult.java
rpgcore/src/main/java/com/awang/rpgcore/skill/SkillRules.java
rpgcore/src/test/java/com/awang/rpgcore/skill/SkillRulesTest.java
```

Put the stable skill constants in `SkillRules` or a narrowly scoped constant holder used by it:

```text
ARCANE_BOLT_ID = arcane_bolt
ARCANE_BOLT_MANA_COST = 20
ARCANE_BOLT_COOLDOWN_TICKS = 40
ARCANE_BOLT_RANGE = 12.0
ARCANE_BOLT_MIN_DOT = cos(15 degrees)
ARCANE_BOLT_BASE_DAMAGE = 4.0
```

Add two pure validation methods:

```text
checkPreconditions(rpgClass, weaponType, onCooldown, currentMana)
checkTarget(hasTarget)
```

`checkPreconditions` must return `SkillCastResult` using this exact order:

1. non-Mage -> `WRONG_CLASS`
2. wrong weapon -> `WRONG_WEAPON`
3. on cooldown -> `COOLDOWN`
4. mana below 20 -> `NOT_ENOUGH_MANA`
5. otherwise -> `SUCCESS`

`checkTarget(false)` returns `NO_TARGET`; `checkTarget(true)` returns `SUCCESS`. `SkillService` only searches for a target after `checkPreconditions` returns `SUCCESS`.

The pure method does not mutate mana and does not depend on Minecraft classes.

Required tests:

- At least one test for every result across the two methods.
- Tests proving priority, such as wrong class plus no mana returning `WRONG_CLASS`.
- Null class and null weapon are safe failures.
- Exactly 20 mana succeeds when all other conditions pass.
- 19 mana fails.
- Arcane Bolt base damage passed into `CombatService.applyDamageBonus` for Mage level 1 and Staff produces 6.5, not 9.0.

Verification:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --tests com.awang.rpgcore.skill.SkillRulesTest --tests com.awang.rpgcore.combat.CombatServiceTest
```

## Task 5: Convert The Apprentice Staff Into The Skill Entry Point

Create or modify:

```text
rpgcore/src/main/java/com/awang/rpgcore/item/MageStaffItem.java
rpgcore/src/main/java/com/awang/rpgcore/item/ModItems.java
```

Requirements:

- Keep registry ID `rpgcore:apprentice_staff` unchanged.
- Keep the existing item JSON and vanilla Blaze Rod model unchanged.
- Register `APPRENTICE_STAFF` with `MageStaffItem` instead of plain `Item`.
- `MageStaffItem` handles only the current-version item-use entry point and delegates to `SkillService`.
- Only main-hand use may cast.
- Client-side invocation must not change mana, cooldown, health or world entities.
- Do not put target search, damage calculation or mana mutation directly in `MageStaffItem`.

Inspect the current Minecraft 1.21.11 item-use method and return type before implementing. Use the version-correct method rather than an old `InteractionResultHolder` tutorial if mappings differ.

## Task 6: Implement SkillService Targeting, Damage And Feedback

Create:

```text
rpgcore/src/main/java/com/awang/rpgcore/skill/SkillService.java
```

### Target Search

Implement exactly:

1. Use player eye position and normalized look vector.
2. Query `LivingEntity` candidates within 12 blocks.
3. Keep only alive, non-player entities implementing `net.minecraft.world.entity.monster.Enemy`.
4. Candidate center distance squared from player eye must be `<= 144`.
5. Normalized direction-to-target dot look vector must be `>= SkillRules.ARCANE_BOLT_MIN_DOT`.
6. `player.hasLineOfSight(target)` must be true.
7. Choose the candidate with the smallest distance squared.

Do not select targets through walls, behind the player, outside the cone or outside range.

### Cast Flow

On the server:

1. Read `PlayerRpgData` and the main-hand weapon type.
2. Call `SkillRules.checkPreconditions` so class, weapon, cooldown and mana use the fixed order.
3. Search for a target only after `checkPreconditions` returns `SUCCESS`.
4. Call `SkillRules.checkTarget`; a missing target becomes `NO_TARGET`.
5. On failure, do not mutate mana or cooldown and do not damage anything.
6. On success, spend exactly 20 mana.
7. Add exactly 40 ticks of Apprentice Staff item cooldown.
8. Submit exactly 4.0 base damage using the current-mapping existing player-attack damage source and version-correct hurt method.
9. Let existing `CombatEvents` add `magicAttack` exactly once. Do not add it in `SkillService`.
10. Keep the casting player as damage-source entity so existing kill XP works.

Once a valid target is locked, the cast consumes mana and cooldown even if Minecraft invulnerability or another rule prevents actual health loss.

### Feedback

- Map each failure result to concise Chinese text.
- Show skill feedback in the action bar, not normal chat.
- On success show current mana, for example `奥术飞弹 | 法力: 25/45`.
- On success play at least one existing Minecraft sound.
- On success spawn existing Minecraft particles at the caster/target or along the instant-hit path.
- Do not add custom assets or packets.

Suggested Chinese failures:

```text
WRONG_CLASS: 只有魔法师可以使用奥术飞弹。
WRONG_WEAPON: 需要主手装备学徒法杖。
COOLDOWN: 技能正在冷却中。
NOT_ENOUGH_MANA: 法力不足，无法施放奥术飞弹。
NO_TARGET: 前方没有可攻击的目标。
```

## Task 7: Run Full Automated And Manual Verification

### Automated

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --rerun-tasks
./gradlew clean build
```

Requirements:

- All existing 41 tests still pass.
- Report the exact new total test count.
- Do not weaken or delete existing tests.
- Build produces the mod JAR successfully.

### Manual Scenario A: Mage

Use player/world A:

```text
/rpg class choose mage
/rpg weapon give
/rpg stats
/rpg mana
```

Verify:

- Mage level 1 shows `45/45` after class selection.
- First valid cast costs 20 mana, applies cooldown, damages the target and plays vanilla sound/particles.
- Cast during cooldown does not damage or spend mana.
- The first successful cast immediately changes 45 mana to 25 before regeneration.
- After cooldown and a second successful cast, mana is below 20; the exact observed value may include natural regeneration tick timing.
- A third cast fails for insufficient mana until regeneration reaches 20.
- Mana regenerates by 1 per second and never exceeds max.
- Empty space does not spend mana or apply cooldown.
- A target behind a wall does not spend mana or take damage.
- A target behind/outside 15 degrees does not spend mana or take damage.
- A target beyond 12 blocks is not selected.
- With two valid targets, the nearer one is selected.
- Skill failure text uses action bar and Chinese.
- Skill kill grants the existing RPG hostile-kill XP.
- Reconnect preserves current mana, including legitimate zero.
- Respawn refills mana.
- Level-up refills to the new max.

### Manual Scenario B: Swordsman

Use a different player/world B because class change is not supported:

```text
/rpg class choose swordsman
/rpg weapon give
/rpg stats
/rpg mana
```

Verify:

- Mana displays `0/0`.
- Apprentice Sword cannot cast.
- A creatively obtained Apprentice Staff returns the Chinese wrong-class result and changes no resource or target health.

### Manual Scenario C: Phase 3 Save Upgrade

Use a real world/player save created before mana fields existed:

- World loads without codec errors.
- Existing level, XP, total XP and class remain intact.
- Mage first login initializes to current max and sets `manaInitialized = true`.
- After spending to zero and reconnecting, mana remains zero instead of refilling.

If the coding environment cannot perform interactive game actions, do not claim these scenarios passed. Report automated results separately and give the user this exact remaining checklist.

## Task 8: Update Documentation And Report

After implementation, update:

```text
docs/project-journal.md
docs/code-walkthrough.md
docs/code-walkthrough.html
rpgcore/README.md
```

Record:

- actual files and architecture
- codec migration behavior
- mana and skill constants
- exact automated test count
- build result
- which manual scenarios actually passed
- any manual scenarios still awaiting the user
- API differences discovered in NeoForge 26.1
- confirmation that non-goals were not implemented

Do not mark Phase 4 implemented in `README.md`, `docs/project-brief.md` or `docs/plans/README.md` until all required automated checks pass. If manual checks remain, state `code complete, manual verification pending` instead of claiming full completion.

## Final Acceptance Checklist

- [ ] Baseline tests and build were recorded before edits.
- [ ] `currentMana` and `manaInitialized` persist through the attachment codec.
- [ ] Missing Phase 3 mana fields decode safely.
- [ ] Legitimate initialized zero mana survives codec round-trip and reconnect.
- [ ] `maxMana` is derived and Mage-only.
- [ ] Mage level 1 max mana is 45; Swordsman and None are 0.
- [ ] Mana lifecycle events run server-side once and do not spam messages.
- [ ] `/rpg stats` and `/rpg mana` show correct Chinese values.
- [ ] `SkillCastResult` and `SkillRules` implement the fixed failure order.
- [ ] Apprentice Staff keeps its registry ID and resources.
- [ ] Targeting enforces range, 15-degree cone, visibility and nearest target.
- [ ] SkillService submits only 4.0 base damage.
- [ ] Existing CombatEvents adds magicAttack exactly once.
- [ ] Level 1 unarmored expected RPG damage is 6.5, not 9.0.
- [ ] Skill damage preserves player attribution and hostile-kill XP.
- [ ] Failed casts never spend mana or add cooldown.
- [ ] Successful casts use vanilla sound, particles and Chinese action-bar feedback.
- [ ] Existing 41 tests plus all new tests pass.
- [ ] `./gradlew clean build` succeeds.
- [ ] Manual scenarios are truthfully reported.
- [ ] No Phase 4 non-goal was added.

## Final Report Format

```text
Phase 4 implementation status:

Tasks completed:

Files created:

Files modified:

Baseline verification:

Final automated test count and result:

Build result and JAR path:

Manual Scenario A result:

Manual Scenario B result:

Manual Scenario C result:

Remaining verification:

NeoForge 26.1 API decisions:

Non-goals confirmation:

Blockers or uncertainties:
```
