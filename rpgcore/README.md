# RPGCore

`RPGCore` is the first NeoForge mod in this Minecraft RPG mod server project.

## Current Features

- Persistent RPG player data with `level`, `xp`, `totalXp`, and `rpgClass`.
- XP rewards for defeating hostile non-player living entities.
- RPG leveling with `requiredXp = 100 * currentLevel`.
- Two playable classes: 剑士 and 魔法师.
- Class-based derived attributes: 力量, 智力, 体力, 最大生命值, 物理攻击, 魔法攻击.
- Starter class weapons: 学徒之剑 and 学徒法杖.
- RPG max health applied to real player max health.
- RPG damage bonus applied when attacking non-player living targets with the correct class weapon.
- Player-facing in-game text is Chinese by default.
- Mage-only persistent mana derived from Intelligence: maxMana = 20 + intelligence * 5.
- Mana regenerates 1 point per 20 server ticks; only Mages regenerate.
- Active skill: 奥术飞弹 (`arcane_bolt`) cast by right-clicking the Apprentice Staff.
- 奥术飞弹 costs 20 mana, has 40-tick cooldown, targets the nearest visible hostile enemy within 12 blocks in a 15-degree cone.
- Skill submits 4.0 base damage; existing CombatEvents appends magicAttack once.
- Commands:
  - `/rpg level`
  - `/rpg addxp <amount>` for game masters
  - `/rpg class`
  - `/rpg class choose swordsman`
  - `/rpg class choose mage`
  - `/rpg stats`
  - `/rpg mana`
  - `/rpg weapon`
  - `/rpg weapon give`

## Development

```bash
./gradlew test --rerun-tasks
./gradlew clean build
./gradlew runClient
./gradlew runServer
```

The project is developed with JDK 25 and targets Java 21 bytecode, matching the Java runtime shipped to Minecraft players for this version line.

## Documentation

Read the repository-level documentation first:

1. `../README.md`
2. `../docs/project-brief.md`
3. `../docs/decisions/0002-use-chinese-player-facing-text.md`
4. `../docs/project-journal.md`
5. `../docs/design/rpgcore-phase-2-classes-attributes.md`
6. `../docs/design/rpgcore-phase-3-combat-weapons.md`
7. `../docs/design/rpgcore-phase-4-active-skills-mana.md`
8. `../docs/plans/phase-4-active-skills-mana-implementation-plan.md`
9. `../docs/handoff/phase-4-coding-agent-prompt.md`
10. `../docs/handoff/coding-model-handoff-template.md`
