# RPGCore Phase 2 Classes And Attributes Implementation Plan

> **For agentic workers:** Implement this plan task-by-task. Stop after each task and report files changed, commands run, verification output, and blockers. Do not skip tests. Do not add unplanned systems.

**Goal:** Add two RPG classes, persistent class selection, calculated attributes, and `/rpg stats` to the existing NeoForge `RPGCore` mod.

**Architecture:** Extend the existing player data attachment with one stable class ID, calculate attributes from `level` and class in pure Java services, and expose the result through new `/rpg class` and `/rpg stats` commands. Keep Phase 2 display-only: do not change Minecraft combat or add weapons yet.

**Tech Stack:** Minecraft 1.21.11, NeoForge 26.1, ModDevGradle, development JDK 25, Java target 21, JUnit 5, Brigadier commands, NeoForge Data Attachments.

---

## Required Context

Work in:

```text
/Users/awang-lu/Projects/MC-Projects
```

Read these files first:

1. `README.md`
2. `docs/project-brief.md`
3. `docs/project-journal.md`
4. `docs/design/rpgcore-phase-1-leveling.md`
5. `docs/design/rpgcore-phase-2-classes-attributes.md`
6. `docs/plans/phase-1-implementation-plan.md`
7. `docs/handoff/coding-model-handoff-template.md`
8. `rpgcore/src/main/java/com/awang/rpgcore/data/PlayerRpgData.java`
9. `rpgcore/src/main/java/com/awang/rpgcore/data/ModAttachments.java`
10. `rpgcore/src/main/java/com/awang/rpgcore/command/RpgCommands.java`
11. `rpgcore/src/main/java/com/awang/rpgcore/leveling/LevelingService.java`

Before coding, summarize:

- current Minecraft / NeoForge / Java versions
- Phase 2 objective
- Phase 2 non-goals
- the exact task you are starting

## Scope Rules

Do not add:

- real combat damage changes
- custom items
- sword/staff/orb registration
- weapon restrictions
- skills, spells, or mana
- defense or resistance
- custom UI screens
- config files
- databases
- networking packets
- modpack or server-pack packaging

Phase 2 is class selection and attribute display only.

## Target File Structure

Expected files after Phase 2:

```text
rpgcore/src/main/java/com/awang/rpgcore/
  command/
    RpgCommands.java
  data/
    ModAttachments.java
    PlayerRpgData.java
  profession/
    RpgClass.java
  attributes/
    RpgAttributes.java
    AttributeService.java

rpgcore/src/test/java/com/awang/rpgcore/
  data/
    PlayerRpgDataTest.java
  profession/
    RpgClassTest.java
  attributes/
    AttributeServiceTest.java
```

Use package `profession`, not `class`, because `class` is a Java keyword.

## Task 1: Preflight Cleanup And Documentation Consistency

**Files:**

- Modify: `README.md`
- Modify: `rpgcore/src/main/templates/META-INF/neoforge.mods.toml`
- Modify: `rpgcore/src/main/resources/assets/rpgcore/lang/en_us.json`

- [ ] **Step 1: Update root README Java wording**

In `README.md`, replace:

```text
- Java: JDK 25
```

with:

```text
- Development JDK: 25
- Java bytecode target: 21
```

- [ ] **Step 2: Replace template mod description**

In `rpgcore/src/main/templates/META-INF/neoforge.mods.toml`, replace:

```toml
description='''
Example mod description.
'''
```

with:

```toml
description='''
RPGCore adds server-side RPG progression systems for a custom Minecraft RPG mod server.
'''
```

- [ ] **Step 3: Clean template language keys**

Replace `rpgcore/src/main/resources/assets/rpgcore/lang/en_us.json` with:

```json
{
  "rpgcore.mod.name": "RPGCore"
}
```

Do not add class or stats text here in Phase 2, because commands use `Component.literal`.

- [ ] **Step 4: Verify cleanup build**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew build
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 5: Commit cleanup**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add README.md rpgcore/src/main/templates/META-INF/neoforge.mods.toml rpgcore/src/main/resources/assets/rpgcore/lang/en_us.json
git commit -m "chore: clean RPGCore template metadata"
```

Expected: commit succeeds.

## Task 2: Add RPG Class Enum

**Files:**

- Create: `rpgcore/src/main/java/com/awang/rpgcore/profession/RpgClass.java`
- Create: `rpgcore/src/test/java/com/awang/rpgcore/profession/RpgClassTest.java`

- [ ] **Step 1: Write failing tests**

Create `rpgcore/src/test/java/com/awang/rpgcore/profession/RpgClassTest.java`:

```java
package com.awang.rpgcore.profession;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RpgClassTest {
    @Test
    void idsAreStableLowercaseStrings() {
        assertEquals("none", RpgClass.NONE.id());
        assertEquals("swordsman", RpgClass.SWORDSMAN.id());
        assertEquals("mage", RpgClass.MAGE.id());
    }

    @Test
    void displayNamesArePlayerReadable() {
        assertEquals("None", RpgClass.NONE.displayName());
        assertEquals("Swordsman", RpgClass.SWORDSMAN.displayName());
        assertEquals("Mage", RpgClass.MAGE.displayName());
    }

    @Test
    void fromIdFindsKnownClassesAndFallsBackToNone() {
        assertEquals(RpgClass.SWORDSMAN, RpgClass.fromId("swordsman"));
        assertEquals(RpgClass.MAGE, RpgClass.fromId("mage"));
        assertEquals(RpgClass.NONE, RpgClass.fromId("missing"));
        assertEquals(RpgClass.NONE, RpgClass.fromId(""));
        assertEquals(RpgClass.NONE, RpgClass.fromId(null));
    }

    @Test
    void onlySwordsmanAndMageArePlayable() {
        assertFalse(RpgClass.NONE.isPlayable());
        assertTrue(RpgClass.SWORDSMAN.isPlayable());
        assertTrue(RpgClass.MAGE.isPlayable());
    }
}
```

- [ ] **Step 2: Run failing test**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --tests com.awang.rpgcore.profession.RpgClassTest
```

Expected: FAIL because `RpgClass` does not exist.

- [ ] **Step 3: Implement enum**

Create `rpgcore/src/main/java/com/awang/rpgcore/profession/RpgClass.java`:

```java
package com.awang.rpgcore.profession;

import java.util.Arrays;

public enum RpgClass {
    NONE("none", "None", false),
    SWORDSMAN("swordsman", "Swordsman", true),
    MAGE("mage", "Mage", true);

    private final String id;
    private final String displayName;
    private final boolean playable;

    RpgClass(String id, String displayName, boolean playable) {
        this.id = id;
        this.displayName = displayName;
        this.playable = playable;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public boolean isPlayable() {
        return playable;
    }

    public static RpgClass fromId(String id) {
        if (id == null) {
            return NONE;
        }

        return Arrays.stream(values())
                .filter(rpgClass -> rpgClass.id.equals(id))
                .findFirst()
                .orElse(NONE);
    }
}
```

- [ ] **Step 4: Verify**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --tests com.awang.rpgcore.profession.RpgClassTest
```

Expected: PASS.

- [ ] **Step 5: Commit**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore/src/main/java/com/awang/rpgcore/profession/RpgClass.java rpgcore/src/test/java/com/awang/rpgcore/profession/RpgClassTest.java
git commit -m "feat: add RPG class model"
```

Expected: commit succeeds.

## Task 3: Persist Selected Class In Player Data

**Files:**

- Modify: `rpgcore/src/main/java/com/awang/rpgcore/data/PlayerRpgData.java`
- Modify: `rpgcore/src/main/java/com/awang/rpgcore/data/ModAttachments.java`
- Modify: `rpgcore/src/test/java/com/awang/rpgcore/data/PlayerRpgDataTest.java`

- [ ] **Step 1: Extend data tests**

Add this import to `PlayerRpgDataTest.java`:

```java
import com.awang.rpgcore.profession.RpgClass;
```

Add these tests:

```java
@Test
void newDataStartsWithoutSelectedClass() {
    PlayerRpgData data = new PlayerRpgData();

    assertEquals(RpgClass.NONE, data.rpgClass());
}

@Test
void constructorStoresSelectedClass() {
    PlayerRpgData data = new PlayerRpgData(3, 50, 350, RpgClass.MAGE);

    assertEquals(3, data.level());
    assertEquals(50, data.xp());
    assertEquals(350, data.totalXp());
    assertEquals(RpgClass.MAGE, data.rpgClass());
}

@Test
void nullClassFallsBackToNone() {
    PlayerRpgData data = new PlayerRpgData(2, 10, 110, null);

    assertEquals(RpgClass.NONE, data.rpgClass());
}

@Test
void setterStoresSelectedClassAndRejectsNull() {
    PlayerRpgData data = new PlayerRpgData();

    data.setRpgClass(RpgClass.SWORDSMAN);
    assertEquals(RpgClass.SWORDSMAN, data.rpgClass());

    data.setRpgClass(null);
    assertEquals(RpgClass.NONE, data.rpgClass());
}
```

Update `copyReturnsIndependentDataWithSameValues` to verify the class is copied independently:

```java
PlayerRpgData original = new PlayerRpgData(4, 50, 650, RpgClass.SWORDSMAN);
PlayerRpgData copy = original.copy();

copy.setLevel(8);
copy.setXp(20);
copy.setTotalXp(1200);
copy.setRpgClass(RpgClass.MAGE);

assertEquals(4, original.level());
assertEquals(50, original.xp());
assertEquals(650, original.totalXp());
assertEquals(RpgClass.SWORDSMAN, original.rpgClass());
assertEquals(8, copy.level());
assertEquals(20, copy.xp());
assertEquals(1200, copy.totalXp());
assertEquals(RpgClass.MAGE, copy.rpgClass());
```

- [ ] **Step 2: Run failing data tests**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --tests com.awang.rpgcore.data.PlayerRpgDataTest
```

Expected: FAIL because `PlayerRpgData` does not have class fields yet.

- [ ] **Step 3: Update PlayerRpgData**

Replace `rpgcore/src/main/java/com/awang/rpgcore/data/PlayerRpgData.java` with:

```java
package com.awang.rpgcore.data;

import com.awang.rpgcore.profession.RpgClass;

public class PlayerRpgData {
    private int level;
    private int xp;
    private int totalXp;
    private RpgClass rpgClass;

    public PlayerRpgData() {
        this(1, 0, 0, RpgClass.NONE);
    }

    public PlayerRpgData(int level, int xp, int totalXp) {
        this(level, xp, totalXp, RpgClass.NONE);
    }

    public PlayerRpgData(int level, int xp, int totalXp, RpgClass rpgClass) {
        setLevel(level);
        setXp(xp);
        setTotalXp(totalXp);
        setRpgClass(rpgClass);
    }

    public int level() {
        return level;
    }

    public int xp() {
        return xp;
    }

    public int totalXp() {
        return totalXp;
    }

    public RpgClass rpgClass() {
        return rpgClass;
    }

    public void setLevel(int level) {
        this.level = Math.max(1, level);
    }

    public void setXp(int xp) {
        this.xp = Math.max(0, xp);
    }

    public void setTotalXp(int totalXp) {
        this.totalXp = Math.max(0, totalXp);
    }

    public void setRpgClass(RpgClass rpgClass) {
        this.rpgClass = rpgClass == null ? RpgClass.NONE : rpgClass;
    }

    public PlayerRpgData copy() {
        return new PlayerRpgData(level, xp, totalXp, rpgClass);
    }
}
```

- [ ] **Step 4: Update Data Attachment codec**

In `rpgcore/src/main/java/com/awang/rpgcore/data/ModAttachments.java`, add:

```java
import com.awang.rpgcore.profession.RpgClass;
```

Replace the codec with:

```java
private static final MapCodec<PlayerRpgData> PLAYER_RPG_DATA_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.INT.optionalFieldOf("level", 1).forGetter(PlayerRpgData::level),
        Codec.INT.optionalFieldOf("xp", 0).forGetter(PlayerRpgData::xp),
        Codec.INT.optionalFieldOf("totalXp", 0).forGetter(PlayerRpgData::totalXp),
        Codec.STRING.optionalFieldOf("rpgClass", RpgClass.NONE.id()).forGetter(data -> data.rpgClass().id())
).apply(instance, (level, xp, totalXp, rpgClassId) ->
        new PlayerRpgData(level, xp, totalXp, RpgClass.fromId(rpgClassId))));
```

This keeps Phase 1 saves compatible because missing `rpgClass` defaults to `none`.

- [ ] **Step 5: Verify data tests**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --tests com.awang.rpgcore.data.PlayerRpgDataTest
```

Expected: PASS.

- [ ] **Step 6: Commit**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore/src/main/java/com/awang/rpgcore/data/PlayerRpgData.java rpgcore/src/main/java/com/awang/rpgcore/data/ModAttachments.java rpgcore/src/test/java/com/awang/rpgcore/data/PlayerRpgDataTest.java
git commit -m "feat: persist selected RPG class"
```

Expected: commit succeeds.

## Task 4: Add Attribute Calculation Service

**Files:**

- Create: `rpgcore/src/main/java/com/awang/rpgcore/attributes/RpgAttributes.java`
- Create: `rpgcore/src/main/java/com/awang/rpgcore/attributes/AttributeService.java`
- Create: `rpgcore/src/test/java/com/awang/rpgcore/attributes/AttributeServiceTest.java`

- [ ] **Step 1: Write failing tests**

Create `rpgcore/src/test/java/com/awang/rpgcore/attributes/AttributeServiceTest.java`:

```java
package com.awang.rpgcore.attributes;

import com.awang.rpgcore.profession.RpgClass;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AttributeServiceTest {
    @Test
    void noneClassHasOnlyVanillaBaseHealth() {
        RpgAttributes attributes = AttributeService.calculate(RpgClass.NONE, 1);

        assertEquals(0, attributes.strength());
        assertEquals(0, attributes.intelligence());
        assertEquals(0, attributes.vitality());
        assertEquals(20.0, attributes.maxHealth());
        assertEquals(0.0, attributes.physicalAttack());
        assertEquals(0.0, attributes.magicAttack());
    }

    @Test
    void swordsmanLevelOneHasStrengthAndVitality() {
        RpgAttributes attributes = AttributeService.calculate(RpgClass.SWORDSMAN, 1);

        assertEquals(5, attributes.strength());
        assertEquals(0, attributes.intelligence());
        assertEquals(4, attributes.vitality());
        assertEquals(28.0, attributes.maxHealth());
        assertEquals(2.5, attributes.physicalAttack());
        assertEquals(0.0, attributes.magicAttack());
    }

    @Test
    void swordsmanScalesWithLevel() {
        RpgAttributes attributes = AttributeService.calculate(RpgClass.SWORDSMAN, 3);

        assertEquals(11, attributes.strength());
        assertEquals(0, attributes.intelligence());
        assertEquals(8, attributes.vitality());
        assertEquals(36.0, attributes.maxHealth());
        assertEquals(5.5, attributes.physicalAttack());
        assertEquals(0.0, attributes.magicAttack());
    }

    @Test
    void mageLevelOneHasIntelligenceAndLowerVitality() {
        RpgAttributes attributes = AttributeService.calculate(RpgClass.MAGE, 1);

        assertEquals(0, attributes.strength());
        assertEquals(5, attributes.intelligence());
        assertEquals(2, attributes.vitality());
        assertEquals(24.0, attributes.maxHealth());
        assertEquals(0.0, attributes.physicalAttack());
        assertEquals(2.5, attributes.magicAttack());
    }

    @Test
    void mageScalesWithLevel() {
        RpgAttributes attributes = AttributeService.calculate(RpgClass.MAGE, 3);

        assertEquals(0, attributes.strength());
        assertEquals(11, attributes.intelligence());
        assertEquals(4, attributes.vitality());
        assertEquals(28.0, attributes.maxHealth());
        assertEquals(0.0, attributes.physicalAttack());
        assertEquals(5.5, attributes.magicAttack());
    }

    @Test
    void levelBelowOneIsClampedToOne() {
        RpgAttributes attributes = AttributeService.calculate(RpgClass.SWORDSMAN, -5);

        assertEquals(5, attributes.strength());
        assertEquals(4, attributes.vitality());
    }
}
```

- [ ] **Step 2: Run failing tests**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --tests com.awang.rpgcore.attributes.AttributeServiceTest
```

Expected: FAIL because `AttributeService` and `RpgAttributes` do not exist.

- [ ] **Step 3: Create RpgAttributes record**

Create `rpgcore/src/main/java/com/awang/rpgcore/attributes/RpgAttributes.java`:

```java
package com.awang.rpgcore.attributes;

public record RpgAttributes(
        int strength,
        int intelligence,
        int vitality,
        double maxHealth,
        double physicalAttack,
        double magicAttack
) {
}
```

- [ ] **Step 4: Create AttributeService**

Create `rpgcore/src/main/java/com/awang/rpgcore/attributes/AttributeService.java`:

```java
package com.awang.rpgcore.attributes;

import com.awang.rpgcore.profession.RpgClass;

public final class AttributeService {
    private AttributeService() {
    }

    public static RpgAttributes calculate(RpgClass rpgClass, int level) {
        int safeLevel = Math.max(1, level);
        RpgClass safeClass = rpgClass == null ? RpgClass.NONE : rpgClass;

        int strength = switch (safeClass) {
            case SWORDSMAN -> 5 + (safeLevel - 1) * 3;
            case MAGE, NONE -> 0;
        };

        int intelligence = switch (safeClass) {
            case MAGE -> 5 + (safeLevel - 1) * 3;
            case SWORDSMAN, NONE -> 0;
        };

        int vitality = switch (safeClass) {
            case SWORDSMAN -> 4 + (safeLevel - 1) * 2;
            case MAGE -> 2 + (safeLevel - 1);
            case NONE -> 0;
        };

        double maxHealth = 20.0 + vitality * 2.0;
        double physicalAttack = strength * 0.5;
        double magicAttack = intelligence * 0.5;

        return new RpgAttributes(strength, intelligence, vitality, maxHealth, physicalAttack, magicAttack);
    }
}
```

- [ ] **Step 5: Verify attributes**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --tests com.awang.rpgcore.attributes.AttributeServiceTest
```

Expected: PASS.

- [ ] **Step 6: Commit**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore/src/main/java/com/awang/rpgcore/attributes rpgcore/src/test/java/com/awang/rpgcore/attributes
git commit -m "feat: add RPG attribute calculations"
```

Expected: commit succeeds.

## Task 5: Add Class And Stats Commands

**Files:**

- Modify: `rpgcore/src/main/java/com/awang/rpgcore/command/RpgCommands.java`

- [ ] **Step 1: Update imports**

Add these imports to `RpgCommands.java`:

```java
import com.awang.rpgcore.attributes.AttributeService;
import com.awang.rpgcore.attributes.RpgAttributes;
import com.awang.rpgcore.profession.RpgClass;
```

- [ ] **Step 2: Extend command tree**

Replace the body of `register(RegisterCommandsEvent event)` with:

```java
event.getDispatcher().register(Commands.literal("rpg")
        .then(Commands.literal("level")
                .executes(context -> showLevel(context.getSource())))
        .then(Commands.literal("stats")
                .executes(context -> showStats(context.getSource())))
        .then(Commands.literal("class")
                .executes(context -> showClass(context.getSource()))
                .then(Commands.literal("choose")
                        .then(Commands.literal("swordsman")
                                .executes(context -> chooseClass(context.getSource(), RpgClass.SWORDSMAN)))
                        .then(Commands.literal("mage")
                                .executes(context -> chooseClass(context.getSource(), RpgClass.MAGE)))))
        .then(Commands.literal("addxp")
                .requires(source -> source.permissions()
                        .hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS)))
                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                        .executes(context -> addXp(
                                context.getSource(),
                                IntegerArgumentType.getInteger(context, "amount")
                        )))));
```

- [ ] **Step 3: Add helper methods**

Add these methods inside `RpgCommands`:

```java
private static int showStats(CommandSourceStack source) throws CommandSyntaxException {
    ServerPlayer player = source.getPlayerOrException();
    PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
    RpgAttributes attributes = AttributeService.calculate(data.rpgClass(), data.level());
    int requiredXp = LevelingService.requiredXpForLevel(data.level());

    source.sendSuccess(() -> Component.literal(
            "Class: " + data.rpgClass().displayName()
                    + " | Level: " + data.level()
                    + " | XP: " + data.xp() + "/" + requiredXp
                    + " | STR: " + attributes.strength()
                    + " | INT: " + attributes.intelligence()
                    + " | VIT: " + attributes.vitality()
                    + " | Max Health: " + formatStat(attributes.maxHealth())
                    + " | Physical Attack: " + formatStat(attributes.physicalAttack())
                    + " | Magic Attack: " + formatStat(attributes.magicAttack())
    ), false);

    return data.level();
}

private static int showClass(CommandSourceStack source) throws CommandSyntaxException {
    ServerPlayer player = source.getPlayerOrException();
    PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);

    if (data.rpgClass() == RpgClass.NONE) {
        source.sendSuccess(() -> Component.literal(
                "Class: None | Choose with /rpg class choose swordsman or /rpg class choose mage"
        ), false);
    } else {
        source.sendSuccess(() -> Component.literal("Class: " + data.rpgClass().displayName()), false);
    }

    return data.rpgClass().ordinal();
}

private static int chooseClass(CommandSourceStack source, RpgClass rpgClass) throws CommandSyntaxException {
    ServerPlayer player = source.getPlayerOrException();
    PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);

    if (!rpgClass.isPlayable()) {
        source.sendFailure(Component.literal("Class is not playable: " + rpgClass.displayName()));
        return 0;
    }

    if (data.rpgClass() != RpgClass.NONE) {
        source.sendFailure(Component.literal(
                "Class already selected: " + data.rpgClass().displayName()
                        + ". Phase 2 does not support changing classes."
        ));
        return 0;
    }

    data.setRpgClass(rpgClass);
    source.sendSuccess(() -> Component.literal("Selected class: " + rpgClass.displayName()), true);
    return 1;
}

private static String formatStat(double value) {
    if (value == Math.rint(value)) {
        return Integer.toString((int) value);
    }

    return Double.toString(value);
}
```

- [ ] **Step 4: Build**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew build
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 5: Commit**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore/src/main/java/com/awang/rpgcore/command/RpgCommands.java
git commit -m "feat: add RPG class and stats commands"
```

Expected: commit succeeds.

## Task 6: Automated Verification

**Files:**

- Modify: no source files unless verification finds a bug

- [ ] **Step 1: Force tests to run**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --rerun-tasks
```

Expected: `BUILD SUCCESSFUL`.

Expected test count:

```text
PlayerRpgDataTest: 8 tests
RpgClassTest: 4 tests
AttributeServiceTest: 6 tests
LevelingServiceTest: 5 tests
Total: 23 tests
```

If the exact count differs because additional relevant tests were added, report the actual count. Do not remove tests to match this number.

- [ ] **Step 2: Clean build**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew clean build
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 3: Commit fixes if needed**

If verification required code changes:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore
git commit -m "fix: stabilize RPGCore phase 2 automation"
```

If no code changes were needed, do not create an empty commit.

## Task 7: Manual Client Verification

**Files:**

- Modify: no source files unless manual verification finds a bug

- [ ] **Step 1: Start client**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew runClient
```

Expected:

- Minecraft starts.
- RPGCore loads.
- No startup crash.

- [ ] **Step 2: Check default class**

In a cheats-enabled test world, run:

```text
/rpg class
```

Expected:

```text
Class: None | Choose with /rpg class choose swordsman or /rpg class choose mage
```

- [ ] **Step 3: Check default stats**

Run:

```text
/rpg stats
```

Expected includes:

```text
Class: None
Level: 1
XP: 0/100
STR: 0
INT: 0
VIT: 0
Max Health: 20
Physical Attack: 0
Magic Attack: 0
```

- [ ] **Step 4: Choose Swordsman**

Run:

```text
/rpg class choose swordsman
```

Expected:

```text
Selected class: Swordsman
```

Then run:

```text
/rpg stats
```

Expected includes:

```text
Class: Swordsman
Level: 1
STR: 5
INT: 0
VIT: 4
Max Health: 28
Physical Attack: 2.5
Magic Attack: 0
```

- [ ] **Step 5: Verify class cannot be changed**

Run:

```text
/rpg class choose mage
```

Expected failure message:

```text
Class already selected: Swordsman. Phase 2 does not support changing classes.
```

- [ ] **Step 6: Verify level affects stats**

Run:

```text
/rpg addxp 250
/rpg stats
```

Expected includes:

```text
Class: Swordsman
Level: 2
XP: 150/200
STR: 8
INT: 0
VIT: 6
Max Health: 32
Physical Attack: 4
Magic Attack: 0
```

- [ ] **Step 7: Verify persistence and death preservation**

Leave and rejoin the world, then run:

```text
/rpg class
/rpg stats
```

Expected: class and stats match before leaving.

Then run:

```text
/kill @s
```

Respawn and run:

```text
/rpg class
/rpg stats
```

Expected: class, level, XP, and stats are preserved.

## Task 8: Manual Mage Verification

**Files:**

- Modify: no source files unless manual verification finds a bug

- [ ] **Step 1: Use a fresh player state**

Use a new test world, a fresh player profile, or clear only the test world's player data after confirming it is disposable. Do not delete source code.

- [ ] **Step 2: Choose Mage**

Run:

```text
/rpg class choose mage
```

Expected:

```text
Selected class: Mage
```

- [ ] **Step 3: Verify Mage stats**

Run:

```text
/rpg stats
```

Expected includes:

```text
Class: Mage
Level: 1
STR: 0
INT: 5
VIT: 2
Max Health: 24
Physical Attack: 0
Magic Attack: 2.5
```

- [ ] **Step 4: Verify Mage level scaling**

Run:

```text
/rpg addxp 250
/rpg stats
```

Expected includes:

```text
Class: Mage
Level: 2
XP: 150/200
STR: 0
INT: 8
VIT: 3
Max Health: 26
Physical Attack: 0
Magic Attack: 4
```

## Task 9: Update Documentation After Implementation

**Files:**

- Modify: `README.md`
- Modify: `docs/project-journal.md`
- Modify: `docs/plans/README.md`

- [ ] **Step 1: Update README current status**

In `README.md`, add Phase 2 after the Phase 1 status line:

```text
- **Phase 2: 已完成** (2026-07-28) — 添加剑士/魔法师职业选择、属性计算和 `/rpg stats`
```

Add these files to the read-first list:

```text
docs/design/rpgcore-phase-2-classes-attributes.md
docs/plans/phase-2-classes-attributes-implementation-plan.md
```

- [ ] **Step 2: Append project journal entry**

Append to `docs/project-journal.md`:

```markdown
## 2026-07-28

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
```

- [ ] **Step 3: Update plans README**

In `docs/plans/README.md`, add:

```text
- `phase-2-classes-attributes-implementation-plan.md`: Add Swordsman/Mage class selection and RPG attribute display.
```

- [ ] **Step 4: Commit documentation updates**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add README.md docs/project-journal.md docs/plans/README.md
git commit -m "docs: record RPGCore phase 2 implementation"
```

Expected: commit succeeds.

## Final Acceptance Checklist

Phase 2 is complete only when all are true:

1. `./gradlew test --rerun-tasks` succeeds.
2. `./gradlew clean build` succeeds.
3. `/rpg level` still works.
4. `/rpg addxp <amount>` still works for operators.
5. `/rpg class` works for normal players.
6. `/rpg class choose swordsman` works for a player with class `none`.
7. `/rpg class choose mage` works for a player with class `none`.
8. A selected class cannot be changed in Phase 2.
9. `/rpg stats` displays level, XP, class, strength, intelligence, vitality, max health, physical attack, and magic attack.
10. Swordsman stats match `docs/design/rpgcore-phase-2-classes-attributes.md`.
11. Mage stats match `docs/design/rpgcore-phase-2-classes-attributes.md`.
12. Existing Phase 1 player data without `rpgClass` loads with `none`.
13. Class selection persists after leaving and rejoining.
14. Class selection survives player death.

## Common Mistakes To Avoid

- Do not create a package named `class`; use `profession`.
- Do not store calculated attributes in persistent data. Store only selected class and existing XP data.
- Do not make class changing possible in Phase 2.
- Do not add weapons yet.
- Do not change real damage yet.
- Do not add mana yet.
- Do not replace Phase 1 commands.
- Do not remove existing tests.
- Do not use `CommandSourceStack.hasPermission(int)`; this project uses the newer permission API already present in `RpgCommands`.
- Do not use `net.minecraft.world.entity.Enemy`; this project uses `net.minecraft.world.entity.monster.Enemy`.
