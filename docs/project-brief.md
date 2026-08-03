# Project Brief

## 项目目标

做一个可以和朋友一起玩的 Minecraft RPG Mod 服。项目从第一个 NeoForge Mod 开始，边学习边开发，逐步扩展成可长期游玩的 RPG 体验。

早期阶段不追求完整 RPG。目标是先把最小可玩闭环做稳：

```text
玩家击杀敌对生物
-> 获得 RPG 经验
-> 经验达到阈值
-> RPG 等级提升
-> 玩家能看到明确反馈
-> 退出重进后数据仍然存在
```

## 技术路线

- 使用 NeoForge，而不是 Paper 插件服或纯数据包。
- 使用 Minecraft 1.21.11 和 NeoForge 26.1 文档路线。
- 使用 Java 25。
- 先开发一个核心 Mod: `RPGCore`。
- Phase 1 已完成：RPG XP、等级、持久化和基础命令。
- Phase 2 已完成：剑士/魔法师职业、属性计算和 `/rpg stats`。
- Phase 3 已完成：职业武器、真实最大生命值和职业伤害加成。
- Phase 4 设计和实施计划已完成评审，当前等待 coding agent 实现法师第一主动技能 `arcane_bolt` 和魔法师专属法力系统。
- 后续再考虑更多技能、剑士主动技能、装备词条、任务、Boss、副本、整合包和服务端部署。

## 文档目标

这些文档不只给玩家阅读，也给后续执行代码的模型阅读。文档必须尽量明确：

- 要做什么。
- 不做什么。
- 文件应该放在哪里。
- 需要先读哪些上下文。
- 需要运行哪些验证命令。
- 什么结果算完成。
- 常见错误有哪些。

如果之后让其他模型写代码，应要求它先读 `README.md` 和 `docs/handoff/coding-model-handoff-template.md`。

## 文案约定

玩家可见文本默认使用中文，包括命令反馈、错误提示、聊天栏提示、HUD 文案和物品显示名。命令、命令参数、注册 ID、存档 ID、Java 名称和设计术语可以继续保持英文。

详细规则见 `docs/decisions/0002-use-chinese-player-facing-text.md`。
