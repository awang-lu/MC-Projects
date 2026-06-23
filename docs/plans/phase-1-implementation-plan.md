# RPGCore Phase 1 Leveling Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the first NeoForge mod, `RPGCore`, with a server-side RPG XP and leveling loop for Minecraft 1.21.11.

**Architecture:** Use a generated NeoForge project in `rpgcore/`, then add a small set of focused classes: persistent player RPG data, pure leveling logic, command registration, and a kill-reward event handler. Keep game-facing code thin and put testable arithmetic in pure Java classes.

**Tech Stack:** Minecraft 1.21.11, NeoForge 26.1, Java 25, Gradle, JUnit 5, Brigadier commands, NeoForge Data Attachments, NeoForge game event bus.

---

## Required Context

Before coding, read these files:

1. `README.md`
2. `docs/project-brief.md`
3. `docs/decisions/0001-use-neoforge-1.21.11.md`
4. `docs/design/rpgcore-phase-1-leveling.md`
5. `docs/handoff/coding-model-handoff-template.md`
6. `docs/project-journal.md`

Official references to consult during implementation:

- NeoForged Getting Started: https://docs.neoforged.net/docs/gettingstarted/
- NeoForge Data Attachments: https://docs.neoforged.net/docs/datastorage/attachments
- NeoForge Events: https://docs.neoforged.net/docs/concepts/events
- NeoForge Mod Generator: https://neoforged.net/mod-generator/

## Scope Check

This plan covers one subsystem only: RPGCore phase 1 leveling.

Do not add:

- professions/classes
- skills
- custom items
- custom mobs or bosses
- custom UI
- config files
- databases
- networking packets
- modpack packaging
- production server deployment

## Target File Structure

Create the generated NeoForge project under `rpgcore/`.

Use this Java package:

```text
com.awang.rpgcore
```

Expected source files after implementation:

```text
rpgcore/
  build.gradle
  gradle.properties
  settings.gradle
  src/main/java/com/awang/rpgcore/
    RPGCore.java
    command/
      RpgCommands.java
    data/
      ModAttachments.java
      PlayerRpgData.java
    event/
      KillRewardEvents.java
    leveling/
      LevelingResult.java
      LevelingService.java
  src/main/resources/
    META-INF/neoforge.mods.toml
    pack.mcmeta
  src/test/java/com/awang/rpgcore/
    data/
      PlayerRpgDataTest.java
    leveling/
      LevelingServiceTest.java
```

File responsibilities:

- `RPGCore.java`: mod entry point; registers attachments and game event handlers.
- `ModAttachments.java`: NeoForge Data Attachment registration only.
- `PlayerRpgData.java`: persistent player RPG data and serialization codec.
- `LevelingResult.java`: immutable result object returned after adding XP.
- `LevelingService.java`: pure leveling arithmetic and feedback message text.
- `RpgCommands.java`: `/rpg level` and `/rpg addxp <amount>`.
- `KillRewardEvents.java`: hostile mob kill detection and XP reward.

## Task 1: Generate The NeoForge Project Skeleton

**Files:**

- Create: `rpgcore/`
- Modify: no existing source files
- Test: no test files yet

- [ ] **Step 1: Confirm Java 25 is active**

Run:

```bash
java -version
```

Expected: output includes version `25`.

If the active Java version is not 25, stop and install or select JDK 25 before continuing.

- [ ] **Step 2: Generate the NeoForge project**

Open https://neoforged.net/mod-generator/ and generate a project with these exact values:

```text
Mod Name: RPGCore
Mod ID: rpgcore
Package Name: com.awang.rpgcore
Minecraft Version: 1.21.11
Gradle Plugin: ModDevGradle
```

Download the project ZIP and extract it into:

```text
/Users/awang-lu/Projects/MC-Projects/rpgcore
```

After extraction, this command must show `build.gradle`:

```bash
ls /Users/awang-lu/Projects/MC-Projects/rpgcore/build.gradle
```

Expected:

```text
/Users/awang-lu/Projects/MC-Projects/rpgcore/build.gradle
```

- [ ] **Step 3: Build the untouched generated project**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew build
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 4: Commit the generated skeleton**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore
git commit -m "chore: generate RPGCore NeoForge project"
```

Expected: commit succeeds.

## Task 2: Add Test Support And Player RPG Data

**Files:**

- Modify: `rpgcore/build.gradle`
- Create: `rpgcore/src/main/java/com/awang/rpgcore/data/PlayerRpgData.java`
- Create: `rpgcore/src/test/java/com/awang/rpgcore/data/PlayerRpgDataTest.java`

- [ ] **Step 1: Add JUnit support to Gradle**

Open `rpgcore/build.gradle`.

Ensure it contains `mavenCentral()` in a `repositories` block. If the file already has a `repositories` block, add `mavenCentral()` inside that block. If it does not, add this block:

```groovy
repositories {
    mavenCentral()
}
```

Ensure it has these test dependencies inside the existing `dependencies` block. If there is no `dependencies` block, add one:

```groovy
dependencies {
    testImplementation platform("org.junit:junit-bom:5.11.4")
    testImplementation "org.junit.jupiter:junit-jupiter"
}
```

Ensure this test task configuration exists at top level:

```groovy
tasks.named("test", Test).configure {
    useJUnitPlatform()
}
```

If `tasks.named("test", Test)` fails because the generated build script uses a different test task style, replace it with:

```groovy
test {
    useJUnitPlatform()
}
```

- [ ] **Step 2: Write the failing data tests**

Create `rpgcore/src/test/java/com/awang/rpgcore/data/PlayerRpgDataTest.java`:

```java
package com.awang.rpgcore.data;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerRpgDataTest {
    @Test
    void newDataStartsAtLevelOneWithZeroXp() {
        PlayerRpgData data = new PlayerRpgData();

        assertEquals(1, data.level());
        assertEquals(0, data.xp());
        assertEquals(0, data.totalXp());
    }

    @Test
    void constructorClampsInvalidValuesToSafeDefaults() {
        PlayerRpgData data = new PlayerRpgData(0, -5, -20);

        assertEquals(1, data.level());
        assertEquals(0, data.xp());
        assertEquals(0, data.totalXp());
    }

    @Test
    void settersClampInvalidValuesToSafeDefaults() {
        PlayerRpgData data = new PlayerRpgData();

        data.setLevel(-10);
        data.setXp(-30);
        data.setTotalXp(-40);

        assertEquals(1, data.level());
        assertEquals(0, data.xp());
        assertEquals(0, data.totalXp());
    }

    @Test
    void copyReturnsIndependentDataWithSameValues() {
        PlayerRpgData original = new PlayerRpgData(4, 50, 650);
        PlayerRpgData copy = original.copy();

        copy.setLevel(8);
        copy.setXp(20);
        copy.setTotalXp(1200);

        assertEquals(4, original.level());
        assertEquals(50, original.xp());
        assertEquals(650, original.totalXp());
        assertEquals(8, copy.level());
        assertEquals(20, copy.xp());
        assertEquals(1200, copy.totalXp());
    }
}
```

- [ ] **Step 3: Run the test and verify it fails**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --tests com.awang.rpgcore.data.PlayerRpgDataTest
```

Expected: FAIL because `PlayerRpgData` does not exist.

- [ ] **Step 4: Create the player data class**

Create `rpgcore/src/main/java/com/awang/rpgcore/data/PlayerRpgData.java`:

```java
package com.awang.rpgcore.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class PlayerRpgData {
    public static final MapCodec<PlayerRpgData> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.optionalFieldOf("level", 1).forGetter(PlayerRpgData::level),
            Codec.INT.optionalFieldOf("xp", 0).forGetter(PlayerRpgData::xp),
            Codec.INT.optionalFieldOf("totalXp", 0).forGetter(PlayerRpgData::totalXp)
    ).apply(instance, PlayerRpgData::new));

    private int level;
    private int xp;
    private int totalXp;

    public PlayerRpgData() {
        this(1, 0, 0);
    }

    public PlayerRpgData(int level, int xp, int totalXp) {
        setLevel(level);
        setXp(xp);
        setTotalXp(totalXp);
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

    public void setLevel(int level) {
        this.level = Math.max(1, level);
    }

    public void setXp(int xp) {
        this.xp = Math.max(0, xp);
    }

    public void setTotalXp(int totalXp) {
        this.totalXp = Math.max(0, totalXp);
    }

    public PlayerRpgData copy() {
        return new PlayerRpgData(level, xp, totalXp);
    }
}
```

- [ ] **Step 5: Run the tests and verify they pass**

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
git add rpgcore/build.gradle rpgcore/src/main/java/com/awang/rpgcore/data/PlayerRpgData.java rpgcore/src/test/java/com/awang/rpgcore/data/PlayerRpgDataTest.java
git commit -m "feat: add player RPG data"
```

Expected: commit succeeds.

## Task 3: Add Pure Leveling Logic

**Files:**

- Create: `rpgcore/src/main/java/com/awang/rpgcore/leveling/LevelingResult.java`
- Create: `rpgcore/src/main/java/com/awang/rpgcore/leveling/LevelingService.java`
- Create: `rpgcore/src/test/java/com/awang/rpgcore/leveling/LevelingServiceTest.java`

- [ ] **Step 1: Write the failing leveling tests**

Create `rpgcore/src/test/java/com/awang/rpgcore/leveling/LevelingServiceTest.java`:

```java
package com.awang.rpgcore.leveling;

import com.awang.rpgcore.data.PlayerRpgData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelingServiceTest {
    @Test
    void requiredXpIsOneHundredTimesCurrentLevel() {
        assertEquals(100, LevelingService.requiredXpForLevel(1));
        assertEquals(200, LevelingService.requiredXpForLevel(2));
        assertEquals(500, LevelingService.requiredXpForLevel(5));
    }

    @Test
    void addingSmallXpDoesNotLevelUp() {
        PlayerRpgData data = new PlayerRpgData();

        LevelingResult result = LevelingService.addXp(data, 10);

        assertFalse(result.leveledUp());
        assertEquals(1, data.level());
        assertEquals(10, data.xp());
        assertEquals(10, data.totalXp());
        assertEquals("+10 RPG XP", LevelingService.feedbackText(result));
    }

    @Test
    void addingEnoughXpLevelsOnceAndKeepsOverflowXp() {
        PlayerRpgData data = new PlayerRpgData();

        LevelingResult result = LevelingService.addXp(data, 250);

        assertTrue(result.leveledUp());
        assertEquals(1, result.oldLevel());
        assertEquals(2, result.newLevel());
        assertEquals(2, data.level());
        assertEquals(150, data.xp());
        assertEquals(250, data.totalXp());
        assertEquals("RPG Level Up! 1 -> 2", LevelingService.feedbackText(result));
    }

    @Test
    void addingLargeXpCanLevelMultipleTimes() {
        PlayerRpgData data = new PlayerRpgData();

        LevelingResult result = LevelingService.addXp(data, 350);

        assertTrue(result.leveledUp());
        assertEquals(1, result.oldLevel());
        assertEquals(3, result.newLevel());
        assertEquals(3, data.level());
        assertEquals(50, data.xp());
        assertEquals(350, data.totalXp());
    }

    @Test
    void addingZeroOrNegativeXpDoesNothing() {
        PlayerRpgData data = new PlayerRpgData(2, 40, 140);

        LevelingResult zero = LevelingService.addXp(data, 0);
        LevelingResult negative = LevelingService.addXp(data, -20);

        assertFalse(zero.leveledUp());
        assertFalse(negative.leveledUp());
        assertEquals(2, data.level());
        assertEquals(40, data.xp());
        assertEquals(140, data.totalXp());
    }
}
```

- [ ] **Step 2: Run the test and verify it fails**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --tests com.awang.rpgcore.leveling.LevelingServiceTest
```

Expected: FAIL because `LevelingService` and `LevelingResult` do not exist.

- [ ] **Step 3: Create the immutable result record**

Create `rpgcore/src/main/java/com/awang/rpgcore/leveling/LevelingResult.java`:

```java
package com.awang.rpgcore.leveling;

public record LevelingResult(
        int xpAdded,
        int oldLevel,
        int newLevel,
        int oldXp,
        int newXp,
        int totalXp,
        boolean leveledUp
) {
}
```

- [ ] **Step 4: Create the leveling service**

Create `rpgcore/src/main/java/com/awang/rpgcore/leveling/LevelingService.java`:

```java
package com.awang.rpgcore.leveling;

import com.awang.rpgcore.data.PlayerRpgData;

public final class LevelingService {
    private static final int XP_PER_LEVEL_MULTIPLIER = 100;

    private LevelingService() {
    }

    public static int requiredXpForLevel(int level) {
        return XP_PER_LEVEL_MULTIPLIER * Math.max(1, level);
    }

    public static LevelingResult addXp(PlayerRpgData data, int amount) {
        int oldLevel = data.level();
        int oldXp = data.xp();

        if (amount <= 0) {
            return new LevelingResult(0, oldLevel, oldLevel, oldXp, oldXp, data.totalXp(), false);
        }

        int newXp = data.xp() + amount;
        int newTotalXp = data.totalXp() + amount;
        int newLevel = data.level();

        while (newXp >= requiredXpForLevel(newLevel)) {
            newXp -= requiredXpForLevel(newLevel);
            newLevel++;
        }

        data.setLevel(newLevel);
        data.setXp(newXp);
        data.setTotalXp(newTotalXp);

        return new LevelingResult(amount, oldLevel, newLevel, oldXp, newXp, newTotalXp, newLevel > oldLevel);
    }

    public static String feedbackText(LevelingResult result) {
        if (result.leveledUp()) {
            return "RPG Level Up! " + result.oldLevel() + " -> " + result.newLevel();
        }

        return "+" + result.xpAdded() + " RPG XP";
    }
}
```

- [ ] **Step 5: Run the leveling tests**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --tests com.awang.rpgcore.leveling.LevelingServiceTest
```

Expected: PASS.

- [ ] **Step 6: Run all tests**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test
```

Expected: PASS.

- [ ] **Step 7: Commit**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore/src/main/java/com/awang/rpgcore/leveling rpgcore/src/test/java/com/awang/rpgcore/leveling
git commit -m "feat: add RPG leveling service"
```

Expected: commit succeeds.

## Task 4: Register Persistent Player Data Attachment

**Files:**

- Create: `rpgcore/src/main/java/com/awang/rpgcore/data/ModAttachments.java`
- Modify: `rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java`

- [ ] **Step 1: Create the attachment registry**

Create `rpgcore/src/main/java/com/awang/rpgcore/data/ModAttachments.java`:

```java
package com.awang.rpgcore.data;

import com.awang.rpgcore.RPGCore;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, RPGCore.MOD_ID);

    public static final Supplier<AttachmentType<PlayerRpgData>> PLAYER_RPG_DATA =
            ATTACHMENT_TYPES.register("player_rpg_data", () -> AttachmentType.builder(PlayerRpgData::new)
                    .serialize(PlayerRpgData.CODEC)
                    .copyOnDeath()
                    .build());

    private ModAttachments() {
    }

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
```

- [ ] **Step 2: Replace the mod entry point with a minimal registration body**

Replace `rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java` with this content:

```java
package com.awang.rpgcore;

import com.awang.rpgcore.data.ModAttachments;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(RPGCore.MOD_ID)
public class RPGCore {
    public static final String MOD_ID = "rpgcore";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RPGCore(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Loading RPGCore");
        ModAttachments.register(modEventBus);
    }
}
```

If the generated NeoForge template uses a one-argument constructor instead of `(IEventBus modEventBus, ModContainer modContainer)`, keep the generated constructor signature and use the same body:

```java
LOGGER.info("Loading RPGCore");
ModAttachments.register(modEventBus);
```

- [ ] **Step 3: Build**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew build
```

Expected: `BUILD SUCCESSFUL`.

If the build fails on `AttachmentType.builder(...).serialize(PlayerRpgData.CODEC)`, verify against https://docs.neoforged.net/docs/datastorage/attachments. The required shape is a persisted attachment with a map codec and `copyOnDeath()`. Do not switch to static maps.

- [ ] **Step 4: Commit**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java rpgcore/src/main/java/com/awang/rpgcore/data/ModAttachments.java
git commit -m "feat: register persistent RPG data attachment"
```

Expected: commit succeeds.

## Task 5: Add RPG Commands

**Files:**

- Create: `rpgcore/src/main/java/com/awang/rpgcore/command/RpgCommands.java`
- Modify: `rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java`

- [ ] **Step 1: Create command registration**

Create `rpgcore/src/main/java/com/awang/rpgcore/command/RpgCommands.java`:

```java
package com.awang.rpgcore.command;

import com.awang.rpgcore.data.ModAttachments;
import com.awang.rpgcore.data.PlayerRpgData;
import com.awang.rpgcore.leveling.LevelingResult;
import com.awang.rpgcore.leveling.LevelingService;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class RpgCommands {
    private RpgCommands() {
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("rpg")
                .then(Commands.literal("level")
                        .executes(context -> showLevel(context.getSource())))
                .then(Commands.literal("addxp")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                .executes(context -> addXp(
                                        context.getSource(),
                                        IntegerArgumentType.getInteger(context, "amount")
                                )))));
    }

    private static int showLevel(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        int requiredXp = LevelingService.requiredXpForLevel(data.level());

        source.sendSuccess(() -> Component.literal(
                "Level: " + data.level()
                        + " | XP: " + data.xp() + "/" + requiredXp
                        + " | Total XP: " + data.totalXp()
        ), false);

        return data.level();
    }

    private static int addXp(CommandSourceStack source, int amount) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        LevelingResult result = LevelingService.addXp(data, amount);

        source.sendSuccess(() -> Component.literal(LevelingService.feedbackText(result)), true);

        return data.level();
    }
}
```

- [ ] **Step 2: Register commands on the game event bus**

Modify `rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java` to this content:

```java
package com.awang.rpgcore;

import com.awang.rpgcore.command.RpgCommands;
import com.awang.rpgcore.data.ModAttachments;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(RPGCore.MOD_ID)
public class RPGCore {
    public static final String MOD_ID = "rpgcore";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RPGCore(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Loading RPGCore");
        ModAttachments.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(RpgCommands::register);
    }
}
```

If the generated NeoForge template uses a one-argument constructor, keep the generated constructor signature and add this line inside its body:

```java
NeoForge.EVENT_BUS.addListener(RpgCommands::register);
```

- [ ] **Step 3: Build**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew build
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 4: Commit**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java rpgcore/src/main/java/com/awang/rpgcore/command/RpgCommands.java
git commit -m "feat: add RPG level commands"
```

Expected: commit succeeds.

## Task 6: Add Hostile Mob Kill XP Rewards

**Files:**

- Create: `rpgcore/src/main/java/com/awang/rpgcore/event/KillRewardEvents.java`
- Modify: `rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java`

- [ ] **Step 1: Create kill reward event handler**

Create `rpgcore/src/main/java/com/awang/rpgcore/event/KillRewardEvents.java`:

```java
package com.awang.rpgcore.event;

import com.awang.rpgcore.data.ModAttachments;
import com.awang.rpgcore.data.PlayerRpgData;
import com.awang.rpgcore.leveling.LevelingResult;
import com.awang.rpgcore.leveling.LevelingService;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Enemy;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

public final class KillRewardEvents {
    private static final int HOSTILE_MOB_XP_REWARD = 10;

    private KillRewardEvents() {
    }

    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }

        LivingEntity defeated = event.getEntity();
        if (defeated instanceof Player) {
            return;
        }

        if (!(defeated instanceof Enemy)) {
            return;
        }

        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        LevelingResult result = LevelingService.addXp(data, HOSTILE_MOB_XP_REWARD);
        player.sendSystemMessage(Component.literal(LevelingService.feedbackText(result)));
    }
}
```

- [ ] **Step 2: Register kill reward events on the game event bus**

Modify `rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java` to this content:

```java
package com.awang.rpgcore;

import com.awang.rpgcore.command.RpgCommands;
import com.awang.rpgcore.data.ModAttachments;
import com.awang.rpgcore.event.KillRewardEvents;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(RPGCore.MOD_ID)
public class RPGCore {
    public static final String MOD_ID = "rpgcore";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RPGCore(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Loading RPGCore");
        ModAttachments.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(RpgCommands::register);
        NeoForge.EVENT_BUS.addListener(KillRewardEvents::onLivingDeath);
    }
}
```

If the generated NeoForge template uses a one-argument constructor, keep the generated constructor signature and add this line inside its body:

```java
NeoForge.EVENT_BUS.addListener(KillRewardEvents::onLivingDeath);
```

- [ ] **Step 3: Build**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew build
```

Expected: `BUILD SUCCESSFUL`.

If the build fails because `Enemy` moved in Minecraft 1.21.11 mappings, inspect the generated dependency sources and use the current hostile marker interface or base class. The intended behavior is exactly this: hostile mobs reward XP, players and passive entities do not.

- [ ] **Step 4: Commit**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java rpgcore/src/main/java/com/awang/rpgcore/event/KillRewardEvents.java
git commit -m "feat: reward XP for hostile mob kills"
```

Expected: commit succeeds.

## Task 7: Manual Client Verification

**Files:**

- Modify: no source files unless a verification failure reveals a bug

- [ ] **Step 1: Start the development client**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew runClient
```

Expected:

- Minecraft opens.
- The mod list includes `RPGCore` or `rpgcore`.
- No startup crash occurs.

- [ ] **Step 2: Verify `/rpg level`**

In a creative test world with cheats enabled, run:

```text
/rpg level
```

Expected chat output:

```text
Level: 1 | XP: 0/100 | Total XP: 0
```

- [ ] **Step 3: Verify `/rpg addxp 250`**

Run:

```text
/rpg addxp 250
```

Expected chat output:

```text
RPG Level Up! 1 -> 2
```

Then run:

```text
/rpg level
```

Expected chat output:

```text
Level: 2 | XP: 150/200 | Total XP: 250
```

- [ ] **Step 4: Verify hostile mob reward**

Run:

```text
/summon zombie ~ ~ ~
```

Kill the zombie as the player.

Expected chat output:

```text
+10 RPG XP
```

Then run:

```text
/rpg level
```

Expected XP has increased by 10.

- [ ] **Step 5: Verify passive entities do not reward XP**

Run:

```text
/summon cow ~ ~ ~
```

Kill the cow as the player.

Expected: no `+10 RPG XP` message.

- [ ] **Step 6: Verify persistence after leaving and rejoining**

Leave the world, rejoin it, then run:

```text
/rpg level
```

Expected: the level, current XP, and total XP match the values from before leaving.

## Task 8: Dedicated Server Verification

**Files:**

- Modify: no source files unless a verification failure reveals a bug

- [ ] **Step 1: Start the dedicated development server**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew runServer
```

Expected first run: server exits and asks for EULA acceptance.

- [ ] **Step 2: Accept the EULA for the local development run**

Open:

```text
/Users/awang-lu/Projects/MC-Projects/rpgcore/runs/server/eula.txt
```

Change:

```text
eula=false
```

to:

```text
eula=true
```

- [ ] **Step 3: Configure local offline testing if needed**

Open:

```text
/Users/awang-lu/Projects/MC-Projects/rpgcore/runs/server/server.properties
```

For local development testing only, set:

```text
online-mode=false
```

Do not carry this setting into a public server without understanding the security risk.

- [ ] **Step 4: Start the server again**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew runServer
```

Expected:

- server starts successfully
- logs show the `rpgcore` mod is loaded
- no startup crash occurs

- [ ] **Step 5: Join and verify commands**

Join the local server from the development client.

Run:

```text
/rpg level
```

Expected:

```text
Level: 1 | XP: 0/100 | Total XP: 0
```

Run as an operator:

```text
/rpg addxp 250
```

Expected:

```text
RPG Level Up! 1 -> 2
```

- [ ] **Step 6: Verify death does not wipe RPG data**

Run:

```text
/rpg level
```

Record the exact level, XP, and total XP.

Kill the player using:

```text
/kill @s
```

Respawn, then run:

```text
/rpg level
```

Expected: values match the recorded values before death.

- [ ] **Step 7: Commit any fixes found during verification**

If verification required code changes, commit them:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore
git commit -m "fix: stabilize RPGCore phase 1 verification"
```

If no code changes were required, do not create an empty commit.

## Task 9: Update Project Documentation After Implementation

**Files:**

- Modify: `docs/project-journal.md`
- Modify: `docs/plans/README.md`

- [ ] **Step 1: Update the project journal**

Append this section to `docs/project-journal.md`:

```markdown
## 2026-06-23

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
```

- [ ] **Step 2: Update the plans README**

Replace `docs/plans/README.md` with:

```markdown
# Plans

Detailed implementation plans go in this directory.

## Approved Plans

- `phase-1-implementation-plan.md`: Build the first NeoForge `RPGCore` mod with persistent RPG XP and leveling.

## Plan Status

- Phase 1 design is approved.
- Phase 1 implementation plan is approved when the user says to execute it.
```

- [ ] **Step 3: Commit documentation updates**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add docs/project-journal.md docs/plans/README.md
git commit -m "docs: record RPGCore phase 1 implementation"
```

Expected: commit succeeds.

## Final Verification Checklist

Run these commands:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test
./gradlew build
```

Expected:

- both commands finish with `BUILD SUCCESSFUL`
- no test failures
- no compile errors

Also verify manually:

- `./gradlew runClient` starts the client
- `/rpg level` shows level 1 defaults for a new player
- `/rpg addxp 250` levels the player from 1 to 2 with 150 XP remaining
- killing a zombie grants 10 RPG XP
- killing a cow grants no RPG XP
- leaving and rejoining preserves RPG data
- dying and respawning preserves RPG data
- `./gradlew runServer` starts after EULA acceptance

## Common Failure Cases And Required Responses

- If Java is not 25: stop and switch JDKs before coding.
- If Mod Generator produces a different package: regenerate with `com.awang.rpgcore`; do not hand-edit package names across a mismatched skeleton.
- If `RPGCore` constructor signature differs: keep the generated signature and apply the same registration body.
- If Data Attachment API names differ: check https://docs.neoforged.net/docs/datastorage/attachments and preserve the same behavior: persisted attachment, default `PlayerRpgData`, and data copied on death.
- If command registration fails: use `RegisterCommandsEvent` on `NeoForge.EVENT_BUS` and Brigadier `Commands.literal`.
- If hostile marker type differs: use the current 1.21.11 hostile entity marker or base type, preserving the rule that hostile mobs grant XP and passive entities/players do not.
- If dedicated server verification fails because of EULA: edit only the local development `runs/server/eula.txt`.
- If tests pass but manual gameplay fails: treat manual gameplay as authoritative for phase 1 acceptance.
