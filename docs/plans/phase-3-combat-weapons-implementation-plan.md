# RPGCore Phase 3 Combat And Starter Weapons Implementation Plan

> **For agentic workers:** Implement this plan task-by-task. Stop after each task and report files changed, commands run, verification output, and blockers. Do not skip tests. Do not add unplanned systems.

**Goal:** Add starter class weapons, make RPG max health affect real player max health, and make class attack stats affect real damage when using the correct weapon.

**Architecture:** Keep formulas in pure Java services. Keep Minecraft integration thin: item registration in `ModItems`, damage hook in `CombatEvents`, health attribute application in `RpgPlayerAttributeApplier`, and player-facing access through `/rpg weapon`.

**Tech Stack:** Minecraft 1.21.11, NeoForge 26.1, ModDevGradle, development JDK 25, Java target 21, JUnit 5, Brigadier commands, NeoForge Data Attachments, NeoForge item registration, NeoForge damage events, Minecraft attributes.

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
6. `docs/design/rpgcore-phase-3-combat-weapons.md`
7. `docs/handoff/coding-model-handoff-template.md`
8. `rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java`
9. `rpgcore/src/main/java/com/awang/rpgcore/attributes/AttributeService.java`
10. `rpgcore/src/main/java/com/awang/rpgcore/command/RpgCommands.java`
11. `rpgcore/src/main/java/com/awang/rpgcore/data/PlayerRpgData.java`
12. `rpgcore/src/main/java/com/awang/rpgcore/event/KillRewardEvents.java`
13. `rpgcore/src/main/java/com/awang/rpgcore/profession/RpgClass.java`

Official API references:

- https://docs.neoforged.net/docs/1.21.11/items/
- https://docs.neoforged.net/docs/1.21.11/items/tools/
- https://docs.neoforged.net/docs/1.21.11/resources/client/models/items/
- https://docs.neoforged.net/docs/1.21.11/entities/livingentity/
- https://docs.neoforged.net/docs/1.21.11/entities/attributes/

Before coding, summarize:

- current Minecraft / NeoForge / Java versions
- Phase 3 objective
- Phase 3 non-goals
- the exact task you are starting

## Scope Rules

Do not add:

- spells
- mana
- projectiles
- custom damage types
- recipes
- loot tables
- weapon restrictions that prevent vanilla item use
- weapon durability logic beyond the registered item itself
- random item affixes
- custom armor
- custom mobs
- boss fights
- dungeons
- custom UI screens
- config files
- databases
- networking packets
- modpack or server-pack packaging

Phase 3 is class weapons, max health application, and simple damage bonuses only.

## Target File Structure

Expected files after Phase 3:

```text
rpgcore/src/main/java/com/awang/rpgcore/
  RPGCore.java
  attributes/
    AttributeService.java
    RpgAttributes.java
    RpgHealthService.java
    RpgPlayerAttributeApplier.java
  combat/
    CombatService.java
  command/
    RpgCommands.java
  data/
    ModAttachments.java
    PlayerRpgData.java
  event/
    CombatEvents.java
    KillRewardEvents.java
  item/
    ModItems.java
  leveling/
    LevelingResult.java
    LevelingService.java
  profession/
    RpgClass.java
  weapon/
    RpgWeaponRules.java
    RpgWeaponService.java
    RpgWeaponType.java

rpgcore/src/main/resources/assets/rpgcore/
  items/
    apprentice_staff.json
    apprentice_sword.json
  lang/
    en_us.json
  models/item/
    apprentice_staff.json
    apprentice_sword.json

rpgcore/src/test/java/com/awang/rpgcore/
  attributes/
    AttributeServiceTest.java
    RpgHealthServiceTest.java
  combat/
    CombatServiceTest.java
  weapon/
    RpgWeaponRulesTest.java
```

## Task 1: Add Pure Weapon, Combat, And Health Services

**Files:**

- Create: `rpgcore/src/main/java/com/awang/rpgcore/weapon/RpgWeaponType.java`
- Create: `rpgcore/src/main/java/com/awang/rpgcore/weapon/RpgWeaponRules.java`
- Create: `rpgcore/src/main/java/com/awang/rpgcore/combat/CombatService.java`
- Create: `rpgcore/src/main/java/com/awang/rpgcore/attributes/RpgHealthService.java`
- Create: `rpgcore/src/test/java/com/awang/rpgcore/weapon/RpgWeaponRulesTest.java`
- Create: `rpgcore/src/test/java/com/awang/rpgcore/combat/CombatServiceTest.java`
- Create: `rpgcore/src/test/java/com/awang/rpgcore/attributes/RpgHealthServiceTest.java`

- [ ] **Step 1: Add weapon type enum**

Create `RpgWeaponType`:

```java
package com.awang.rpgcore.weapon;

public enum RpgWeaponType {
    NONE("None"),
    SWORD("Sword"),
    STAFF("Staff");

    private final String displayName;

    RpgWeaponType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
```

- [ ] **Step 2: Add pure weapon rules**

Create `RpgWeaponRules`:

```java
package com.awang.rpgcore.weapon;

import com.awang.rpgcore.profession.RpgClass;

public final class RpgWeaponRules {
    private RpgWeaponRules() {
    }

    public static RpgWeaponType requiredWeaponFor(RpgClass rpgClass) {
        return switch (rpgClass == null ? RpgClass.NONE : rpgClass) {
            case SWORDSMAN -> RpgWeaponType.SWORD;
            case MAGE -> RpgWeaponType.STAFF;
            case NONE -> RpgWeaponType.NONE;
        };
    }

    public static boolean isCorrectWeapon(RpgClass rpgClass, RpgWeaponType weaponType) {
        RpgWeaponType safeWeaponType = weaponType == null ? RpgWeaponType.NONE : weaponType;
        RpgWeaponType requiredWeapon = requiredWeaponFor(rpgClass);
        return requiredWeapon != RpgWeaponType.NONE && requiredWeapon == safeWeaponType;
    }
}
```

- [ ] **Step 3: Add pure health service**

Create `RpgHealthService`:

```java
package com.awang.rpgcore.attributes;

public final class RpgHealthService {
    public static final double VANILLA_PLAYER_MAX_HEALTH = 20.0;

    private RpgHealthService() {
    }

    public static double maxHealthModifierAmount(double calculatedMaxHealth) {
        return Math.max(VANILLA_PLAYER_MAX_HEALTH, calculatedMaxHealth) - VANILLA_PLAYER_MAX_HEALTH;
    }
}
```

- [ ] **Step 4: Add pure combat service**

Create `CombatService`:

```java
package com.awang.rpgcore.combat;

import com.awang.rpgcore.attributes.AttributeService;
import com.awang.rpgcore.attributes.RpgAttributes;
import com.awang.rpgcore.profession.RpgClass;
import com.awang.rpgcore.weapon.RpgWeaponRules;
import com.awang.rpgcore.weapon.RpgWeaponType;

public final class CombatService {
    private CombatService() {
    }

    public static double damageBonus(RpgClass rpgClass, RpgWeaponType weaponType, int level, boolean targetIsPlayer) {
        if (targetIsPlayer || !RpgWeaponRules.isCorrectWeapon(rpgClass, weaponType)) {
            return 0.0;
        }

        RpgAttributes attributes = AttributeService.calculate(rpgClass, level);
        return switch (rpgClass == null ? RpgClass.NONE : rpgClass) {
            case SWORDSMAN -> attributes.physicalAttack();
            case MAGE -> attributes.magicAttack();
            case NONE -> 0.0;
        };
    }

    public static float applyDamageBonus(float currentDamage, RpgClass rpgClass, RpgWeaponType weaponType, int level, boolean targetIsPlayer) {
        double bonus = damageBonus(rpgClass, weaponType, level, targetIsPlayer);
        return (float) Math.max(0.0, currentDamage + bonus);
    }
}
```

- [ ] **Step 5: Add unit tests**

Test expected cases:

`RpgWeaponRulesTest`:

- Swordsman requires `SWORD`.
- Mage requires `STAFF`.
- None requires `NONE`.
- `isCorrectWeapon` is false for wrong weapon, `none`, and null values.

`RpgHealthServiceTest`:

- 20 max health returns modifier `0.0`.
- 28 max health returns modifier `8.0`.
- negative calculated health returns modifier `0.0`.

`CombatServiceTest`:

- Swordsman level 1 with sword gets `2.5` bonus.
- Mage level 1 with staff gets `2.5` bonus.
- Swordsman with staff gets `0.0`.
- Mage with sword gets `0.0`.
- None class gets `0.0`.
- Target player gets `0.0`.
- `applyDamageBonus(1.0f, SWORDSMAN, SWORD, 1, false)` returns `3.5f`.

- [ ] **Step 6: Verify**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --tests com.awang.rpgcore.weapon.RpgWeaponRulesTest --tests com.awang.rpgcore.combat.CombatServiceTest --tests com.awang.rpgcore.attributes.RpgHealthServiceTest
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 7: Commit**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore/src/main/java/com/awang/rpgcore/weapon rpgcore/src/main/java/com/awang/rpgcore/combat rpgcore/src/main/java/com/awang/rpgcore/attributes/RpgHealthService.java rpgcore/src/test/java/com/awang/rpgcore/weapon rpgcore/src/test/java/com/awang/rpgcore/combat rpgcore/src/test/java/com/awang/rpgcore/attributes/RpgHealthServiceTest.java
git commit -m "feat: add RPG combat formula services"
```

Expected: commit succeeds.

## Task 2: Register Starter Weapon Items And Resources

**Files:**

- Create: `rpgcore/src/main/java/com/awang/rpgcore/item/ModItems.java`
- Modify: `rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java`
- Modify: `rpgcore/src/main/resources/assets/rpgcore/lang/en_us.json`
- Create: `rpgcore/src/main/resources/assets/rpgcore/items/apprentice_sword.json`
- Create: `rpgcore/src/main/resources/assets/rpgcore/items/apprentice_staff.json`
- Create: `rpgcore/src/main/resources/assets/rpgcore/models/item/apprentice_sword.json`
- Create: `rpgcore/src/main/resources/assets/rpgcore/models/item/apprentice_staff.json`

- [ ] **Step 1: Create ModItems**

Use `DeferredRegister.createItems(RPGCore.MOD_ID)`.

```java
package com.awang.rpgcore.item;

import com.awang.rpgcore.RPGCore;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RPGCore.MOD_ID);

    public static final DeferredItem<Item> APPRENTICE_SWORD =
            ITEMS.registerItem("apprentice_sword", props -> new Item(props.stacksTo(1)));

    public static final DeferredItem<Item> APPRENTICE_STAFF =
            ITEMS.registerItem("apprentice_staff", props -> new Item(props.stacksTo(1)));

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        modEventBus.addListener(ModItems::addCreativeTabItems);
    }

    private static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(APPRENTICE_SWORD.get());
            event.accept(APPRENTICE_STAFF.get());
        }
    }
}
```

These are intentionally simple items in Phase 3. Their RPG damage comes from `CombatService`, not from vanilla sword material balance.

- [ ] **Step 2: Register items in RPGCore**

Add import:

```java
import com.awang.rpgcore.item.ModItems;
```

Add in constructor after `ModAttachments.register(modEventBus);`:

```java
ModItems.register(modEventBus);
```

- [ ] **Step 3: Add translations**

Update `en_us.json`:

```json
{
  "rpgcore.mod.name": "RPGCore",
  "item.rpgcore.apprentice_sword": "Apprentice Sword",
  "item.rpgcore.apprentice_staff": "Apprentice Staff"
}
```

- [ ] **Step 4: Add client item files**

Create `assets/rpgcore/items/apprentice_sword.json`:

```json
{
  "model": {
    "type": "minecraft:model",
    "model": "rpgcore:item/apprentice_sword"
  }
}
```

Create `assets/rpgcore/items/apprentice_staff.json`:

```json
{
  "model": {
    "type": "minecraft:model",
    "model": "rpgcore:item/apprentice_staff"
  }
}
```

- [ ] **Step 5: Add item models**

Create `assets/rpgcore/models/item/apprentice_sword.json`:

```json
{
  "parent": "minecraft:item/handheld",
  "textures": {
    "layer0": "minecraft:item/iron_sword"
  }
}
```

Create `assets/rpgcore/models/item/apprentice_staff.json`:

```json
{
  "parent": "minecraft:item/handheld",
  "textures": {
    "layer0": "minecraft:item/blaze_rod"
  }
}
```

Using vanilla textures is acceptable in Phase 3. Custom item art can come later.

- [ ] **Step 6: Verify build**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew build
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 7: Commit**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java rpgcore/src/main/java/com/awang/rpgcore/item rpgcore/src/main/resources/assets/rpgcore
git commit -m "feat: add RPG starter weapons"
```

Expected: commit succeeds.

## Task 3: Connect Registered Items To RPG Weapon Types

**Files:**

- Create: `rpgcore/src/main/java/com/awang/rpgcore/weapon/RpgWeaponService.java`

- [ ] **Step 1: Create RpgWeaponService**

```java
package com.awang.rpgcore.weapon;

import com.awang.rpgcore.item.ModItems;
import com.awang.rpgcore.profession.RpgClass;
import net.minecraft.world.item.ItemStack;

public final class RpgWeaponService {
    private RpgWeaponService() {
    }

    public static RpgWeaponType weaponTypeFor(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return RpgWeaponType.NONE;
        }

        if (stack.is(ModItems.APPRENTICE_SWORD.get())) {
            return RpgWeaponType.SWORD;
        }

        if (stack.is(ModItems.APPRENTICE_STAFF.get())) {
            return RpgWeaponType.STAFF;
        }

        return RpgWeaponType.NONE;
    }

    public static ItemStack starterWeaponFor(RpgClass rpgClass) {
        return switch (rpgClass == null ? RpgClass.NONE : rpgClass) {
            case SWORDSMAN -> new ItemStack(ModItems.APPRENTICE_SWORD.get());
            case MAGE -> new ItemStack(ModItems.APPRENTICE_STAFF.get());
            case NONE -> ItemStack.EMPTY;
        };
    }

    public static String starterWeaponNameFor(RpgClass rpgClass) {
        return switch (rpgClass == null ? RpgClass.NONE : rpgClass) {
            case SWORDSMAN -> "Apprentice Sword";
            case MAGE -> "Apprentice Staff";
            case NONE -> "None";
        };
    }
}
```

- [ ] **Step 2: Verify build**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew build
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 3: Commit**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore/src/main/java/com/awang/rpgcore/weapon/RpgWeaponService.java
git commit -m "feat: map RPG weapons to classes"
```

Expected: commit succeeds.

## Task 4: Apply RPG Max Health To Real Player Health

**Files:**

- Create: `rpgcore/src/main/java/com/awang/rpgcore/attributes/RpgPlayerAttributeApplier.java`
- Modify: `rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java`
- Modify: `rpgcore/src/main/java/com/awang/rpgcore/command/RpgCommands.java`
- Modify: `rpgcore/src/main/java/com/awang/rpgcore/event/KillRewardEvents.java`

- [ ] **Step 1: Create RpgPlayerAttributeApplier**

Use a transient modifier. Do not make it permanent.

```java
package com.awang.rpgcore.attributes;

import com.awang.rpgcore.RPGCore;
import com.awang.rpgcore.data.ModAttachments;
import com.awang.rpgcore.data.PlayerRpgData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class RpgPlayerAttributeApplier {
    private static final Identifier MAX_HEALTH_MODIFIER_ID =
            Identifier.fromNamespaceAndPath(RPGCore.MOD_ID, "rpg_max_health");

    private RpgPlayerAttributeApplier() {
    }

    public static void applyMaxHealth(ServerPlayer player) {
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        RpgAttributes attributes = AttributeService.calculate(data.rpgClass(), data.level());
        double amount = RpgHealthService.maxHealthModifierAmount(attributes.maxHealth());

        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }

        maxHealth.removeModifier(MAX_HEALTH_MODIFIER_ID);
        if (amount != 0.0) {
            maxHealth.addOrUpdateTransientModifier(new AttributeModifier(
                    MAX_HEALTH_MODIFIER_ID,
                    amount,
                    AttributeModifier.Operation.ADD_VALUE
            ));
        }

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            applyMaxHealth(player);
        }
    }

    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            applyMaxHealth(player);
        }
    }
}
```

- [ ] **Step 2: Register player attribute events**

In `RPGCore.java`, add:

```java
import com.awang.rpgcore.attributes.RpgPlayerAttributeApplier;
```

In constructor:

```java
NeoForge.EVENT_BUS.addListener(RpgPlayerAttributeApplier::onPlayerLoggedIn);
NeoForge.EVENT_BUS.addListener(RpgPlayerAttributeApplier::onPlayerRespawn);
```

- [ ] **Step 3: Apply health after class selection**

In `RpgCommands.chooseClass`, after:

```java
data.setRpgClass(rpgClass);
```

add:

```java
RpgPlayerAttributeApplier.applyMaxHealth(player);
```

Add the import.

- [ ] **Step 4: Apply health after command XP level-up**

In `RpgCommands.addXp`, after `LevelingService.addXp`, add:

```java
if (result.leveledUp()) {
    RpgPlayerAttributeApplier.applyMaxHealth(player);
}
```

- [ ] **Step 5: Apply health after kill XP level-up**

In `KillRewardEvents.onLivingDeath`, after `LevelingService.addXp`, add:

```java
if (result.leveledUp()) {
    RpgPlayerAttributeApplier.applyMaxHealth(player);
}
```

Add the import.

- [ ] **Step 6: Verify**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --rerun-tasks
./gradlew clean build
```

Expected: both commands succeed.

- [ ] **Step 7: Commit**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java rpgcore/src/main/java/com/awang/rpgcore/attributes/RpgPlayerAttributeApplier.java rpgcore/src/main/java/com/awang/rpgcore/command/RpgCommands.java rpgcore/src/main/java/com/awang/rpgcore/event/KillRewardEvents.java
git commit -m "feat: apply RPG max health"
```

Expected: commit succeeds.

## Task 5: Apply RPG Damage Bonuses

**Files:**

- Create: `rpgcore/src/main/java/com/awang/rpgcore/event/CombatEvents.java`
- Modify: `rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java`

- [ ] **Step 1: Create CombatEvents**

```java
package com.awang.rpgcore.event;

import com.awang.rpgcore.combat.CombatService;
import com.awang.rpgcore.data.ModAttachments;
import com.awang.rpgcore.data.PlayerRpgData;
import com.awang.rpgcore.weapon.RpgWeaponService;
import com.awang.rpgcore.weapon.RpgWeaponType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

public final class CombatEvents {
    private CombatEvents() {
    }

    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }

        boolean targetIsPlayer = event.getEntity() instanceof Player;
        PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
        RpgWeaponType weaponType = RpgWeaponService.weaponTypeFor(player.getMainHandItem());

        float newDamage = CombatService.applyDamageBonus(
                event.getNewDamage(),
                data.rpgClass(),
                weaponType,
                data.level(),
                targetIsPlayer
        );

        event.setNewDamage(newDamage);
    }
}
```

- [ ] **Step 2: Register damage event**

In `RPGCore.java`, add:

```java
import com.awang.rpgcore.event.CombatEvents;
```

In constructor:

```java
NeoForge.EVENT_BUS.addListener(CombatEvents::onLivingDamagePre);
```

- [ ] **Step 3: Verify**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --rerun-tasks
./gradlew clean build
```

Expected: both commands succeed.

- [ ] **Step 4: Commit**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore/src/main/java/com/awang/rpgcore/RPGCore.java rpgcore/src/main/java/com/awang/rpgcore/event/CombatEvents.java
git commit -m "feat: apply RPG weapon damage bonuses"
```

Expected: commit succeeds.

## Task 6: Add Weapon Commands And Stats Feedback

**Files:**

- Modify: `rpgcore/src/main/java/com/awang/rpgcore/command/RpgCommands.java`

- [ ] **Step 1: Add imports**

```java
import com.awang.rpgcore.weapon.RpgWeaponRules;
import com.awang.rpgcore.weapon.RpgWeaponService;
import com.awang.rpgcore.weapon.RpgWeaponType;
import net.minecraft.world.item.ItemStack;
```

- [ ] **Step 2: Extend command tree**

Add a `weapon` branch under `/rpg`:

```java
.then(Commands.literal("weapon")
        .executes(context -> showWeapon(context.getSource()))
        .then(Commands.literal("give")
                .executes(context -> giveClassWeapon(context.getSource()))))
```

- [ ] **Step 3: Add showWeapon**

```java
private static int showWeapon(CommandSourceStack source) throws CommandSyntaxException {
    ServerPlayer player = source.getPlayerOrException();
    PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
    String weaponName = RpgWeaponService.starterWeaponNameFor(data.rpgClass());

    if (data.rpgClass() == RpgClass.NONE) {
        source.sendFailure(Component.literal("Choose a class before requesting a class weapon."));
        return 0;
    }

    source.sendSuccess(() -> Component.literal(
            "Class Weapon: " + weaponName + " | Get one with /rpg weapon give"
    ), false);
    return 1;
}
```

- [ ] **Step 4: Add giveClassWeapon**

```java
private static int giveClassWeapon(CommandSourceStack source) throws CommandSyntaxException {
    ServerPlayer player = source.getPlayerOrException();
    PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
    ItemStack weapon = RpgWeaponService.starterWeaponFor(data.rpgClass());

    if (weapon.isEmpty()) {
        source.sendFailure(Component.literal("Choose a class before requesting a class weapon."));
        return 0;
    }

    if (!player.addItem(weapon)) {
        player.drop(weapon, false);
    }

    source.sendSuccess(() -> Component.literal(
            "Received class weapon: " + RpgWeaponService.starterWeaponNameFor(data.rpgClass())
    ), false);
    return 1;
}
```

- [ ] **Step 5: Update showStats**

In `showStats`, calculate:

```java
RpgWeaponType heldWeaponType = RpgWeaponService.weaponTypeFor(player.getMainHandItem());
boolean correctWeapon = RpgWeaponRules.isCorrectWeapon(data.rpgClass(), heldWeaponType);
```

Append to the stats message:

```java
+ " | Held Weapon: " + heldWeaponType.displayName()
+ " | Correct Weapon: " + (correctWeapon ? "yes" : "no")
```

- [ ] **Step 6: Verify**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --rerun-tasks
./gradlew clean build
```

Expected: both commands succeed.

- [ ] **Step 7: Commit**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add rpgcore/src/main/java/com/awang/rpgcore/command/RpgCommands.java
git commit -m "feat: add RPG weapon commands"
```

Expected: commit succeeds.

## Task 7: Automated Verification

**Files:**

- Modify: no source files unless verification finds a bug

- [ ] **Step 1: Force tests to run**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --rerun-tasks
```

Expected: `BUILD SUCCESSFUL`.

Expected minimum test count:

```text
Existing Phase 2 tests: 23
New RpgWeaponRulesTest tests: at least 4
New RpgHealthServiceTest tests: at least 3
New CombatServiceTest tests: at least 7
Total expected minimum: 37
```

If additional relevant tests were added, report the actual count.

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
git commit -m "fix: stabilize RPGCore phase 3 automation"
```

If no code changes were needed, do not create an empty commit.

## Task 8: Manual Swordsman Verification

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

- [ ] **Step 2: Choose Swordsman**

In a cheats-enabled test world with a fresh player state, run:

```text
/rpg class choose swordsman
/rpg stats
```

Expected includes:

```text
Class: Swordsman
STR: 5
VIT: 4
Max Health: 28
```

- [ ] **Step 3: Verify real max health**

Run:

```text
/attribute @s minecraft:max_health get
```

Expected: the value is `28` or `28.0`.

- [ ] **Step 4: Get weapon**

Run:

```text
/rpg weapon
/rpg weapon give
```

Expected includes:

```text
Class Weapon: Apprentice Sword
Received class weapon: Apprentice Sword
```

Hold the Apprentice Sword and run:

```text
/rpg stats
```

Expected includes:

```text
Held Weapon: Sword
Correct Weapon: yes
```

- [ ] **Step 5: Verify damage bonus**

Summon a test target:

```text
/summon minecraft:zombie ~ ~ ~ {NoAI:1b,Health:20f}
```

Check health:

```text
/data get entity @e[type=minecraft:zombie,limit=1,sort=nearest] Health
```

Hit once with the Apprentice Sword after the attack cooldown is ready, then check health again.

Expected: target health decreases more than an unclassed or wrong-weapon hit. Exact value may vary with vanilla attack cooldown and critical-hit state, but the RPG bonus path must be observable.

- [ ] **Step 6: Verify level-up updates max health and damage**

Run:

```text
/rpg addxp 250
/rpg stats
/attribute @s minecraft:max_health get
```

Expected includes:

```text
Level: 2
STR: 8
VIT: 6
Max Health: 32
```

Attribute command should show `32` or `32.0`.

## Task 9: Manual Mage Verification

**Files:**

- Modify: no source files unless manual verification finds a bug

- [ ] **Step 1: Use a fresh player state**

Use a new test world, a fresh player profile, or clear only the test world's player data after confirming it is disposable. Do not delete source code.

- [ ] **Step 2: Choose Mage**

Run:

```text
/rpg class choose mage
/rpg stats
```

Expected includes:

```text
Class: Mage
INT: 5
VIT: 2
Max Health: 24
```

- [ ] **Step 3: Verify real max health**

Run:

```text
/attribute @s minecraft:max_health get
```

Expected: the value is `24` or `24.0`.

- [ ] **Step 4: Get staff**

Run:

```text
/rpg weapon
/rpg weapon give
```

Expected includes:

```text
Class Weapon: Apprentice Staff
Received class weapon: Apprentice Staff
```

Hold the Apprentice Staff and run:

```text
/rpg stats
```

Expected includes:

```text
Held Weapon: Staff
Correct Weapon: yes
```

- [ ] **Step 5: Verify wrong weapon gives no RPG bonus**

Hold Apprentice Sword as Mage, then run:

```text
/rpg stats
```

Expected includes:

```text
Held Weapon: Sword
Correct Weapon: no
```

Damage with the wrong weapon should not receive the Mage magic bonus.

## Task 10: Manual Persistence And Death Verification

**Files:**

- Modify: no source files unless manual verification finds a bug

- [ ] **Step 1: Verify after leaving and rejoining**

With a selected class and class weapon, leave and rejoin the world.

Run:

```text
/rpg class
/rpg stats
/attribute @s minecraft:max_health get
```

Expected:

- class persisted
- level and XP persisted
- real max health was re-applied after login

- [ ] **Step 2: Verify after death**

Run:

```text
/kill @s
```

Respawn, then run:

```text
/rpg class
/rpg stats
/attribute @s minecraft:max_health get
```

Expected:

- class persisted
- level and XP persisted
- real max health was re-applied after respawn

## Task 11: Update Documentation After Implementation

**Files:**

- Modify: `README.md`
- Modify: `rpgcore/README.md`
- Modify: `docs/project-brief.md`
- Modify: `docs/project-journal.md`
- Modify: `docs/plans/README.md`
- Modify: `docs/code-walkthrough.md`
- Modify: `docs/code-walkthrough.html`

- [ ] **Step 1: Update README current status**

In `README.md`, add Phase 3 after the Phase 2 status line:

```text
- **Phase 3: 已完成** (<implementation date>) - 职业武器、真实最大生命值和职业伤害加成
```

Also update the read-first list to include:

```text
docs/design/rpgcore-phase-3-combat-weapons.md
docs/plans/phase-3-combat-weapons-implementation-plan.md
```

- [ ] **Step 2: Update rpgcore README**

Add:

```text
- Starter class weapons: Apprentice Sword and Apprentice Staff.
- RPG max health applied to real player max health.
- RPG damage bonus applied when attacking non-player living targets with the correct class weapon.
```

- [ ] **Step 3: Append project journal entry**

Append a dated entry summarizing:

- added starter class weapons
- added real max health application
- added RPG damage bonus
- added `/rpg weapon` and `/rpg weapon give`
- verification results
- remaining non-goals

- [ ] **Step 4: Update project brief**

Change Phase 3 from planned to completed and keep future phases scoped to later work.

- [ ] **Step 5: Update plans README**

Add:

```text
- `phase-3-combat-weapons-implementation-plan.md`: Add starter class weapons, real max health, and RPG damage bonuses.
```

- [ ] **Step 6: Update code walkthrough**

Update `docs/code-walkthrough.md` and `docs/code-walkthrough.html` to include Phase 3 modules and behavior.

- [ ] **Step 7: Commit documentation updates**

Run:

```bash
cd /Users/awang-lu/Projects/MC-Projects
git add README.md rpgcore/README.md docs/project-brief.md docs/project-journal.md docs/plans/README.md docs/code-walkthrough.md docs/code-walkthrough.html
git commit -m "docs: record RPGCore phase 3 implementation"
```

Expected: commit succeeds.

## Final Acceptance Checklist

Phase 3 is complete only when all are true:

1. `./gradlew test --rerun-tasks` succeeds.
2. `./gradlew clean build` succeeds.
3. `rpgcore:apprentice_sword` exists and renders.
4. `rpgcore:apprentice_staff` exists and renders.
5. `/rpg level` still works.
6. `/rpg addxp <amount>` still works for game masters.
7. `/rpg class` still works.
8. `/rpg stats` shows held weapon and correct weapon state.
9. `/rpg weapon` shows the expected class weapon.
10. `/rpg weapon give` gives Swordsman an Apprentice Sword.
11. `/rpg weapon give` gives Mage an Apprentice Staff.
12. `/rpg weapon give` fails clearly for players with no class.
13. Swordsman max health is applied to real player max health.
14. Mage max health is applied to real player max health.
15. Level-up updates real max health.
16. Correct Swordsman weapon applies physical attack bonus.
17. Correct Mage weapon applies magic attack bonus.
18. Wrong class weapon gives no RPG damage bonus.
19. Player targets get no RPG damage bonus.
20. Data persists after leaving/rejoining.
21. Data survives death and max health is re-applied after respawn.

## Common Mistakes To Avoid

- Do not store calculated health or attack values in `PlayerRpgData`.
- Do not make the max health modifier permanent.
- Do not use random UUIDs or unstable IDs for attribute modifiers.
- Do not apply RPG damage bonuses to player targets in Phase 3.
- Do not add magic projectiles or mana.
- Do not add recipes or loot tables yet.
- Do not replace existing commands.
- Do not remove existing tests.
- Do not use old `source.hasPermission(2)`.
- Do not create item resources only under `models/item`; 1.21.11 also needs client item files under `assets/rpgcore/items/`.
- Do not use outdated `ResourceLocation` examples if this project's mapped API expects `Identifier`.
