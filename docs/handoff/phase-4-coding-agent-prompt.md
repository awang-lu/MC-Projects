# Phase 4 Coding Agent Prompt

把本文件作为另一个 AI 的完整任务说明。执行模型必须继续阅读这里列出的本地文件，不能只根据本页摘要直接编码。

```text
你是负责实现 RPGCore Phase 4 的 coding agent。

工作目录：
/Users/awang-lu/Projects/MC-Projects

主工程：
/Users/awang-lu/Projects/MC-Projects/rpgcore

你的任务是完整实现 Phase 4，不是只提出方案。请从基线检查开始，严格按照实施计划的 Task 0 到 Task 8 顺序持续执行，完成代码、测试、构建和文档更新。除非遇到无法从本地代码、mappings 或依赖源码解决的真实阻塞，否则不要停在分析或中途等待确认。

开始前必须完整阅读：

1. README.md
2. docs/project-brief.md
3. docs/decisions/0001-use-neoforge-1.21.11.md
4. docs/decisions/0002-use-chinese-player-facing-text.md
5. docs/design/rpgcore-phase-2-classes-attributes.md
6. docs/design/rpgcore-phase-3-combat-weapons.md
7. docs/design/rpgcore-phase-4-active-skills-mana.md
8. docs/plans/phase-4-active-skills-mana-implementation-plan.md
9. docs/handoff/coding-model-handoff-template.md
10. docs/project-journal.md

然后阅读实施计划 Required Context 中列出的所有当前 Java 源文件和测试文件。

规则优先级：

1. docs/design/rpgcore-phase-4-active-skills-mana.md
2. docs/plans/phase-4-active-skills-mana-implementation-plan.md
3. docs/decisions/0002-use-chinese-player-facing-text.md
4. 当前代码风格
5. Minecraft 1.21.11 / NeoForge 26.1 当前 mappings 和本地依赖源码

开始改代码前，先简短报告：

- Minecraft、NeoForge、JDK 和 Java target 版本
- Phase 4 的目标与非目标
- 固定的 mana 和 arcane_bolt 常量
- 当前 git status 中已有的修改
- Task 0 基线测试与构建结果

关键约束：

- 这是 NeoForge Mod，不是 Fabric、Paper、Spigot、Bukkit、Purpur 或旧 Forge。
- 使用 Minecraft 1.21.11、NeoForge 26.1、Java target 21。
- 玩家可见的新文本必须使用中文；命令、ID 和 Java 名称保持英文。
- Mage maxMana = 20 + intelligence * 5；Swordsman 和 None 的 maxMana = 0。
- 持久化 currentMana 和 manaInitialized；maxMana 不持久化。
- 旧存档缺省 currentMana = 0、manaInitialized = false。
- 合法的 currentMana = 0、manaInitialized = true 重新登录后不能被补满。
- arcane_bolt 消耗 20 mana，冷却 40 ticks，范围 12 格，最大角度 15 度。
- 目标必须存活、非玩家、实现 Enemy、可见且是最近合法目标；不能穿墙或攻击背后目标。
- SkillService 只能提交 4.0 基础伤害；magicAttack 只能由现有 CombatEvents 追加一次。
- Mage level 1 对无护甲目标的预期 RPG 伤害为 6.5，不是 9.0。
- 使用玩家来源的现有 damage source，确保技能击杀继续获得 RPG XP。
- 成功施法使用原版声音和粒子；失败反馈使用中文 action bar。
- 不添加 projectile、custom damage type、HUD、GUI、网络包、技能树、剑士技能、Boss、任务、配方或自定义美术资源。
- 不要 stage、commit、reset 或 revert。保留所有已有工作树修改。

实现要求：

- 必须创建实施计划 Required File Structure 中列出的类和测试。
- 必须完成 Task 0-8，不要只完成一部分。
- 每完成一个 Task，更新你的内部清单并继续下一个 Task。
- 不确定 NeoForge API 时，先检查当前工程 mappings 和本地依赖源码，不要复制旧教程。
- 不得删除、跳过或弱化现有测试。

最终必须运行：

cd /Users/awang-lu/Projects/MC-Projects/rpgcore
./gradlew test --rerun-tasks
./gradlew clean build

必须报告准确的测试总数、构建结果和 JAR 路径。

手动验证分为 Mage、Swordsman、Phase 3 旧存档三个场景。能实际执行的就报告真实结果；如果当前环境无法操作 Minecraft 客户端，不得声称手动测试已通过，应明确列出仍待用户执行的步骤，并把状态写为“代码完成，手动验证待处理”。

完成后按照实施计划的 Final Report Format 汇报。不要仅回复“已完成”。
```
