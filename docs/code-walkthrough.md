# RPGCore 代码详解

> 面向 Java 和 Minecraft Mod 开发新人的代码导览。
> 当前文档覆盖已实现的 Phase 1、Phase 2、Phase 3 和 Phase 4：等级、经验、职业、属性、武器、战斗、法力、主动技能和命令。Phase 4 代码已完成，手动验证待处理。

## 1. 项目结构总览

```text
rpgcore/
  build.gradle
  gradle.properties
  src/main/java/com/awang/rpgcore/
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
  src/main/resources/assets/rpgcore/
    items/
      apprentice_sword.json
      apprentice_staff.json
    lang/
      en_us.json
      zh_cn.json
    models/item/
      apprentice_sword.json
      apprentice_staff.json
  src/main/templates/META-INF/
    neoforge.mods.toml
  src/test/java/com/awang/rpgcore/
    attributes/
      AttributeServiceTest.java
      RpgHealthServiceTest.java
    combat/
      CombatServiceTest.java
    data/
      PlayerRpgDataTest.java
    leveling/
      LevelingServiceTest.java
    profession/
      RpgClassTest.java
    weapon/
      RpgWeaponRulesTest.java
```

## 2. 文件职责速查

| 文件 | 一句话 | 依赖 Minecraft API? |
|---|---|---|
| `RPGCore.java` | Mod 入口，注册 attachment、命令和事件监听 | 是 |
| `PlayerRpgData.java` | 保存玩家 RPG 数据：`level`、`xp`、`totalXp`、`rpgClass` | 否 |
| `ModAttachments.java` | 定义 NeoForge Data Attachment，让玩家 RPG 数据可存档、可死亡复制 | 是 |
| `LevelingService.java` | 计算加经验和升级 | 否 |
| `LevelingResult.java` | 表示一次加经验后的结果 | 否 |
| `RpgClass.java` | 定义 `none`、`swordsman`、`mage` 三种职业状态 | 否 |
| `AttributeService.java` | 根据职业和等级计算基础属性与派生属性 | 否 |
| `RpgAttributes.java` | 属性计算结果 record | 否 |
| `RpgHealthService.java` | 计算 RPG max health 的 attribute modifier 值 | 否 |
| `RpgPlayerAttributeApplier.java` | 把 RPG max health 应用到真实玩家属性 | 是 |
| `CombatService.java` | 计算 RPG 伤害加成 | 否 |
| `RpgCommands.java` | 注册 `/rpg` 命令树 | 是 |
| `CombatEvents.java` | 监听伤害事件并应用 RPG 伤害加成 | 是 |
| `KillRewardEvents.java` | 监听击杀敌对生物并发放 RPG 经验 | 是 |
| `ModItems.java` | 注册 `apprentice_sword` 和 `apprentice_staff` 物品 | 是 |
| `RpgWeaponType.java` | 武器类型枚举 `NONE`/`SWORD`/`STAFF` | 否 |
| `RpgWeaponRules.java` | 根据职业判断正确武器类型 | 否 |
| `RpgWeaponService.java` | 映射 ItemStack ↔ 武器类型，创建职业起始武器 | 是 |

## 3. Mod 入口

`RPGCore.java` 是 NeoForge 加载这个 Mod 时创建的入口类。

```java
@Mod(RPGCore.MOD_ID)
public class RPGCore {
    public static final String MOD_ID = "rpgcore";

    public RPGCore(IEventBus modEventBus, ModContainer modContainer) {
        ModAttachments.register(modEventBus);
        ModItems.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(RpgCommands::register);
        NeoForge.EVENT_BUS.addListener(KillRewardEvents::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(RpgPlayerAttributeApplier::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(RpgPlayerAttributeApplier::onPlayerRespawn);
        NeoForge.EVENT_BUS.addListener(CombatEvents::onLivingDamagePre);
    }
}
```

这里有两条事件总线：

| 总线 | 用途 |
|---|---|
| `modEventBus` | Mod 加载期注册内容，例如 Data Attachment、之后的物品注册 |
| `NeoForge.EVENT_BUS` | 游戏运行时事件，例如命令注册、生物死亡、之后的伤害事件 |

## 4. 玩家数据

`PlayerRpgData` 是纯 Java 类，不直接依赖 Minecraft。

当前字段：

```text
level
xp
totalXp
rpgClass
```

设计原则：

- `level` 最小为 1。
- `xp` 和 `totalXp` 最小为 0。
- `rpgClass` 缺省为 `RpgClass.NONE`。
- `copy()` 必须复制职业，保证死亡复制或数据拷贝不会丢职业。
- 只持久化基础状态，不持久化派生属性。

为什么不保存 `strength`、`intelligence`、`vitality`？

因为这些值可以从 `level + rpgClass` 计算出来。只保存最小状态可以减少存档迁移成本，也能让之后调整公式更容易。

## 5. Data Attachment

`ModAttachments` 用 NeoForge Data Attachment 把 `PlayerRpgData` 绑定到玩家身上。

核心点：

```java
Codec.STRING.optionalFieldOf("rpgClass", RpgClass.NONE.id())
```

这行让旧 Phase 1 存档也能加载。旧数据没有 `rpgClass` 字段时，会默认变成 `none`。

`copyOnDeath()` 很重要：玩家死亡后 Minecraft 会创建新的玩家实体，这个配置让 RPG 数据复制到新实体上，避免死亡丢等级或职业。

## 6. 等级系统

`LevelingService` 是纯 Java 计算服务。

当前公式：

```text
requiredXp = 100 * currentLevel
```

例子：

```text
level 1 -> 需要 100 经验
level 2 -> 需要 200 经验
level 5 -> 需要 500 经验
```

`addXp` 支持一次升多级，并保留溢出的当前经验。

```text
level=1, xp=0, addXp(350)
-> 扣 100 升到 2，剩 250
-> 扣 200 升到 3，剩 50
-> 结果：level=3, xp=50, totalXp=350
```

## 7. 职业系统

`RpgClass` 是职业枚举。

```text
NONE
  id: none
  playable: false

SWORDSMAN
  id: swordsman
  playable: true

MAGE
  id: mage
  playable: true
```

存档使用稳定小写 ID，而不是 enum 名称。这能降低以后重构 Java 名称时破坏存档的风险。

## 8. 属性系统

`AttributeService.calculate(rpgClass, level)` 根据职业和等级返回 `RpgAttributes`。

基础属性：

```text
strength
intelligence
vitality
```

派生属性：

```text
maxHealth = 20 + vitality * 2
physicalAttack = strength * 0.5
magicAttack = intelligence * 0.5
```

当前职业成长：

```text
Swordsman:
  strength = 5 + (level - 1) * 3
  intelligence = 0
  vitality = 4 + (level - 1) * 2

Mage:
  strength = 0
  intelligence = 5 + (level - 1) * 3
  vitality = 2 + (level - 1)

None:
  strength = 0
  intelligence = 0
  vitality = 0
```

Phase 2 只展示这些属性，还没有把它们应用到真实战斗或真实血量。Phase 3 会处理这一点。

## 9. 命令系统

`RpgCommands` 注册 `/rpg` 命令树。

```text
/rpg
  level
  stats
  class
    choose
      swordsman
      mage
  weapon
    give
  addxp <amount>
```

当前行为：

| 命令 | 行为 |
|---|---|
| `/rpg level` | 显示等级、当前经验、累计经验 |
| `/rpg stats` | 显示职业、等级、经验、属性和职业武器匹配状态 |
| `/rpg class` | 显示当前职业，如果没有职业则提示可选项 |
| `/rpg class choose swordsman` | 选择剑士 |
| `/rpg class choose mage` | 选择魔法师 |
| `/rpg addxp <amount>` | 给自己添加 RPG 经验，只有 game master 权限可用 |
| `/rpg weapon` | 显示当前职业对应的起始武器 |
| `/rpg weapon give` | 给予当前职业的起始武器 |

权限检查使用新 API：

```java
source.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS))
```

不要回退到旧教程里的 `source.hasPermission(2)`。

## 10. 击杀奖励

`KillRewardEvents.onLivingDeath` 监听生物死亡事件。

发 XP 的条件：

```text
伤害来源实体是 ServerPlayer
死者不是 Player
死者实现 net.minecraft.world.entity.monster.Enemy
```

通过后给玩家 10 RPG 经验，并显示升级或加经验反馈。

## 11. 测试

当前单元测试覆盖纯 Java 逻辑：

| 测试类 | 测试数量 | 覆盖内容 |
|---|---:|---|
| `PlayerRpgDataTest` | 8 | 默认值、钳位、职业存储、copy |
| `LevelingServiceTest` | 5 | XP 阈值、升级、溢出 XP、非法 XP |
| `RpgClassTest` | 4 | 稳定 ID、显示名、解析、可玩状态 |
| `AttributeServiceTest` | 6 | 职业属性、等级成长、等级钳位 |
| `RpgWeaponRulesTest` | 8 | 武器显示名、职业所需武器、正确/错误武器判断、null 处理 |
| `CombatServiceTest` | 7 | 伤害加成、错误武器、玩家目标、applyDamageBonus |
| `RpgHealthServiceTest` | 3 | 基础生命、高于基础、低于基础 |

总计 41 个测试。

常用验证命令：

```bash
cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --rerun-tasks
./gradlew clean build
```

## 12. 当前数据流

玩家击杀敌对生物时：

```text
LivingDeathEvent
-> KillRewardEvents.onLivingDeath
-> player.getData(ModAttachments.PLAYER_RPG_DATA)
-> LevelingService.addXp(data, 10)
-> 更新 level/xp/totalXp
-> 聊天栏反馈
-> 下次存档时通过 codec 写入玩家数据
```

玩家查看属性时：

```text
/rpg stats
-> 读取 PlayerRpgData
-> AttributeService.calculate(data.rpgClass(), data.level())
-> 显示职业、等级、经验、力量、智力、体力、最大生命值、物理攻击、魔法攻击、手持武器和职业武器匹配状态
```

玩家选择职业时：

```text
/rpg class choose swordsman 或 mage
-> 如果当前职业是 none，则写入 rpgClass
-> 如果已经选过职业，则拒绝改变
```

玩家造成伤害时：

```text
LivingDamageEvent.Pre
-> CombatEvents.onLivingDamagePre
-> RpgWeaponService.weaponTypeFor(player.getMainHandItem())
-> CombatService.applyDamageBonus(currentDamage, rpgClass, weaponType, level, targetIsPlayer)
-> event.setNewDamage(newDamage)
```

## 13. Phase 3 新增：生命值应用

`RpgPlayerAttributeApplier` 在四个时机把 RPG max health 写入真实玩家属性：

- 玩家登录时
- 玩家重生时
- 选择职业时
- 升级时

使用 transient attribute modifier，ID 为 `rpgcore:rpg_max_health`，公式为 `max(20, calculatedMaxHealth) - 20`。不存储到持久化数据中。

## 14. Phase 3 新增：伤害加成

`CombatEvents.onLivingDamagePre` 监听 `LivingDamageEvent.Pre`。

规则：
- 攻击者是 `ServerPlayer`
- 目标不是 Player 时，才应用 RPG 加成
- 手持正确职业武器时：剑士 + physicalAttack，法师 + magicAttack
- 错误武器或无职业：加成 0

## 15. Phase 3 新增：武器系统

`ModItems` 注册两个起始武器：`apprentice_sword` 和 `apprentice_staff`，使用 vanilla 纹理（iron_sword / blaze_rod）。

`RpgWeaponService` 连接物品和武器类型，`RpgWeaponRules` 判断正确武器。

`/rpg weapon` 显示职业武器名称，`/rpg weapon give` 给予对应武器。`/rpg stats` 新增“手持武器”和“职业武器匹配”字段。

## 16. 文案约定

玩家可见文本默认使用中文，例如命令反馈、聊天栏提示、错误信息和物品显示名。命令、命令参数、注册 ID、存档 ID、Java 名称和设计术语可以继续保持英文。

## 17. Phase 4 新增：法力系统

`ManaService` 是纯 Java 计算服务：`maxMana = 20 + intelligence * 5`（仅限魔法师）。

`ManaEvents` 处理法力生命周期：
- 登录时：未初始化则补满并标记，已初始化则钳位
- 重生时：补满
- 每 20 tick：魔法师回复 1 点法力

`/rpg stats` 新增”法力: current/max”字段，`/rpg mana` 显示当前法力。

## 18. Phase 4 新增：奥术飞弹

`SkillCastResult` 定义六种施法结果，`SkillRules` 实现固定优先级检查。

`SkillService.castArcaneBolt` 完整流程：
1. 检查职业（魔法师）、武器（学徒法杖）、冷却和法力
2. 搜索前方 12 格、15 度锥内最近的可见敌对生物
3. 消耗 20 法力、添加 40 tick 冷却
4. 提交 4.0 基础伤害（现有 `CombatEvents` 追加 `magicAttack`）
5. 播放原版附魔台声音和粒子

`MageStaffItem` 替换普通 `Item` 作为学徒法杖的实现类，接收右键调用。

失败反馈（中文 action bar）：职业错误、武器错误、冷却中、法力不足、无目标。

魔法师 1 级对无护甲目标预期伤害：4.0 + 2.5 = 6.5。

## 19. Phase 5 方向

Phase 5 候选方向：剑士主动技能、第二个法师技能、轻量级 HUD、武器限制与配方、或敌人强度缩放。
