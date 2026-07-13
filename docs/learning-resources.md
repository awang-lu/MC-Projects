# Minecraft Mod / Plugin 开发学习资源

> 中文 + 英文资源汇总，覆盖 NeoForge、Fabric、Paper/Spigot 插件开发。
> 最后更新：2026-07-13

---

## 目录

1. [先看哪个？—— 新人路线建议](#先看哪个--新人路线建议)
2. [NeoForge Mod 开发（我们正在用的）](#neoforge-mod-开发)
3. [Paper/Spigot 插件开发](#paperspigot-插件开发)
4. [Fabric Mod 开发](#fabric-mod-开发)
5. [Java 基础（如果还不够扎实）](#java-基础)
6. [技术对比速查](#技术对比速查)
7. [必备工具](#必备工具)
8. [社区与求助](#社区与求助)

---

## 先看哪个？—— 新人路线建议

```text
第一步：Java 基础
  └→ 如果还不熟悉 Java，先补基础（见"Java 基础"章节）

第二步：选一条路线深入
  ├→ Mod 开发 → NeoForge（你现在的方向）
  │   1. 先看 NeoForge 官方文档 Getting Started
  │   2. 跟着 Kaupenjoe 的视频教程动手做
  │   3. 遇到不懂的 API 查官方文档
  │
  └→ 插件开发 → Paper
      1. 先看 PaperMC 官方文档 Getting Started
      2. 跟着 Udemy 课程或 Paper 文档写的示例做
      3. 研究其他插件的源码
```

---

## NeoForge Mod 开发

> 你当前正在使用的技术栈。Minecraft 1.21.11 + NeoForge 26.1。

### 📘 官方文档（必读）

| 资源 | 语言 | 说明 |
|---|---|---|
| [NeoForge 官方文档](https://docs.neoforged.net/docs/gettingstarted/) | EN | 入门、注册系统、事件、数据存储、网络、UI、世界生成 |
| [NeoForge Data Attachments 文档](https://docs.neoforged.net/docs/datastorage/attachments/) | EN | 本项目 Phase 1 的核心数据持久化方案 |
| [NeoForge Events 文档](https://docs.neoforged.net/docs/concepts/events) | EN | 事件总线系统，Mod 与游戏交互的基础 |
| [NeoForge 源码仓库](https://github.com/neoforged/NeoForge) | - | 遇到 API 问题时直接看源码 |
| [ModDevGradle 文档](https://github.com/neoforged/ModDevGradle) | EN | Gradle 插件配置说明 |
| [NeoForge Mod Generator](https://neoforged.net/mod-generator/) | - | 在线生成 Mod 项目骨架 |

### 🎓 视频教程

#### Kaupenjoe — 最推荐的 NeoForge 教程（EN）

| 资源 | 费用 | 说明 |
|---|---|---|
| [YouTube 频道](https://youtube.com/@Kaupenjoe) | 免费 | 76K+ 订阅，NeoForge 26.X 系列 |
| [NeoForge 26.X Bundle 付费课程](https://courses.kaupenjoe.net/p/26-x-modding-bundle) | ~$70 | 250+ 节课、50+ 小时视频：物品/方块/工具/盔甲/方块实体/GUI/网络/世界生成/自定义生物/JEI 兼容 |
| [GitHub 教程源码](https://github.com/Tutorials-By-Kaupenjoe/NeoForge-Tutorial-26.X) | 免费 | 每节课的完整源码 |

#### DaggerSpell's NeoForge Modding Mastery — 大学式课程（EN）

- 网址：https://daggerspell.github.io/MinecraftModdingCourse/
- 免费，文字 + 实验 + 项目，四个学期覆盖从基础到专业开发

### 📺 中文视频教程（Bilibili）

| UP 主 | 链接 | 说明 |
|---|---|---|
| Besson 系列 | [BV1bbFazXE1V](https://www.bilibili.com/video/BV1bbFazXE1V/) | 21+ 集：环境搭建、物品、方块、战利品表、配方、数据生成、食物、燃料、工具、盔甲、作物 |
| 阿龙 系列 | [BV1AJNj6AEJf](https://www.bilibili.com/video/BV1AJNj6AEJf/) | 20+ 集：DataComponent 系统、方块实体、GUI、网络、Jade 集成，NeoForge 26.1.2 |

### 📝 中文文章

| 文章 | 地址 |
|---|---|
| 5步精通 NeoForge | https://blog.gitcode.com/cc86e103ddbacdbaba54796217f654b6.html |
| NeoForge vs Forge vs Fabric 对比 | https://www.mczfw.com/blog/10094.html |
| Mod 开发入门：需要哪些技能 | https://www.mczfw.com/blog/11039.html |

---

## Paper/Spigot 插件开发

> 如果你之后想做**纯服务端插件**（不需要客户端装 Mod），这是主流路线。

### 📘 官方文档

| 资源 | 语言 | 说明 |
|---|---|---|
| [PaperMC 开发者文档](https://docs.papermc.io/paper/dev/) | EN | 官方权威：项目搭建、plugin.yml、命令/事件/实体 API、GUI、配置、数据库、调试 |
| [PaperMC Getting Started](https://docs.papermc.io/paper/dev/getting-started/) | EN | 从零搭建开发环境 |
| [Spigot 官方文档](https://www.spigotmc.org/wiki/spigot/) | EN | 社区 wiki，覆盖基础 API |
| [Bukkit API Javadoc](https://hub.spigotmc.org/javadocs/bukkit/) | EN | API 参考 |

### 🎓 课程

| 资源 | 费用 | 说明 |
|---|---|---|
| [Udemy: Develop Minecraft Plugins (Java)](https://www.udemy.com/course/develop-minecraft-plugins-java-programming/) | 付费 | ⭐4.7（16,000+ 学生），从 Java 基础讲到 Spigot/Paper/Bukkit/BungeeCord |
| [无限课程站 免费版](https://www.infinitecourses.org/course/udemy-develop-minecraft-plugins) | 免费 | 同上课程的免费入口 |

### 📝 中文文章

| 文章 | 地址 |
|---|---|
| CSDN: Paper 插件开发实战（API 原理到架构设计） | [链接](https://blog.csdn.net/weixin_26757949/article/details/160751475) |

### ⚠️ 注意

> **不要用旧的 Bukkit/Spigot 教程**（2020 年以前的）。Paper API 已大幅更新。确保教程提到 **Paper API 1.20+** 或 **1.21+**。

---

## Fabric Mod 开发

> 另一个主流 Mod Loader，重量更轻、更新更快。适合客户端优化 Mod 和轻量内容 Mod。

| 资源 | 语言 | 说明 |
|---|---|---|
| [Fabric 官方文档](https://docs.fabricmc.net/) | EN | 入门、概念、Mixin 教程 |
| [Fabric Wiki 教程](https://wiki.fabricmc.net/tutorial:start) | EN | Step-by-step 教学 |
| [Fabric Wiki 中文教程](https://wiki.fabricmc.net/zh_cn:tutorial:start) | ZH | 同上，中文版 |
| [Fabric 示例 Mod 仓库](https://github.com/FabricMC/fabric-example-mod) | - | 用来生成新项目的模板 |
| [Fabric 项目生成器](https://fabricmc.net/develop/) | - | 在线生成项目骨架 |

---

## Java 基础

> 如果你觉得 Java 语法还不够扎实，建议先花时间补基础再看 Mod 开发教程。

### 免费资源

| 资源 | 语言 | 说明 |
|---|---|---|
| [廖雪峰 Java 教程](https://www.liaoxuefeng.com/wiki/1252599548343744) | ZH | 国内最推荐的中文 Java 教程，免费、全面、有在线练习 |
| [Oracle 官方 Java 教程](https://docs.oracle.com/javase/tutorial/) | EN | 权威但偏学术 |
| [W3Schools Java 教程](https://www.w3schools.com/java/) | EN | 入门友好，在线可跑代码 |
| [Codecademy Java](https://www.codecademy.com/learn/learn-java) | EN | 交互式学习，边学边写 |

### Mod 开发最重要的 Java 知识点

做 Minecraft Mod 开发，你需要重点掌握：

- 类（Class）、对象（Object）、接口（Interface）
- 继承（extends）和实现（implements）
- static vs 实例方法
- 泛型（如 `Supplier<AttachmentType<PlayerRpgData>>`）
- Lambda 表达式（如 `() -> Component.literal("...")`）
- 方法引用（如 `RpgCommands::register`）
- Record（Java 14+）
- instanceof 模式匹配（Java 16+）
- Maven/Gradle 坐标格式
- 序列化/反序列化概念

---

## 技术对比速查

| | NeoForge | Fabric | Paper/Spigot（插件） |
|---|---|---|---|
| **类型** | Mod（双端都装） | Mod（双端都装） | 插件（仅服务端） |
| **能加新物品/方块** | ✅ | ✅ | ❌（只能用原版物品模拟） |
| **能改机制** | ✅（任意层） | ✅（Mixin） | ✅（API 允许的范围内） |
| **学习曲线** | 中等 | 较陡（Mixin） | 较平缓 |
| **玩家需要装** | ✅ 客户端+服务端 | ✅ 客户端+服务端 | ❌ 仅服务端 |
| **适合场景** | 大型 RPG/机制 Mod | 客户端优化/轻量 Mod | 小游戏/管理/经济插件 |
| **本项目用** | ✅ | ❌ | ❌ |

---

## 必备工具

| 工具 | 用途 | 网址 |
|---|---|---|
| IntelliJ IDEA | Java IDE（社区版免费） | https://www.jetbrains.com/idea/download/ |
| Eclipse Temurin JDK | Java 运行/开发环境 | https://adoptium.net/ |
| MCP Mapping Viewer | 查看 Minecraft 类名/方法名映射 | https://linkie.shedaniel.dev/mappings |
| Modrinth | Mod 分发平台 | https://modrinth.com/ |
| CurseForge | Mod 分发平台 | https://www.curseforge.com/minecraft |

---

## 社区与求助

| 社区 | 语言 | 链接 |
|---|---|---|
| NeoForge 官方 Discord | EN | https://discord.neoforged.net/ |
| Fabric 官方 Discord | EN | https://discord.gg/v6v4pMv |
| PaperMC Discord | EN | https://discord.gg/papermc |
| Minecraft Mod 开发吧（百度贴吧） | ZH | [链接](https://tieba.baidu.com/) |
| Bilibili Minecraft 开发区 | ZH | 搜"Minecraft Mod 开发" |
| SpigotMC 论坛 | EN | https://www.spigotmc.org/forums/ |
| MCBBS（我的世界中文论坛） | ZH | https://www.mcbbs.net/ |
