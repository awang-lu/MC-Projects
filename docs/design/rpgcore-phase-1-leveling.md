# RPGCore Phase 1 Leveling Design

Date: 2026-06-23

## Objective

创建第一个 NeoForge Mod: `RPGCore`。第一阶段实现最小可玩 RPG 等级闭环：

```text
玩家击杀敌对生物
-> 获得 RPG XP
-> XP 达到阈值
-> 玩家 RPG 等级提升
-> 玩家收到反馈
-> 退出重进后数据仍然存在
```

这个阶段的目标是学习并建立可扩展的服务端 RPG 核心，而不是一次做完整 RPG 游戏。

## Non Goals

第一阶段明确不做：

- 职业系统
- 技能系统
- 自定义 UI
- 自定义怪物或 Boss
- 自定义物品、装备词条或套装
- 配置文件
- 数据库
- 多服务器同步
- 复杂平衡表
- 客户端专用显示层

## Technical Baseline

- Minecraft: 1.21.11
- NeoForge docs: 26.1
- Java: JDK 25
- Mod name: `RPGCore`
- Mod id: `rpgcore`
- Project directory: `rpgcore/`

Official references:

- NeoForged Getting Started: https://docs.neoforged.net/docs/gettingstarted/
- NeoForge Data Attachments: https://docs.neoforged.net/docs/datastorage/attachments/

## Architecture

First version should be split into small units:

```text
Mod Entry
  注册 NeoForge 事件、附件类型和命令。

Player RPG Data
  保存玩家 level、xp、totalXp。

Leveling Service
  提供 addXp、升级阈值、连续升级和反馈逻辑。

Kill Reward Event Handler
  监听实体死亡事件，判断击杀者和死亡目标，发放 XP。

RPG Commands
  提供 /rpg level 和 /rpg addxp <amount> 供测试。
```

每个单元都要有清楚边界。事件处理器只负责判断事件和调用服务，不要把所有升级逻辑写在事件方法里。

## Player Data

玩家 RPG 数据包含：

```text
level: int, default 1
xp: int, default 0
totalXp: int, default 0
```

要求：

- 数据绑定到玩家。
- 玩家死亡后不丢失。
- 玩家退出服务器后保存。
- 玩家重新进入后读取原值。

Preferred storage:

- 使用 NeoForge Data Attachments 保存玩家 RPG 数据。
- 附件必须有序列化能力，确保数据持久化。
- 如果使用实体附件，应处理玩家死亡复制。可以优先使用 `copyOnDeath`，如果 API 不适合，再使用 `PlayerEvent.Clone`。

## Leveling Rules

初始等级：

```text
level = 1
xp = 0
totalXp = 0
```

升级阈值：

```text
requiredXp = 100 * currentLevel
```

示例：

```text
level 1 -> 2 requires 100 XP
level 2 -> 3 requires 200 XP
level 3 -> 4 requires 300 XP
```

`addXp(player, amount)` 规则：

```text
1. Ignore amount <= 0.
2. xp += amount.
3. totalXp += amount.
4. While xp >= requiredXp:
   a. xp -= requiredXp.
   b. level += 1.
   c. Recalculate requiredXp for the new level.
5. If at least one level was gained, send a level-up message.
6. Otherwise send a gained-XP message.
```

The loop is required so `/rpg addxp 1000` can grant multiple levels correctly.

## Kill Reward Rules

Event:

```text
LivingDeathEvent or the correct NeoForge 1.21.11 equivalent event.
```

Reward flow:

```text
1. Get the killing entity from the damage source.
2. Continue only if killer is ServerPlayer.
3. Continue only if the dead entity is an enemy/monster.
4. Do not reward killing players.
5. Do not reward killing animals, villagers, passive mobs, or utility entities.
6. Give 10 RPG XP.
```

First version reward:

```text
hostile mob kill = 10 XP
```

If exact enemy-type API is unclear in 1.21.11, the implementation model must check NeoForge/Minecraft source or mappings instead of guessing.

## Commands

Add `/rpg` with two subcommands.

### `/rpg level`

Available to normal players.

Shows:

```text
Level: <level>
XP: <xp>/<requiredXp>
Total XP: <totalXp>
```

### `/rpg addxp <amount>`

Admin/test command.

Requirements:

- Requires operator permission.
- Applies XP to the command source if the source is a player.
- Rejects non-player command sources in phase 1.
- Rejects `amount <= 0`.

Expected use:

```text
/rpg addxp 250
```

This should be enough to test at least one level-up from level 1.

## Feedback

First version can use chat/system messages only.

On XP gain without level-up:

```text
+10 RPG XP
```

On level-up:

```text
RPG Level Up! <oldLevel> -> <newLevel>
```

If multiple levels are gained in one operation, show final result:

```text
RPG Level Up! <oldLevel> -> <newLevel>
```

Do not add custom UI, particles, sounds, overlays, or client networking in phase 1.

## Target File Tree

The exact package can be adjusted by the generated project, but the implementation should aim for a structure like:

```text
rpgcore/
  build.gradle
  gradle.properties
  settings.gradle
  src/main/java/.../rpgcore/
    RPGCore.java
    data/
      PlayerRpgData.java
      ModAttachments.java
    leveling/
      LevelingService.java
    event/
      KillRewardEvents.java
    command/
      RpgCommands.java
  src/main/resources/
    META-INF/neoforge.mods.toml
    pack.mcmeta
```

Do not put all logic in `RPGCore.java`.

## Verification Commands

From `rpgcore/`:

```bash
./gradlew build
./gradlew runClient
./gradlew runServer
```

Notes:

- The first Gradle run may take a long time because dependencies and Minecraft are downloaded.
- Dedicated server testing may require accepting EULA in the generated run directory.
- Development server testing may require setting `online-mode=false` in `server.properties` as described by NeoForged docs.

## Acceptance Criteria

Phase 1 is complete only when all are true:

1. `./gradlew build` succeeds.
2. `./gradlew runClient` starts a client with the mod loaded.
3. `./gradlew runServer` starts a dedicated server with the mod loaded after required EULA setup.
4. A player can run `/rpg level` and see default level 1 data.
5. An operator can run `/rpg addxp 250` and trigger level-up.
6. Killing an enemy mob grants exactly 10 RPG XP.
7. Killing a player does not grant XP.
8. Killing passive entities does not grant XP.
9. Player RPG data persists after leaving and rejoining.
10. Player RPG data is not lost on death.

## Common Pitfalls For Coding Models

- Do not create a plugin project. This is not Bukkit/Paper/Spigot.
- Do not use Fabric APIs.
- Do not write code for an older Forge version unless checked against NeoForge 26.1.
- Do not store player RPG data in a static map as the only storage. It will not persist correctly.
- Do not put client-only code in server event handlers.
- Do not assume killing any living entity should reward XP.
- Do not skip dedicated server testing. This project is for multiplayer server play.
- Do not add extra systems in phase 1. Keep职业, 技能, UI, 装备词条, Boss for later phases.
