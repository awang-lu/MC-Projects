# Decision 0001: Use NeoForge 1.21.11 Route

Date: 2026-06-23

## Status

Accepted.

## Decision

本项目使用：

- NeoForge
- Minecraft 1.21.11
- NeoForge documentation track 26.1
- Java 25

第一个源码工程命名为 `rpgcore/`，第一个 Mod 命名为 `RPGCore`，mod id 暂定为 `rpgcore`。

## Context

用户希望做一个 Minecraft RPG Mod 服，并希望从第一个 Mod 开始学习和开发，而不是直接拼一个现成整合包。

候选路线：

- Paper/Purpur 插件服：朋友加入简单，但无法真正添加很多底层机制。
- Fabric：轻量，更新快，但大型 RPG 生态和 NeoForge/Forge 路线不同。
- Forge：资料多，历史生态强，但新项目长期路线更偏传统。
- NeoForge：适合新的 Forge 系 Mod 开发路线，适合作为长期学习和开发基础。

## Why This Choice

NeoForge 更适合做需要新增机制的 RPG Mod 服，例如玩家属性、职业、技能、装备词条、怪物机制和专用服务端逻辑。

选择当前 NeoForged 文档默认路线，可以减少版本错配。NeoForged Getting Started 文档显示 26.1 文档路线，并列出 1.21.11，同时要求 Java 25。

官方资料：

- https://docs.neoforged.net/docs/gettingstarted/
- https://docs.neoforged.net/docs/datastorage/attachments/

## Consequences

执行代码的模型必须注意：

- 不要创建 Paper、Spigot、Bukkit 或 Purpur 插件项目。
- 不要创建 Fabric 项目。
- 不要使用旧 Forge 教程直接套用到 NeoForge。
- 不要用 Minecraft 1.20.1 或其他版本的 API 猜测 1.21.11 代码。
- 如果 API 不确定，优先查 NeoForged 26.1 官方文档。

## Future Review

如果后续发现关键依赖 Mod 不支持 1.21.11，可以重新开一条决策记录，讨论是否降到其他 1.21.x 版本。
