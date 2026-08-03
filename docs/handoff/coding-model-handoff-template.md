# Coding Model Handoff Template

Use this file when asking another model to implement code for this project.

For Phase 4, prefer the complete task-specific prompt in `docs/handoff/phase-4-coding-agent-prompt.md`; it already includes the required reading order, fixed constants, scope restrictions and final reporting rules.

## Current Project State

- Workspace: `/Users/awang-lu/Projects/MC-Projects`
- Main mod project: `rpgcore/`
- Loader: NeoForge
- Minecraft: 1.21.11
- NeoForge docs track: 26.1
- Development JDK: 25
- Java bytecode target: 21
- Phase 1: implemented RPG XP, leveling, persistence, death-copy, `/rpg level`, `/rpg addxp <amount>`
- Phase 2: implemented Swordsman/Mage class selection, persistent `rpgClass`, attribute calculation, `/rpg class`, `/rpg stats`
- Phase 3: implemented starter class weapons, real max health application, RPG damage bonuses, `/rpg weapon`, `/rpg weapon give`
- Phase 4: reviewed and ready for implementation, but not implemented; Mage-only persistent mana and `arcane_bolt`
- Player-facing text convention: use Chinese for in-game messages and item display names; keep commands, IDs, and code terms in English

## Required Prompt Skeleton

```text
You are implementing code in /Users/awang-lu/Projects/MC-Projects.

Read these files first:
1. README.md
2. docs/project-brief.md
3. docs/decisions/0001-use-neoforge-1.21.11.md
4. docs/decisions/0002-use-chinese-player-facing-text.md
5. docs/design/rpgcore-phase-1-leveling.md
6. docs/design/rpgcore-phase-2-classes-attributes.md
7. docs/design/rpgcore-phase-3-combat-weapons.md
8. docs/design/rpgcore-phase-4-active-skills-mana.md
9. docs/project-journal.md
10. docs/handoff/coding-model-handoff-template.md
11. <paste the exact phase plan file for this task>

Do not start coding until you have summarized:
- the selected Minecraft / NeoForge / Java versions
- the exact phase objective
- the non-goals
- the acceptance criteria
- the exact task you are starting

Your task is:
<paste the specific implementation step here>

Constraints:
- This is a NeoForge mod project, not Paper, Spigot, Bukkit, Purpur, Fabric, or old Forge.
- Use Minecraft 1.21.11 and NeoForge 26.1 docs.
- Use Java 25 for development while keeping Java target 21.
- Keep code scoped to the requested step.
- Preserve existing Phase 1, Phase 2, and Phase 3 behavior.
- Do not add unplanned systems outside the active phase plan.
- Use Chinese for player-facing in-game text, item display names, errors, and feedback.
- Keep commands, command arguments, registry IDs, save IDs, Java names, and design terms in English unless a later decision says otherwise.
- Prefer pure Java services and unit tests for formulas.
- Run the requested verification commands and report exact results.

When finished, report:
- files changed
- commands run
- verification results
- any blockers or uncertain API points
```

## Review Checklist For Returned Code

Before accepting code from another model, check:

- Did it work inside `rpgcore/` instead of dumping source files in the repo root?
- Did it use NeoForge, not another loader?
- Did it preserve existing commands: `/rpg level`, `/rpg addxp <amount>`, `/rpg class`, `/rpg stats`?
- Did it preserve player data persistence and death-copy behavior?
- Did it avoid static-only player data storage?
- Did it avoid storing derived attributes as persistent data?
- Did it keep class IDs stable: `none`, `swordsman`, `mage`?
- Did it keep item IDs stable, such as `apprentice_sword` and `apprentice_staff`?
- If implementing Phase 4, did it keep `currentMana` persistent while leaving `maxMana` derived?
- If implementing Phase 4, did it persist `manaInitialized` and distinguish an old save from legitimate zero mana?
- If implementing Phase 4, did old saves without mana fields load safely?
- If implementing Phase 4, did Mage level 1 get 45 max mana while Swordsman and None get 0?
- If implementing Phase 4, did `arcane_bolt` require Mage plus the apprentice staff?
- If implementing Phase 4, did failed casts avoid mana cost and cooldown?
- If implementing Phase 4, did targeting enforce 12 blocks, a 15-degree cone, line of sight, and nearest target?
- If implementing Phase 4, did SkillService submit only 4.0 base damage and let `CombatEvents` add `magicAttack` once?
- If implementing Phase 4, was the level-1 unarmored expected damage 6.5 rather than 9.0?
- If implementing Phase 4, did successful casts use vanilla sound/particles and failures use Chinese action-bar text?
- If implementing Phase 4, did it avoid custom projectiles, damage types, networking, HUD, and skill trees?
- Did it use Chinese for player-facing text?
- Did it keep old saves compatible?
- Did it run `./gradlew test --rerun-tasks`?
- Did it run `./gradlew clean build`?
- If manual game behavior changed, did it document exact in-game verification steps?

## If The Model Is Unsure

Tell the model to stop and ask rather than guessing if it is unsure about:

- NeoForge 1.21.11 event names
- Data Attachment serialization APIs
- item registration APIs
- item model/resource file locations
- damage event APIs
- player tick event APIs
- item use and item cooldown APIs
- line-of-sight and entity targeting APIs
- player-attributed damage source APIs
- player attribute modifier APIs
- player death or respawn behavior
- command registration APIs
- dedicated server setup

## Known API Changes (Minecraft 1.21.5+ / NeoForge 26.1)

The following APIs differ from what older NeoForge/Minecraft tutorials describe. Coding models must use the new APIs:

| Concern | Old API (pre-1.21.5) | New API (1.21.5+ / 1.21.11) |
|---|---|---|
| Permission check | `source.hasPermission(2)` | `source.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS))` |
| Hostile mob marker | `net.minecraft.world.entity.Enemy` | `net.minecraft.world.entity.monster.Enemy` |
| JUnit launcher (Gradle 9) | Implicit | Add `testRuntimeOnly "org.junit.platform:junit-platform-launcher"` |
| Test Minecraft deps | N/A | Unit tests using Minecraft classes need NeoForge on test classpath; prefer pure-Java tests without Minecraft deps |
| Item registration | older examples may use direct `DeferredRegister<Item>` or old property constructors | use `DeferredRegister.createItems(MOD_ID)` and `DeferredItem<Item>` helpers |
| Item resources | older tutorials may only use `models/item/*.json` | 1.21.11 client items also use `assets/<modid>/items/*.json` |
