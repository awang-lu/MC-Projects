# Project Journal

## 2026-06-23

初始讨论和方向确认。

已确认：

- 项目目标是做一个 Minecraft RPG Mod 服，用来和朋友一起玩。
- 用户希望从第一个 Mod 开始，边学习边开发。
- 用户希望把项目决策和计划写成文档，方便回溯，也方便交给其他模型执行代码。
- 技术路线选择 NeoForge。
- 版本路线选择 Minecraft 1.21.11、NeoForge 26.1、Java 25。
- 第一个 Mod 选择 `RPGCore`。
- 第一阶段选择最小可玩等级核心，而不是先做物品、Boss、职业或完整 UI。

第一阶段设计：

- 玩家击杀敌对生物获得 10 RPG XP。
- 玩家有 `level`、`xp`、`totalXp` 三个核心数据。
- 等级从 1 开始。
- 升到下一级需要 `100 * 当前等级` XP。
- 需要提供 `/rpg level` 和 `/rpg addxp <amount>` 命令帮助测试。
- 玩家退出重进后数据必须保留。

当前产物：

- 创建项目文档结构。
- 写入项目简介、技术决策、第一阶段设计、术语表和执行模型交接模板。
- 写入 `docs/plans/phase-1-implementation-plan.md`，作为后续执行模型的详细实施计划。

下一步：

- 用户 review 实施计划。
- 实施计划通过后，再创建 NeoForge `rpgcore/` 工程并开始写代码。
