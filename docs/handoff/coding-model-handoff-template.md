# Coding Model Handoff Template

Use this file when asking another model to implement code for this project.

## Required Prompt Skeleton

```text
You are implementing code in /Users/awang-lu/Projects/MC-Projects.

Read these files first:
1. README.md
2. docs/project-brief.md
3. docs/decisions/0001-use-neoforge-1.21.11.md
4. docs/design/rpgcore-phase-1-leveling.md
5. docs/project-journal.md

Do not start coding until you have summarized:
- the selected Minecraft / NeoForge / Java versions
- the exact phase objective
- the non-goals
- the acceptance criteria

Your task is:
<paste the specific implementation step here>

Constraints:
- This is a NeoForge Mod project, not Paper, Spigot, Bukkit, Purpur, Fabric, or old Forge.
- Use Minecraft 1.21.11 and NeoForge 26.1 docs.
- Use Java 25.
- Keep code scoped to the requested step.
- Do not add职业, 技能, custom UI, custom mobs, items, config files, databases, or unrelated systems.
- Run the requested verification commands and report exact results.

When finished, report:
- files changed
- commands run
- verification results
- any blockers or uncertain API points
```

## Review Checklist For Returned Code

Before accepting code from another model, check:

- Did it create `rpgcore/` instead of dumping source files in the repo root?
- Did it use NeoForge, not another loader?
- Did it keep the implementation inside phase 1 scope?
- Did it avoid static-only player data storage?
- Did it implement persistence?
- Did it implement death-copy or otherwise preserve data after player death?
- Did it include `/rpg level`?
- Did it include operator-only `/rpg addxp <amount>`?
- Did it run `./gradlew build`?
- Did it test or at least prepare `runClient` and `runServer`?

## If The Model Is Unsure

Tell the model to stop and ask rather than guessing if it is unsure about:

- NeoForge 1.21.11 event names
- Data Attachment serialization APIs
- Player death clone behavior
- Command registration APIs
- Dedicated server setup

## Known API Changes (Minecraft 1.21.5+ / NeoForge 26.1)

The following APIs differ from what older NeoForge/Minecraft tutorials describe. Coding models must use the new APIs:

| Concern | Old API (pre-1.21.5) | New API (1.21.5+ / 1.21.11) |
|---|---|---|
| Permission check | `source.hasPermission(2)` | `source.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS))` |
| Hostile mob marker | `net.minecraft.world.entity.Enemy` | `net.minecraft.world.entity.monster.Enemy` |
| JUnit launcher (Gradle 9) | Implicit | Add `testRuntimeOnly "org.junit.platform:junit-platform-launcher"` |
| Test Minecraft deps | N/A | Unit tests using Minecraft classes need NeoForge on test classpath; prefer pure-Java tests without Minecraft deps |
