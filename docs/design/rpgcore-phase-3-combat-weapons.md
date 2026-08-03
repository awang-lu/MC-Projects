# RPGCore Phase 3 Combat And Starter Weapons Design

Date: 2026-07-28

## Objective

Phase 3 makes the Phase 2 attributes affect real gameplay:

```text
Player has a class and level
-> class and level calculate RPG attributes
-> maxHealth affects the real player max health attribute
-> correct class weapon applies RPG attack bonus
-> /rpg stats and /rpg weapon help the player understand the result
```

This phase should create the first playable class difference without adding a large skill system yet.

## Player-Facing Features

Phase 3 adds two starter weapons:

```text
Apprentice Sword
  ID: rpgcore:apprentice_sword
  Intended class: Swordsman
  Weapon type: sword
  Gameplay role: melee physical weapon

Apprentice Staff
  ID: rpgcore:apprentice_staff
  Intended class: Mage
  Weapon type: staff
  Gameplay role: melee-range magic focus for now
```

Players get their class weapon through commands during this early phase:

```text
/rpg weapon
/rpg weapon give
```

`/rpg weapon` explains the current class weapon. `/rpg weapon give` gives the matching starter weapon if the player has selected a class.

## Health Application

Phase 2 already calculates:

```text
maxHealth = 20 + vitality * 2
```

Phase 3 applies this as the player's real `minecraft:max_health`.

Implementation rule:

```text
modifierAmount = max(20, calculatedMaxHealth) - 20
```

Use a transient attribute modifier with stable ID:

```text
rpgcore:rpg_max_health
```

Expected level 1 values:

```text
None:
  max health = 20

Swordsman:
  vitality = 4
  max health = 28

Mage:
  vitality = 2
  max health = 24
```

Re-apply max health when:

- the player logs in
- the player respawns
- the player changes class
- the player gains a level

Do not store `maxHealth` in `PlayerRpgData`; keep it derived from class and level.

## Damage Application

Phase 2 already calculates:

```text
physicalAttack = strength * 0.5
magicAttack = intelligence * 0.5
```

Phase 3 applies an additive RPG bonus to damage when the player attacks a non-player living target with the correct class weapon.

Rules:

```text
Swordsman + Apprentice Sword:
  damageBonus = physicalAttack

Mage + Apprentice Staff:
  damageBonus = magicAttack

No class:
  damageBonus = 0

Wrong class weapon:
  damageBonus = 0

Player target:
  damageBonus = 0 in Phase 3
```

Use `LivingDamageEvent.Pre` so the event can read the current post-reduction damage and call `setNewDamage`.

Phase 3 intentionally keeps magic as an RPG damage bonus applied through the normal Minecraft damage pipeline. It does not add custom magic damage types, projectiles, spell casting, particles, mana, or cooldowns yet.

## Stats And Commands

Update `/rpg stats` to show whether the held weapon matches the selected class:

```text
Held Weapon: Apprentice Sword
Correct Weapon: yes
```

If the player has no class:

```text
Held Weapon: None
Correct Weapon: no
```

Add:

```text
/rpg weapon
/rpg weapon give
```

Behavior:

- `/rpg weapon` shows the expected starter weapon for the player's class.
- `/rpg weapon give` gives `Apprentice Sword` to Swordsman players.
- `/rpg weapon give` gives `Apprentice Staff` to Mage players.
- `/rpg weapon give` fails for `none` class.

## Technical References

Official NeoForge references used for this design:

- https://docs.neoforged.net/docs/1.21.11/items/
- https://docs.neoforged.net/docs/1.21.11/items/tools/
- https://docs.neoforged.net/docs/1.21.11/resources/client/models/items/
- https://docs.neoforged.net/docs/1.21.11/entities/livingentity/
- https://docs.neoforged.net/docs/1.21.11/entities/attributes/

Local NeoForge source checked:

- `LivingDamageEvent.Pre#getNewDamage()`
- `LivingDamageEvent.Pre#setNewDamage(float)`
- `AttributeInstance#addOrUpdateTransientModifier(AttributeModifier)`
- `AttributeInstance#removeModifier(Identifier)`

## Non Goals

Phase 3 does not add:

- spells
- mana
- projectiles
- custom damage types
- weapon restrictions that prevent vanilla item use
- equipment slots
- custom armor
- random item affixes
- recipes
- loot tables
- custom mobs
- boss fights
- dungeons
- custom UI screens
- networking packets
- config files
- databases
- production server packaging

## Acceptance Criteria

Phase 3 is complete only when:

1. `./gradlew test --rerun-tasks` succeeds.
2. `./gradlew clean build` succeeds.
3. `rpgcore:apprentice_sword` is registered.
4. `rpgcore:apprentice_staff` is registered.
5. Both items have translations and render without missing-model placeholders.
6. `/rpg weapon` works for players with no class, Swordsman, and Mage.
7. `/rpg weapon give` gives the correct starter weapon for Swordsman and Mage.
8. `/rpg weapon give` fails clearly for players with no class.
9. Swordsman level 1 has real max health 28.
10. Mage level 1 has real max health 24.
11. Leveling up updates real max health.
12. Swordsman with Apprentice Sword gains `physicalAttack` bonus when damaging a non-player living target.
13. Mage with Apprentice Staff gains `magicAttack` bonus when damaging a non-player living target.
14. Wrong class weapon gives no RPG damage bonus.
15. Player-vs-player attacks get no RPG damage bonus in Phase 3.
16. Existing Phase 1 and Phase 2 commands still work.
17. Class and level still persist after leaving/rejoining and survive death.

## Next Phase

Phase 4 has now been selected as the first Mage active skill and mana system:

```text
Mage + Apprentice Staff
-> right click
-> arcane_bolt
-> mana cost and cooldown
-> simple hostile target damage
```

The detailed design is in `docs/design/rpgcore-phase-4-active-skills-mana.md`, and the coding-agent plan is in `docs/plans/phase-4-active-skills-mana-implementation-plan.md`.
