# MC RPG Mod Server Project

这是一个从零开始学习并开发 Minecraft RPG Mod 服的长期项目。

## 当前状态

- Mod Loader: NeoForge
- Minecraft: 1.21.11
- NeoForge docs track: 26.1
- Java: JDK 25
- 第一个 Mod: `RPGCore`
- **Phase 1: 已完成** (2026-07-13) — 击杀敌对生物获得 RPG 经验，经验达标后升级，数据持久化保存

## 先读哪些文档

给人或执行模型继续工作时，按这个顺序读：

1. `docs/project-brief.md`
2. `docs/decisions/0001-use-neoforge-1.21.11.md`
3. `docs/design/rpgcore-phase-1-leveling.md`
4. `docs/handoff/coding-model-handoff-template.md`
5. `docs/project-journal.md`
6. `docs/plans/phase-1-implementation-plan.md` (implementation reference)

## 目录约定

- `docs/`: 项目文档、设计、决策、计划和交接说明
- `rpgcore/`: RPGCore NeoForge Mod 工程 (已创建，Phase 1 完成)
- `server-pack/`: 之后用于多人服务器的服务端整合包目录
- `modpack/`: 之后用于分发给朋友的客户端整合包目录

## 常用命令

```bash
cd rpgcore

# 构建
./gradlew build

# 运行测试
./gradlew test

# 启动开发客户端
./gradlew runClient

# 启动开发服务端
./gradlew runServer
```

## Phase 1 实现中发现的 API 注意事项

Minecraft 1.21.11 (1.21.5+) 相比旧版有以下变更，后续开发需注意：

| 旧 API | 新 API |
|---|---|
| `CommandSourceStack.hasPermission(int)` | `source.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS))` |
| `net.minecraft.world.entity.Enemy` | `net.minecraft.world.entity.monster.Enemy` |
| JUnit 隐式 launcher (Gradle < 9) | Gradle 9.x 需显式 `testRuntimeOnly "org.junit.platform:junit-platform-launcher"` |

测试如果需要 Minecraft 类路径，应放在不需要 Minecraft 依赖的纯 Java 单元测试中，或使用 NeoForge game test 框架。
