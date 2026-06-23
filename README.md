# MC RPG Mod Server Project

这是一个从零开始学习并开发 Minecraft RPG Mod 服的长期项目。

当前路线：

- Mod Loader: NeoForge
- Minecraft: 1.21.11
- NeoForge docs track: 26.1
- Java: JDK 25
- 第一个 Mod: `RPGCore`
- 第一阶段目标: 击杀敌对生物获得 RPG 经验，经验达标后升级，并能保存玩家等级数据

## 先读哪些文档

给人或执行模型继续工作时，按这个顺序读：

1. `docs/project-brief.md`
2. `docs/decisions/0001-use-neoforge-1.21.11.md`
3. `docs/design/rpgcore-phase-1-leveling.md`
4. `docs/handoff/coding-model-handoff-template.md`
5. `docs/project-journal.md`

## 目录约定

- `docs/`: 项目文档、设计、决策、计划和交接说明
- `rpgcore/`: 之后生成的 NeoForge Mod 工程目录
- `server-pack/`: 之后用于多人服务器的服务端整合包目录
- `modpack/`: 之后用于分发给朋友的客户端整合包目录

当前还没有生成源码工程。下一步应先写实施计划，再创建 `rpgcore/` NeoForge 项目。
