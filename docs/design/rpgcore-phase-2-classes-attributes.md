# RPGCore Phase 2 Classes And Attributes Design

Date: 2026-07-28

## Objective

Phase 2 adds the first RPG identity layer on top of Phase 1 leveling:

```text
Player chooses a class
-> class determines RPG attribute growth
-> /rpg stats shows class, level, XP, and derived attributes
```

This phase should make leveling meaningful without changing real Minecraft combat yet.

## Classes

Phase 2 supports exactly two playable classes:

```text
Swordsman
  ID: swordsman
  Main attribute: Strength
  Secondary attribute: Vitality
  Intended weapon later: sword
  Fantasy: close-range physical fighter with higher health

Mage
  ID: mage
  Main attribute: Intelligence
  Secondary attribute: Vitality
  Intended weapon later: staff or orb
  Fantasy: magic damage dealer with lower health
```

Players may also have no selected class:

```text
None
  ID: none
  Used before the player chooses a class
```

## Attributes

Phase 2 stores only the selected class. It does not store every calculated attribute.

Calculated base attributes:

```text
strength
intelligence
vitality
```

Derived display stats:

```text
maxHealth
physicalAttack
magicAttack
```

Initial formulas:

```text
Swordsman:
  strength = 5 + (level - 1) * 3
  intelligence = 0
  vitality = 4 + (level - 1) * 2

Mage:
  strength = 0
  intelligence = 5 + (level - 1) * 3
  vitality = 2 + (level - 1) * 1

None:
  strength = 0
  intelligence = 0
  vitality = 0
```

Derived formulas:

```text
maxHealth = 20 + vitality * 2
physicalAttack = strength * 0.5
magicAttack = intelligence * 0.5
```

These numbers are intentionally simple. They are not final balance.

## Player Data

Extend `PlayerRpgData` from:

```text
level
xp
totalXp
```

to:

```text
level
xp
totalXp
rpgClass
```

`rpgClass` should serialize as a stable lowercase string ID:

```text
none
swordsman
mage
```

Old saves from Phase 1 must still load. Missing `rpgClass` should default to `none`.

## Commands

Add:

```text
/rpg class
/rpg class choose swordsman
/rpg class choose mage
/rpg stats
```

Behavior:

- `/rpg class` shows the current selected class.
- `/rpg class choose swordsman` selects Swordsman if the player has no class.
- `/rpg class choose mage` selects Mage if the player has no class.
- Phase 2 does not allow class changing after selection.
- `/rpg stats` shows level, XP, class, base attributes, and derived stats.

## Non Goals

Phase 2 does not add:

- real combat damage changes
- weapon restrictions
- custom swords, staffs, or orbs
- custom UI screens
- skills or spells
- mana
- defense or resistance
- class reset commands
- config files
- databases
- networking packets

Weapon and real combat logic are reserved for Phase 3.

## Acceptance Criteria

Phase 2 is complete only when:

1. `./gradlew test --rerun-tasks` succeeds.
2. `./gradlew clean build` succeeds.
3. Old Phase 1 data without `rpgClass` defaults to `none`.
4. A new player has class `none`.
5. `/rpg class` displays the current class.
6. `/rpg class choose swordsman` selects Swordsman.
7. `/rpg class choose mage` selects Mage.
8. A player cannot change class after choosing one.
9. `/rpg stats` displays class, level, XP, strength, intelligence, vitality, max health, physical attack, and magic attack.
10. Level changes update displayed attributes through formulas.
11. Existing Phase 1 commands still work.
12. RPG data still persists after leaving/rejoining and survives death.

## Next Phase

Phase 3 should make attributes matter in combat and introduce class weapons:

```text
Strength affects physical damage
Intelligence affects magic damage
Swordsman uses swords
Mage uses staff or orb
```
