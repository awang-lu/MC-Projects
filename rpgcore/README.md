# RPGCore

`RPGCore` is the first NeoForge mod in this Minecraft RPG mod server project.

## Current Features

- Persistent RPG player data with `level`, `xp`, `totalXp`, and `rpgClass`.
- XP rewards for defeating hostile non-player living entities.
- RPG leveling with `requiredXp = 100 * currentLevel`.
- Two playable classes: Swordsman and Mage.
- Class-based derived attributes: Strength, Intelligence, Vitality, Max Health, Physical Attack, Magic Attack.
- Starter class weapons: Apprentice Sword and Apprentice Staff.
- RPG max health applied to real player max health.
- RPG damage bonus applied when attacking non-player living targets with the correct class weapon.
- Commands:
  - `/rpg level`
  - `/rpg addxp <amount>` for game masters
  - `/rpg class`
  - `/rpg class choose swordsman`
  - `/rpg class choose mage`
  - `/rpg stats`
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
3. `../docs/project-journal.md`
4. `../docs/design/rpgcore-phase-2-classes-attributes.md`
5. `../docs/design/rpgcore-phase-3-combat-weapons.md`
6. `../docs/handoff/coding-model-handoff-template.md`
