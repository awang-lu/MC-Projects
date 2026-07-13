# RPGCore 代码详解

> 面向 Java 和 Minecraft Mod 开发新人的详细代码讲解。
> 建议配合 `docs/design/rpgcore-phase-1-leveling.md` 一起阅读。

---

## 目录

1. [项目结构总览](#1-项目结构总览)
2. [关键概念速成](#2-关键概念速成)
3. [build.gradle 详解](#3-buildgradle-详解)
4. [neoforge.mods.toml 详解](#4-neoforgemodstoml-详解)
5. [RPGCore.java — Mod 入口](#5-rpgcorejava--mod-入口)
6. [PlayerRpgData.java — 玩家数据类](#6-playerrpgdatajava--玩家数据类)
7. [ModAttachments.java — 数据持久化](#7-modattachmentsjava--数据持久化)
8. [LevelingResult.java — 升级结果](#8-levelingresultjava--升级结果)
9. [LevelingService.java — 升级计算引擎](#9-levelingservicejava--升级计算引擎)
10. [RpgCommands.java — 命令注册](#10-rpgcommandsjava--命令注册)
11. [KillRewardEvents.java — 击杀奖励](#11-killrewardeventsjava--击杀奖励)
12. [测试文件详解](#12-测试文件详解)
13. [数据流全景](#13-数据流全景)

---

## 1. 项目结构总览

```
rpgcore/
  build.gradle                  ← Gradle 构建脚本（项目的"配方"）
  settings.gradle               ← Gradle 项目设置
  gradle.properties             ← 版本号和 Mod 属性
  src/
    main/
      java/com/awang/rpgcore/
        RPGCore.java            ← Mod 入口（NeoForge 首先加载这个类）
        data/
          PlayerRpgData.java    ← 一个玩家的 RPG 数据（等级、经验）
          ModAttachments.java   ← 告诉 NeoForge 如何保存/加载 RPG 数据
        leveling/
          LevelingResult.java   ← 加经验后的结果（不可变数据对象）
          LevelingService.java  ← 升级计算引擎（纯数学逻辑）
        command/
          RpgCommands.java      ← /rpg level 和 /rpg addxp 命令
        event/
          KillRewardEvents.java ← 监听生物死亡，发放经验
      resources/
        assets/rpgcore/lang/
          en_us.json            ← 英文翻译文件
      templates/META-INF/
        neoforge.mods.toml      ← Mod 元数据模板
    test/java/com/awang/rpgcore/
      data/
        PlayerRpgDataTest.java   ← PlayerRpgData 的单元测试
      leveling/
        LevelingServiceTest.java ← LevelingService 的单元测试
```

### 文件职责速查

| 文件 | 一句话 | 依赖 Minecraft API? |
|---|---|---|
| `RPGCore.java` | 告诉 NeoForge "我在这里"，注册所有功能 | 是 |
| `PlayerRpgData.java` | 存 level / xp / totalXp 三个数字 | **否**（纯 Java） |
| `ModAttachments.java` | 让数据能在玩家退出后保存、死亡后保留 | 是 |
| `LevelingResult.java` | 加经验的返回值打包 | **否** |
| `LevelingService.java` | 计算升级逻辑 | **否**（纯数学） |
| `RpgCommands.java` | 处理 /rpg 命令 | 是 |
| `KillRewardEvents.java` | 检测击杀，发放 XP | 是 |

---

## 2. 关键概念速成

### 2.1 Gradle

```text
Gradle ≈ Java 世界的"包管理器 + 构建工具"

类比：如果你用过 JavaScript，Gradle 相当于 npm
                   Python，Gradle 相当于 pip + setuptools
                   C/C++，Gradle 相当于 CMake + 包管理器
```

Gradle 负责：
- 下载依赖（Minecraft 代码、NeoForge SDK、JUnit 测试框架）
- 编译 Java 文件 → .class 字节码
- 打包成 .jar（Java ARchive，相当于 .zip 但给 JVM 用的）
- 运行测试、启动游戏客户端、启动游戏服务器

### 2.2 NeoForge 和 Mod

```text
Minecraft（原版）→ 只加载自己的代码
Minecraft + NeoForge → 还会扫描 mods 文件夹，加载第三方 Mod

你的 Mod ≈ 一个 .jar 文件，放进 mods 文件夹后，
            NeoForge 在游戏启动时读取并运行你的代码
```

### 2.3 事件总线（Event Bus）

```text
事件总线 = 观察者模式 / 发布-订阅系统的实现

游戏里发生事情 → NeoForge "发布"一个事件
你的代码"订阅"感兴趣的事件 → 事件发生时你的代码被执行

例如：
  游戏里一个生物死了 → NeoForge 发布 LivingDeathEvent
  KillRewardEvents 订阅了这个事件 → 被调用
  你的代码检查：谁杀的？杀了什么？→ 决定是否给经验
```

NeoForge 有两条事件总线：

| 总线 | 用途 | 示例 |
|---|---|---|
| Mod 事件总线 (`IEventBus`) | Mod 加载、注册自己的东西 | 注册 Data Attachment |
| 游戏事件总线 (`NeoForge.EVENT_BUS`) | 游戏世界里的各种事件 | 生物死亡、命令注册 |

### 2.4 Data Attachment（数据附件）

```text
Data Attachment = 把一个自定义数据"贴"到 Minecraft 对象上

Minecraft 的玩家对象有自己的数据（血量、位置、背包…），
但不能直接加"RPG 等级"字段。

NeoForge 的 Data Attachment 提供了扩展机制：
  1. 定义一个"附件类型"（AttachmentType<PlayerRpgData>）
  2. 把附件类型注册到 NeoForge
  3. 以后任何地方都可以 player.getData(MY_ATTACHMENT) 来读/写
```

### 2.5 Codec（编解码器）

```text
Codec ≈ 序列化/反序列化系统

"序列化" = 把内存中的 Java 对象 → 可以存盘/传输的格式
"反序列化" = 反过来

Minecraft 使用 Mojang 的 Codec 系统：
  - 把你自定义的类（PlayerRpgData）→ NBT 格式存到磁盘
  - 读取存档时，NBT 格式 → PlayerRpgData 对象

我们的 Codec 定义了三件事：
  "level" 字段 → 默认值 1，整数
  "xp" 字段    → 默认值 0，整数
  "totalXp" 字段 → 默认值 0，整数
```

### 2.6 Brigadier 命令系统

```text
Brigadier = Minecraft 使用的命令框架

一个命令由"节点树"构成：
  /rpg                     ← "rpg" 字面量节点
    ├── level              ← "level" 字面量子节点
    └── addxp              ← "addxp" 字面量子节点
         └── <amount>      ← amount 参数（整数，必须 >= 1）

.requires()  → 权限检查（谁能用这个命令）
.executes()  → 命令执行时调用的函数
```

---

## 3. build.gradle 详解

```groovy
plugins {
    id 'java-library'                         // 告诉 Gradle：这是 Java 项目
    id 'maven-publish'                        // 可以发布到 Maven 仓库
    id 'net.neoforged.moddev' version '2.0.141'  // NeoForge Mod 开发插件（核心）
    id 'idea'                                 // 生成 IntelliJ IDEA 项目文件
}
```

**ModDevGradle（MDG）** 是最重要的插件。它做了很多脏活：
- 下载 NeoForge SDK（包含反编译的 Minecraft 源码）
- 配置编译时的类路径（让代码能引用 Minecraft 类）
- 设置 `runClient`、`runServer` 等运行配置

```groovy
java.toolchain.languageVersion = JavaLanguageVersion.of(21)
```

这条的意思是：**编译时用 Java 21 作为目标版本**。注意，你开发用的 JDK 是 25，但编译出来的 .class 文件兼容 Java 21。这是因为 Mojang 给 Minecraft 玩家分发的是 Java 21 运行时。

```groovy
repositories {
    mavenCentral()    // JUnit 测试框架从 Maven Central 下载
}
```

```groovy
dependencies {
    testImplementation platform("org.junit:junit-bom:5.11.4")
    // BOM = Bill of Materials，统一管理 JUnit 各模块的版本号
    testImplementation "org.junit.jupiter:junit-jupiter"
    // JUnit Jupiter = JUnit 5 的测试引擎
    testRuntimeOnly "org.junit.platform:junit-platform-launcher"
    // Gradle 9.x 必须显式加上 launcher，否则测试跑不起来
}
```

- `testImplementation` = 这个依赖只在**编译测试代码**时需要
- `testRuntimeOnly` = 这个依赖只在**运行测试**时需要

```groovy
test {
    useJUnitPlatform()   // 启用 JUnit 5 平台
}
```

### Gradle 工作目录

Gradle 的 daemon（后台进程）缓存目录是 `~/.gradle/caches/`。Minecraft 依赖的缓存也在这里，所以首次 build 很慢（下载 200MB+），之后都是秒级。

---

## 4. neoforge.mods.toml 详解

这个文件是 **Mod 的"身份证"**，NeoForge 加载 Mod 时首先读这个文件。

```toml
[[mods]]
modId="${mod_id}"              # "rpgcore" — Mod 的唯一标识符
version="${mod_version}"       # "1.0.0"
displayName="${mod_name}"      # "RPGCore" — 在游戏 Mod 列表中显示的名字
description='''...'''           # 描述文本
```

`${...}` 是**变量占位符**。构建时，Gradle 的 `generateModMetadata` 任务会用 `gradle.properties` 里的值替换它们，生成最终的 TOML 文件。

```toml
[[dependencies.${mod_id}]]
    modId="neoforge"
    type="required"
    versionRange="[21.11.42,)"
```

这一段的意思是：**RPGCore 依赖 NeoForge**（版本 >= 21.11.42）。

```toml
[[dependencies.${mod_id}]]
    modId="minecraft"
    type="required"
    versionRange="[1.21.11]"
```

这一段的意思是：**RPGCore 只能运行在 Minecraft 1.21.11 上**（精确版本匹配）。

---

## 5. RPGCore.java — Mod 入口

```java
package com.awang.rpgcore;
```

`com.awang.rpgcore` 是我们的 Java 包名。Java 的包名惯例是用域名的倒序（awang.rpgcore），再在前面加上顶级域。这里 `com` 是虚构的但符合惯例。

```java
@Mod(RPGCore.MOD_ID)
```

`@Mod` 注解告诉 NeoForge：**这个类是一个 Mod 的入口**。参数 `"rpgcore"` 必须与 `neoforge.mods.toml` 里的 `modId` 完全一致。

```java
public static final String MOD_ID = "rpgcore";
```

定义一个常量。后面所有地方引用 mod ID 时都用 `RPGCore.MOD_ID`，而不是直接写字符串 `"rpgcore"`，这样如果要改名只改一处。

```java
public static final Logger LOGGER = LogUtils.getLogger();
```

日志记录器。`LogUtils.getLogger()` 是 NeoForge 提供的便捷方法，返回 SLF4J Logger。之后可以用 `LOGGER.info("消息")` 在控制台打印信息。

```java
public RPGCore(IEventBus modEventBus, ModContainer modContainer) {
```

这个是**构造函数**。NeoForge 在加载 Mod 时：
1. 发现 `@Mod` 注解
2. 创建 RPGCore 实例
3. 自动把 `IEventBus`（Mod 事件总线）和 `ModContainer`（Mod 容器信息）注入进来

```java
LOGGER.info("Loading RPGCore");
ModAttachments.register(modEventBus);                         // ①
NeoForge.EVENT_BUS.addListener(RpgCommands::register);       // ②
NeoForge.EVENT_BUS.addListener(KillRewardEvents::onLivingDeath); // ③
```

三行代码分别做了三件事：

① **注册 Data Attachment**：把 `PlayerRpgData` 的附件类型注册到 NeoForge，这样以后玩家的存档里就会自动保存 RPG 数据。

② **注册命令**：告诉 NeoForge "当 `RegisterCommandsEvent` 事件发生时，调用 `RpgCommands.register()`"。`RpgCommands::register` 是 Java 8 的方法引用语法，等价于 `event -> RpgCommands.register(event)`。

③ **注册击杀事件**：告诉 NeoForge "当 `LivingDeathEvent` 事件发生时，调用 `KillRewardEvents.onLivingDeath()`"。

### 关键理解

**RPGCore 的构造函数只在 Mod 加载时执行一次**（游戏启动时）。它不处理游戏逻辑，只负责"注册"——告诉 NeoForge 我们有哪些功能，什么事件触发什么代码。

---

## 6. PlayerRpgData.java — 玩家数据类

这是最"纯"的一个类——不依赖任何 Minecraft 代码，完全是标准 Java。

```java
public class PlayerRpgData {
    private int level;
    private int xp;
    private int totalXp;
```

三个字段都声明为 `private`，外部不能直接访问，必须通过方法。这叫**封装**，是 Java 编程的基本原则。

```java
public PlayerRpgData() {
    this(1, 0, 0);
}
```

无参构造函数。新玩家数据：1 级，0 当前经验，0 累计经验。`this(1, 0, 0)` 调用下面的三参构造函数来避免代码重复。

```java
public PlayerRpgData(int level, int xp, int totalXp) {
    setLevel(level);
    setXp(xp);
    setTotalXp(totalXp);
}
```

三参构造函数。注意它调用 setter 而不是直接赋值——因为 setter 里有钳位逻辑。

```java
public int level() { return level; }
public int xp() { return xp; }
public int totalXp() { return totalXp; }
```

这些方法叫 **getter**（访问器）。命名用了 `level()` 而不是 `getLevel()`——这是 Java 14+ record 风格，也是 Mojang 的编码风格。

```java
public void setLevel(int level) {
    this.level = Math.max(1, level);
}
```

**钳位（clamping）**：`Math.max(1, level)` 确保 level 永远不会小于 1。如果有人错误地传入了 `-5`，实际会被修正为 `1`。

```java
public void setXp(int xp) {
    this.xp = Math.max(0, xp);
}
```

经验值不能为负。

```java
public PlayerRpgData copy() {
    return new PlayerRpgData(level, xp, totalXp);
}
```

**深拷贝**：创建一个新的独立对象，值和原对象相同。这很重要——如果直接赋值引用（`data2 = data1`），修改 data2 也会影响 data1。`copy()` 保证两者独立。

---

## 7. ModAttachments.java — 数据持久化

这个类负责告诉 NeoForge **如何保存和加载 RPG 数据**。

```java
public final class ModAttachments {
    private ModAttachments() {}
```

`final class` = 不能被继承。`private` 构造函数 = 不能从外部创建实例。这是一个**工具类**，所有方法都是 static 的，不需要实例化。

```java
private static final MapCodec<PlayerRpgData> PLAYER_RPG_DATA_CODEC =
    RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.INT.optionalFieldOf("level", 1).forGetter(PlayerRpgData::level),
        Codec.INT.optionalFieldOf("xp", 0).forGetter(PlayerRpgData::xp),
        Codec.INT.optionalFieldOf("totalXp", 0).forGetter(PlayerRpgData::totalXp)
    ).apply(instance, PlayerRpgData::new));
```

这一段定义了 **Codec**。把它拆开来看：

```text
RecordCodecBuilder.mapCodec(instance ->     ← 开始构建一个"记录编解码器"
    instance.group(                          ← "一组"字段
        Codec.INT                            ← 这个字段是整数类型
          .optionalFieldOf("level", 1)       ← NBT 里的名字是"level"，默认值 1
          .forGetter(PlayerRpgData::level)   ← 序列化时怎么读这个字段
    ).apply(instance, PlayerRpgData::new)    ← 反序列化时怎么创建对象
)
```

**序列化过程**（保存存档时）：
```text
PlayerRpgData(level=5, xp=80, totalXp=480)
    ↓ Codec
NBT: {level: 5, xp: 80, totalXp: 480}
    ↓ 写到 level.dat
磁盘文件
```

**反序列化过程**（加载存档时）：
```text
磁盘文件
    ↓ 读取 NBT
NBT: {level: 5, xp: 80, totalXp: 480}
    ↓ Codec
PlayerRpgData(level=5, xp=80, totalXp=480)
```

```java
private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
    DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, RPGCore.MOD_ID);
```

`DeferredRegister` = NeoForge 的"延迟注册"机制。注册不是在代码编译时发生的，而是在适当的时候（NeoForge 的注册事件触发时）批量执行。这避免了时序问题。

```java
public static final Supplier<AttachmentType<PlayerRpgData>> PLAYER_RPG_DATA =
    ATTACHMENT_TYPES.register("player_rpg_data",
        () -> AttachmentType.builder(PlayerRpgData::new)  // 默认值工厂
                .serialize(PLAYER_RPG_DATA_CODEC)         // 用 CODEC 序列化
                .copyOnDeath()                            // 玩家死亡时复制数据
                .build());
```

逐行解释：

- `Supplier<AttachmentType<PlayerRpgData>>` = 一个"供应商"，调用 `.get()` 就得到 `AttachmentType`
- `"player_rpg_data"` = 注册名（在 NeoForge 内部唯一）
- `AttachmentType.builder(PlayerRpgData::new)` = 新玩家的默认数据（1 级 0 经验）
- `.serialize(PLAYER_RPG_DATA_CODEC)` = 用上面定义的 CODEC 来序列化
- `.copyOnDeath()` = **关键**：玩家死亡时，Minecraft 会创建一个新的玩家实体。`copyOnDeath()` 确保 RPG 数据从旧实体复制到新实体，不会丢失

```java
public static void register(IEventBus modEventBus) {
    ATTACHMENT_TYPES.register(modEventBus);
}
```

在 Mod 加载时调用，把 `ATTACHMENT_TYPES` 注册到 Mod 事件总线。

---

## 8. LevelingResult.java — 升级结果

```java
public record LevelingResult(
        int xpAdded,        // 本次加了多少经验
        int oldLevel,       // 加之前的等级
        int newLevel,       // 加之后的等级
        int oldXp,          // 加之前的当前经验
        int newXp,          // 加之后的当前经验
        int totalXp,        // 累计总经验
        boolean leveledUp   // 是否升级了
) { }
```

这是 Java 14 引入的 **record**。可以理解为"不可变的纯数据类"——等价于：
- 所有字段自动是 `private final`
- 自动生成构造函数、getter（如 `xpAdded()`）、`equals()`、`hashCode()`、`toString()`
- **不能修改**（创建后不可变）

为什么用 record？因为这个类的唯一目的就是把一组数据从 `addXp()` 方法返回给调用方。不可变保证调用方不会意外修改结果。

---

## 9. LevelingService.java — 升级计算引擎

```java
private static final int XP_PER_LEVEL_MULTIPLIER = 100;
```

经验乘数。每级需要的经验 = 100 × 当前等级。这是一个**常量**，用 `static final` 声明。

```java
public static int requiredXpForLevel(int level) {
    return XP_PER_LEVEL_MULTIPLIER * Math.max(1, level);
}
```

计算升级到下一级需要的经验。

```text
Math.max(1, level) 确保即使传入 0 或负数，也按 1 级计算
```

| 当前等级 | requiredXp |
|---|---|
| 1 | 100 |
| 2 | 200 |
| 5 | 500 |
| 10 | 1000 |

### addXp 方法（核心逻辑）

```java
public static LevelingResult addXp(PlayerRpgData data, int amount) {
    int oldLevel = data.level();    // 记录加之前的等级
    int oldXp = data.xp();          // 记录加之前的经验

    if (amount <= 0) {              // 无效输入 → 什么都不做
        return new LevelingResult(0, oldLevel, oldLevel,
                                   oldXp, oldXp, data.totalXp(), false);
    }
```

**防御式编程**：先处理特殊情况（amount <= 0），直接返回"无变化"结果。

```java
    int newXp = data.xp() + amount;         // 加经验
    int newTotalXp = data.totalXp() + amount;
    int newLevel = data.level();

    while (newXp >= requiredXpForLevel(newLevel)) {
        newXp -= requiredXpForLevel(newLevel);   // 扣除升级所需经验
        newLevel++;                               // 升一级
    }
```

**升级循环**：这是整个 mod 最核心的算法。

```text
假设玩家当前：level=1, xp=50
调用 addXp(data, 250):

newXp = 50 + 250 = 300
newLevel = 1

第 1 轮循环：newXp(300) >= requiredXpForLevel(1)=100? ✓
  newXp = 300 - 100 = 200
  newLevel = 2

第 2 轮循环：newXp(200) >= requiredXpForLevel(2)=200? ✓
  newXp = 200 - 200 = 0
  newLevel = 3

第 3 轮循环：newXp(0) >= requiredXpForLevel(3)=300? ✗
  循环结束

最终：level=3, xp=0, totalXp=300
等级从 1 升到 3，经验刚好用完
```

这个 while 循环保证了：
- 一次可以升多级（如 `/rpg addxp 1000` 可以连升）
- 升级后剩余经验正确累积（不会丢失）

```java
    data.setLevel(newLevel);
    data.setXp(newXp);
    data.setTotalXp(newTotalXp);
```

把计算结果写回玩家数据对象。注意 `PlayerRpgData` 是可变的——这些 setter 直接修改对象内部状态。

```java
    return new LevelingResult(amount, oldLevel, newLevel, oldXp, newXp,
                               newTotalXp, newLevel > oldLevel);
```

返回不可变的 `LevelingResult`，包含所有结果信息，供调用方（命令、事件处理器）使用。

### feedbackText 方法

```java
public static String feedbackText(LevelingResult result) {
    if (result.leveledUp()) {
        return "RPG Level Up! " + result.oldLevel() + " -> " + result.newLevel();
    }
    return "+" + result.xpAdded() + " RPG XP";
}
```

| 场景 | 输出 |
|---|---|
| 加了 10 XP，没升级 | `+10 RPG XP` |
| 加了 250 XP，从 1 升到 2 | `RPG Level Up! 1 -> 2` |

---

## 10. RpgCommands.java — 命令注册

```java
public static void register(RegisterCommandsEvent event) {
    event.getDispatcher().register(
        Commands.literal("rpg")
```

`Commands.literal("rpg")` = 创建一个名为 `rpg` 的命令字面量节点。`literal` 意味着它**必须完全匹配字符串 "rpg"**，不是参数。

```java
            .then(Commands.literal("level")
                    .executes(context -> showLevel(context.getSource())))
```

`.then()` = 在这个节点下添加子命令。这段创建了 `/rpg level`。

```text
命令树结构：
  rpg                              ← 根节点
  ├── level                        ← 子节点  
  │   └── executes → showLevel()   ← 执行时调用 showLevel
  └── addxp                        ← 子节点
      └── <amount>                 ← 参数（> 0 的整数）
          └── executes → addXp()   ← 执行时调用 addXp
```

```java
            .then(Commands.literal("addxp")
                    .requires(source -> source.permissions()
                            .hasPermission(
                                new Permission.HasCommandLevel(
                                    PermissionLevel.GAMEMASTERS)))
```

`.requires()` = **权限检查**。只有满足条件的命令源才能看到/执行此命令。

```text
PermissionLevel 五个级别：
  ALL(0)           → 所有玩家
  MODERATORS(1)    → 管理员
  GAMEMASTERS(2)   → 游戏管理员（相当于旧版的 op）
  ADMINS(3)        → 服务器管理员
  OWNERS(4)        → 服主

GAMEMASTERS 对应旧版的 hasPermission(2)，即 operator 级别
```

> **API 变更**：Minecraft 1.21.5 之前是 `source.hasPermission(2)`，现在是 `source.permissions().hasPermission(...)`。

```java
                    .then(Commands.argument("amount",
                            IntegerArgumentType.integer(1))
```

`Commands.argument("amount", IntegerArgumentType.integer(1))` = `amount` 是一个整数参数，最小值为 1。如果有人输入 `/rpg addxp 0` 或 `/rpg addxp -5`，Minecraft 会自动拒绝并显示错误。

### showLevel 方法

```java
private static int showLevel(CommandSourceStack source)
        throws CommandSyntaxException {
    ServerPlayer player = source.getPlayerOrException();
```

`source.getPlayerOrException()` = 获取执行命令的玩家。如果命令来自命令方块或服务器控制台（不是玩家），抛出异常。这保证了只有玩家才能查看自己的 RPG 数据。

```java
    PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
```

**这是整个 Data Attachment 系统的核心用法**：`player.getData(ATTACHMENT)` 从玩家身上取出 RPG 数据。`ModAttachments.PLAYER_RPG_DATA.get()` 返回 `AttachmentType<PlayerRpgData>`。

```java
    int requiredXp = LevelingService.requiredXpForLevel(data.level());

    source.sendSuccess(() -> Component.literal(
            "Level: " + data.level()
                    + " | XP: " + data.xp() + "/" + requiredXp
                    + " | Total XP: " + data.totalXp()
    ), false);
```

- `Component.literal(...)` = 创建一个纯文本聊天消息
- `() -> Component.literal(...)` = Lambda 表达式（延迟执行，只在需要显示时才构造消息）
- `sendSuccess(msg, false)` = 发送成功消息。`false` = 只显示给命令执行者，不广播给所有人

输出示例：`Level: 2 | XP: 150/200 | Total XP: 250`

### addXp 方法

```java
    source.sendSuccess(() -> Component.literal(
            LevelingService.feedbackText(result)), true);
```

注意这里的第三个参数是 `true` ——这表示消息会**广播给服务器里所有人**。当有人升级时，所有人都能看到。

---

## 11. KillRewardEvents.java — 击杀奖励

```java
public static void onLivingDeath(LivingDeathEvent event) {
```

这个方法在**任何生物死亡时**被调用（僵尸、骷髅、玩家、牛、羊……一切生物）。

```java
    if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
        return;
    }
```

第一道关卡：**杀手必须是玩家**。这段代码做了三件事：
1. `event.getSource()` → 伤害来源
2. `.getEntity()` → 造成伤害的实体
3. `instanceof ServerPlayer player` → 检查是不是服务端玩家，如果是就赋值给变量 `player`

`instanceof` 的模式匹配（Java 16+）：以前要写两行，现在一行搞定。

```java
    LivingEntity defeated = event.getEntity();
    if (defeated instanceof Player) {
        return;
    }
```

第二道关卡：**死者不能是玩家**。击杀玩家不给经验。

```java
    if (!(defeated instanceof Enemy)) {
        return;
    }
```

第三道关卡：**死者必须是敌对生物**。`Enemy` 是一个标记接口（没有任何方法的接口），所有"敌对"生物（僵尸、骷髅、苦力怕、末影人等）都实现了它。

> **API 变更**：Minecraft 1.21.5 之前 `Enemy` 在 `net.minecraft.world.entity.Enemy`，现在在 `net.minecraft.world.entity.monster.Enemy`。

```java
    PlayerRpgData data = player.getData(ModAttachments.PLAYER_RPG_DATA);
    LevelingResult result = LevelingService.addXp(data, HOSTILE_MOB_XP_REWARD);
    player.sendSystemMessage(Component.literal(LevelingService.feedbackText(result)));
```

如果三个关卡都通过了，就发放 10 XP，并给玩家发送反馈消息。

### 三种 return 的设计意图

| 检查 | 不通过的情况 | 为什么不给经验 |
|---|---|---|
| 杀手是玩家？ | 摔死、烧死、被狼杀死 | 不是玩家击杀 |
| 死者不是玩家？ | PvP 击杀 | 不给击杀玩家的行为奖励 |
| 死者是敌对生物？ | 牛、羊、村民 | 不给杀被动生物的行为奖励 |

---

## 12. 测试文件详解

### 12.1 PlayerRpgDataTest.java

```java
class PlayerRpgDataTest {
    @Test
    void newDataStartsAtLevelOneWithZeroXp() {
        PlayerRpgData data = new PlayerRpgData();
        assertEquals(1, data.level());
        assertEquals(0, data.xp());
        assertEquals(0, data.totalXp());
    }
```

- `@Test` = 告诉 JUnit 这是一个测试方法
- `assertEquals(expected, actual)` = 断言：期望值 equals 实际值，不相等则测试失败

这个测试验证：创建新数据时，等级是 1，经验是 0。

```java
    @Test
    void constructorClampsInvalidValuesToSafeDefaults() {
        PlayerRpgData data = new PlayerRpgData(0, -5, -20);
        assertEquals(1, data.level());   // 0 被钳位为 1
        assertEquals(0, data.xp());      // -5 被钳位为 0
        assertEquals(0, data.totalXp()); // -20 被钳位为 0
    }
```

测试非法输入的处理：即使有人传了非法值，系统也不会崩溃。

```java
    @Test
    void copyReturnsIndependentDataWithSameValues() {
        PlayerRpgData original = new PlayerRpgData(4, 50, 650);
        PlayerRpgData copy = original.copy();

        copy.setLevel(8);       // 修改副本

        assertEquals(4, original.level());  // 原对象没变
        assertEquals(8, copy.level());      // 副本变了
    }
```

验证 `copy()` 返回的是独立对象，修改副本不影响原件。

### 12.2 LevelingServiceTest.java

5 个测试覆盖了升级系统的所有场景：

| 测试 | 场景 | 验证点 |
|---|---|---|
| `requiredXpIsOneHundredTimesCurrentLevel` | 计算阈值 | 1级→100, 2级→200, 5级→500 |
| `addingSmallXpDoesNotLevelUp` | 加 10 XP | 没升级，经验正确累加 |
| `addingEnoughXpLevelsOnceAndKeepsOverflowXp` | 加 250 XP（从 1 级） | 升到 2 级，多余 150 XP 保留 |
| `addingLargeXpCanLevelMultipleTimes` | 加 350 XP（从 1 级） | 连升到 3 级，剩余 50 XP |
| `addingZeroOrNegativeXpDoesNothing` | 加 0 或负数 | 什么都没变 |

---

## 13. 数据流全景

以下是一个玩家击杀一只僵尸的完整数据流：

```text
1. 玩家击杀僵尸
       ↓
2. NeoForge 发布 LivingDeathEvent
       ↓
3. KillRewardEvents.onLivingDeath() 被调用
       ↓
   ├── 检查杀手是 ServerPlayer? ✓
   ├── 检查死者不是 Player?    ✓
   └── 检查死者是 Enemy?       ✓ (僵尸实现了 Enemy 接口)
       ↓
4. player.getData(PLAYER_RPG_DATA)  ← 读取该玩家的 RPG 数据
       ↓
5. LevelingService.addXp(data, 10)  ← 调用升级引擎
       ↓
   ├── newXp = 当前xp + 10
   ├── totalXp += 10
   ├── while (newXp >= 100*当前level) → 可能升级
   ├── 更新 data 对象的三个字段（level, xp, totalXp）
   └── 返回 LevelingResult
       ↓
6. player.sendSystemMessage("+10 RPG XP")  ← 反馈给玩家
       ↓
7. 下次存档时 → Codec 把 data 序列化为 NBT → 写入 level.dat
   下次读档时 → Codec 把 NBT 反序列化回 PlayerRpgData
```

---

## 附录：Maven 坐标格式

在 `build.gradle` 和 Gradle 依赖管理中，依赖用 **Maven 坐标** 标识：

```text
格式：group:artifact:version

示例：
  org.junit.jupiter:junit-jupiter:5.11.4
  │                 │              └─ 版本号
  │                 └─ 工件名（具体是哪个包）
  └─ 组织标识（通常是域名的倒序）

  net.neoforged:neoforge:21.11.42
  │             │         └─ 版本（NeoForge 版本号）
  │             └─ 工件名
  └─ 组织（NeoForge 项目组）
```
