# RPGCore Phase 4 Active Skill And Mana Design

Date: 2026-08-03

## Objective

Phase 4 在 Phase 3 的职业、属性和职业武器基础上，加入第一个真正的主动技能闭环：

```text
魔法师选择职业
-> 领取学徒法杖
-> 右键学徒法杖
-> 检查职业、武器、法力和冷却
-> 找到前方敌对生物
-> 消耗法力并造成奥术攻击
-> 法力随时间恢复
-> /rpg stats 能看到当前法力和最大法力
```

这是一个学习用的垂直切片。它先验证“技能资源、施放条件、战斗结果、反馈和持久化”是否能一起工作，再扩展更多技能。

## Player-Facing Features

### 法力

法力是魔法师专属资源。玩家持久化保存 `currentMana` 和 `manaInitialized`，`maxMana` 是派生值，不写入存档：

```text
Mage:
  maxMana = 20 + intelligence * 5

Swordsman / None:
  maxMana = 0
```

`ManaService` 必须通过 `AttributeService.calculate(rpgClass, level).intelligence()` 取得智力，不能重新复制一份职业智力成长公式。

当前职业的示例值：

```text
None, level 1:
  intelligence = 0
  maxMana = 0

Swordsman, level 1:
  intelligence = 0
  maxMana = 0

Mage, level 1:
  intelligence = 5
  maxMana = 45
```

`currentMana` 需要持久化，这样玩家退出重进后不会无条件丢失已经消耗的法力。`manaInitialized` 用于明确区分旧存档和合法的 0 法力，不允许执行模型自行替换成 `currentMana == 0` 判断。

codec 字段和缺省值固定为：

```text
currentMana: optional int, default 0
manaInitialized: optional bool, default false
```

旧 Phase 1-3 存档缺少这两个字段时会得到 `currentMana = 0`、`manaInitialized = false`。登录后初始化到当前 `maxMana` 并将 `manaInitialized` 改为 `true`。Phase 4 存档中的 `currentMana = 0`、`manaInitialized = true` 表示法力确实已经耗尽，重新登录后必须继续保持 0。

法力规则：

- 初始化完成后，当前法力范围始终是 `0..maxMana`。
- `manaInitialized == false` 时，登录后把法力初始化为 `maxMana` 并设置为 `true`。
- `manaInitialized == true` 时，正常登录保留当前法力，只进行 `0..maxMana` 钳位。
- 玩家死亡重生后，法力恢复到 `maxMana`。
- 玩家升级后，法力恢复到新的 `maxMana`，便于立即测试新等级。
- 玩家首次选择职业后，法力恢复到新职业的 `maxMana`。
- 魔法师每 20 个服务器 tick 回复 1 点法力，不能超过 `maxMana`。
- 剑士和未选择职业的玩家固定显示 `0/0`，不进行无意义的法力回复。

### 第一技能：奥术飞弹

技能稳定 ID：`arcane_bolt`

玩家可见名称：`奥术飞弹`

施放方式：

- 仅能使用主手的 `rpgcore:apprentice_staff` 右键施放。
- 玩家职业必须是 `mage`。
- 技能只在服务器端执行实际逻辑。
- 冷却为 40 ticks，即 2 秒。
- 消耗 20 点法力。
- 技能基础伤害为 4.0。
- 额外的 `magicAttack` 继续沿用 Phase 3 的现有伤害管线，因此魔法师等级和智力会影响最终伤害。
- 目标必须是玩家前方 12 格内、视线夹角不超过 15 度且没有方块遮挡的敌对生物 `Enemy`。
- Phase 4 不允许主动技能伤害玩家，避免现在就引入 PvP 平衡问题。
- 找不到合法目标时不消耗法力，也不进入冷却。
- 法力不足、冷却中、职业不符或武器不符时不造成伤害。

技能是服务器端瞬间命中，不创建自定义 projectile entity。目标选择算法固定为：

1. 以玩家眼睛位置和标准化视线向量为基准。
2. 搜索玩家 12 格范围内的 `LivingEntity`。
3. 只保留存活、非玩家且实现 `Enemy` 的实体。
4. 玩家眼睛到目标包围盒中心的距离平方必须不超过 `144`。
5. 目标方向与视线向量的点积必须不小于 `cos(15 degrees)`，约为 `0.9659`。
6. `player.hasLineOfSight(target)` 必须为 `true`，墙后的目标不能命中。
7. 多个目标合法时选择距离玩家最近的一个。

技能伤害暂时使用当前 mappings 中能保留玩家来源的现有 player-attack damage source，并进入已有 `LivingDamageEvent.Pre` 管线。技能层只能提交 `4.0` 基础伤害，不能预先加上 `magicAttack`；Phase 3 的 `CombatEvents` 是唯一追加 `magicAttack` 的位置。

魔法师 1 级对无护甲目标的预期 RPG 伤害值：

```text
4.0 baseDamage + 2.5 magicAttack = 6.5
```

Phase 4 暂时接受该技能沿用现有 Minecraft 伤害与护甲规则。真正的 magic damage type 延后处理。damage source 必须保留施法玩家作为来源，保证技能击杀仍能进入现有击杀经验流程。

技能冷却使用 Minecraft 玩家自身的 item cooldown，持续 40 ticks，不写入 `PlayerRpgData`。重新登录会清除冷却，这是 Phase 4 明确接受的临时行为。

### 命令和反馈

保留所有已有命令，并更新 `/rpg stats`：

```text
/rpg stats
```

至少显示：

- 职业
- 等级和经验
- 力量、智力、体力
- 最大生命值、物理攻击、魔法攻击
- 当前法力 / 最大法力
- 手持武器和职业武器匹配状态

新增一个便于开发验证的命令：

```text
/rpg mana
```

它只显示当前法力和最大法力，不修改法力。不要添加给玩家补充法力的作弊命令；需要测试时可以通过重新登录、死亡重生或自然回复完成。

命令结果继续显示在聊天栏。施法失败信息显示在 action bar，重复点击时覆盖旧信息，避免刷屏。成功施法至少播放一个原版 Minecraft 声音并生成原版粒子反馈；不需要自定义资源或网络包。

玩家可见文本全部使用中文，例如：

```text
法力: 25/45
奥术飞弹 | 法力: 25/45
法力不足，无法施放奥术飞弹。
技能正在冷却中。
前方没有可攻击的目标。
```

命令、命令参数、技能 ID、物品 ID、Java 类名和设计专业术语保持英文。

## Required Architecture

保持 Minecraft 集成薄、公式和状态规则可测试：

| 模块 | 职责 | 是否依赖 Minecraft API |
|---|---|---|
| `PlayerRpgData` | 持久化 `currentMana` 和 `manaInitialized`，兼容旧字段缺失 | 否 |
| `ModAttachments` | 为 mana 字段扩展 codec | 是 |
| `ManaService` | 最大法力、消耗、回复、补满、范围钳位 | 否 |
| `SkillCastResult` | 固定技能成功和失败结果 | 否 |
| `SkillRules` | 检查职业、武器、冷却和法力条件 | 否 |
| `SkillService` | 搜索目标、扣除法力、添加冷却和造成伤害 | 是 |
| `MageStaffItem` | 接收右键并调用服务器技能逻辑 | 是 |
| `ManaEvents` | 登录、重生、升级后的初始化/补满和每秒回复 | 是 |
| `RpgCommands` | `/rpg stats` 法力字段和 `/rpg mana` | 是 |
| `RPGCore` | 注册新 item 行为和事件监听 | 是 |

实现必须保留以上职责边界，并使用以下新文件名：

```text
rpgcore/src/main/java/com/awang/rpgcore/mana/ManaService.java
rpgcore/src/main/java/com/awang/rpgcore/skill/SkillCastResult.java
rpgcore/src/main/java/com/awang/rpgcore/skill/SkillRules.java
rpgcore/src/main/java/com/awang/rpgcore/skill/SkillService.java
rpgcore/src/main/java/com/awang/rpgcore/item/MageStaffItem.java
rpgcore/src/main/java/com/awang/rpgcore/event/ManaEvents.java
```

不要把这些职责合并进 `RPGCore`、`RpgCommands`、`MageStaffItem` 或单个大型 service。Minecraft 实体搜索和伤害调用留在 `SkillService`；不依赖 Minecraft API 的施法条件留在 `SkillRules`。

## State And Persistence

`PlayerRpgData` 现有的旧构造函数和 `copy()` 行为必须继续可用。新增字段时：

- 保留现有四参数构造函数，避免破坏已有测试和代码。
- 增加包含 `currentMana` 和 `manaInitialized` 的构造路径。
- `copy()` 必须复制当前法力和 `manaInitialized`。
- `ModAttachments` 的 codec 必须使用 `currentMana = 0` 和 `manaInitialized = false` 作为 optional field 缺省值。
- 派生的 `maxMana` 不进入 `PlayerRpgData`，始终通过 `ManaService` 根据职业和等级计算。
- 不能使用静态 map 按 UUID 保存玩家法力。

`ManaService` 至少提供以下纯逻辑能力，方法名允许按 Java 命名习惯微调，但行为不能改变：

```text
maxMana(rpgClass, level) -> int
clamp(currentMana, maxMana) -> int
spend(data, amount) -> boolean
regenerate(data, amount)
refill(data)
isInitialized(data) -> boolean
```

`spend` 失败时不能修改法力。所有修改后都必须保持 `0..maxMana`。

技能施放结果固定为：

```java
public enum SkillCastResult {
    SUCCESS,
    WRONG_CLASS,
    WRONG_WEAPON,
    COOLDOWN,
    NOT_ENOUGH_MANA,
    NO_TARGET
}
```

客户端直接返回，不创建额外的结果值，也不修改任何服务端状态。

## Skill Execution Flow

```text
玩家右键学徒法杖
-> MageStaffItem.use
-> 服务端检查 main hand / mage / staff / cooldown / mana
-> 找到前方合法 Enemy
-> 消耗 20 mana
-> 添加 40 tick item cooldown
-> 使用玩家来源的 damage source 提交 4.0 基础伤害
-> Phase 3 damage event 追加一次 magicAttack
-> 播放原版声音和粒子，并在 action bar 显示中文反馈
```

固定的失败检查优先级：

1. 非服务端调用直接返回，不修改状态。
2. 不是魔法师时提示职业限制。
3. 不是正确职业武器时提示武器限制。
4. 冷却中时提示冷却。
5. 法力不足时提示法力不足。
6. 没有合法目标时提示目标问题。
7. 只有成功找到目标后才消耗法力并进入冷却。

找到合法目标后，本次施法即成立：先扣法力、添加冷却，再请求造成伤害。即使目标因为无敌帧或其他 Minecraft 规则没有实际掉血，本次施法仍然消耗法力和冷却。

若 NeoForge item interaction API 的返回值在当前版本与旧教程不同，必须以工程当前 mappings 和本地 NeoForge 源码为准，不要复制旧版本教程。

## Non Goals

Phase 4 不添加：

- 自定义武器模型、纹理或 Blockbench 资产
- 自定义 projectile entity
- 自定义 damage type
- 技能树、技能点、多个技能栏
- 剑士主动技能或复杂连招
- 法力 HUD、屏幕 UI、网络同步包
- Boss、地牢、任务、装备词条、掉落表或合成配方
- 武器耐久、武器限制或装备槽
- 配置文件、数据库、生产服务器打包
- PvP 技能伤害平衡
- 自定义粒子或声音资源；Phase 4 必须使用至少一种已有 Minecraft 声音和粒子作为成功施法反馈

## Acceptance Criteria

Phase 4 只有满足以下条件才算完成：

1. `./gradlew test --rerun-tasks` 成功。
2. `./gradlew clean build` 成功。
3. 现有 41 个 Phase 1-3 测试继续通过，且新增法力/技能纯逻辑测试通过。
4. 新玩家数据使用 `manaInitialized = false`，首次服务端登录后初始化并改为 `true`。
5. codec 能解码一个完全缺少 mana 字段的 Phase 3 数据对象，并在登录流程中初始化到正确上限。
6. codec 能 round-trip `currentMana = 0`、`manaInitialized = true`，重新登录不会错误补满。
7. `currentMana` 在正常退出重进后保留。
8. 玩家死亡重生后法力为当前最大法力。
9. 魔法师 1 级最大法力为 45；剑士和未选择职业为 0。
10. `/rpg stats` 显示当前法力 / 最大法力。
11. `/rpg mana` 显示当前法力 / 最大法力。
12. 魔法师手持学徒法杖右键敌对生物可以施放奥术飞弹。
13. 奥术飞弹成功时消耗 20 点法力并进入 40 tick item cooldown。
14. 法力不足时不造成伤害、不消耗负数法力、不进入冷却。
15. 冷却中不能重复造成伤害或重复扣法力。
16. 剑士不能使用奥术飞弹，错误职业不会扣法力。
17. 魔法师手持错误武器不能使用奥术飞弹，错误武器不会扣法力。
18. 没有合法目标时不扣法力、不进入冷却。
19. 技能不会主动伤害玩家。
20. 12 格以外、视线夹角超过 15 度、玩家背后或方块遮挡后的敌人不会被选中。
21. 多个目标合法时命中距离最近的目标。
22. 技能层只提交 4.0 基础伤害，`magicAttack` 只由 `CombatEvents` 追加一次。
23. 魔法师 1 级对无护甲目标的预期 RPG 伤害为 6.5，不是 9.0。
24. 技能击杀仍然把施法玩家识别为伤害来源并发放现有 RPG 击杀经验。
25. 魔法师法力每秒最多回复 1 点，并且不会超过最大法力。
26. 升级和职业选择后的最大法力变化正确，法力不会超过新上限。
27. 成功施法播放原版声音和粒子；施法失败信息显示在 action bar，而不是刷聊天栏。
28. 所有新玩家可见文本使用中文，命令和 ID 保持英文。
29. 没有加入自定义 UI、模型、技能树、Boss 或其他 Phase 4 非目标系统。

## Manual Verification

手动验证使用三个独立场景。当前职业不能重选，因此不要尝试在同一个玩家上先测试魔法师再改成剑士。

### 场景 A：魔法师

使用玩家或世界 A：

```text
/rpg class choose mage
/rpg weapon give
/rpg stats
/rpg mana
```

手持学徒法杖，对准僵尸或骷髅右键：

- 第一次右键应造成伤害、扣除 20 法力，并播放原版声音和粒子。
- 2 秒内再次右键不应重复造成伤害。
- 等待冷却结束后，法力不足时应失败且不造成伤害。
- 站在没有敌对生物的位置右键，不应扣法力。
- 把敌人放在墙后，不应命中或扣法力。
- 把敌人放在背后或视线夹角之外，不应命中或扣法力。
- 前方放置两个合法敌人，应命中距离更近的一个。

然后验证：

- 等待法力每秒恢复，确认不超过上限。
- `/rpg stats` 与 `/rpg mana` 数值一致。
- 退出并重进，确认正常退出前的当前法力保留。
- 死亡并重生，确认法力恢复满。
- 技能击杀敌人后，确认仍会获得现有 RPG 击杀经验。

### 场景 B：剑士

使用新的玩家或世界 B：

```text
/rpg class choose swordsman
/rpg weapon give
/rpg stats
/rpg mana
```

确认剑士显示 `0/0` 法力，学徒之剑不能施放奥术飞弹。即使通过创造模式获得学徒法杖，右键也应返回职业错误，不扣除任何资源。

### 场景 C：旧存档升级

使用一个从未包含 mana 字段的真实 Phase 3 世界或玩家数据启动 Phase 4：

- 世界必须能正常加载，不得出现 codec 错误。
- 原有等级、经验和职业必须保留。
- 魔法师首次登录后应得到当前最大法力并写入 `manaInitialized = true`。
- 再次登录时必须保留实际当前法力；合法的 0 法力不能被误判成旧存档。

## Next Phase

Phase 5 再根据实际手感选择方向：

- 剑士的第一个主动技能
- 第二个魔法技能和技能冷却管理
- 轻量级 HUD
- 武器限制、配方和掉落

不要在 Phase 4 实现阶段提前扩展这些内容。
