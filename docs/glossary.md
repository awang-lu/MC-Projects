# Glossary

## Minecraft / Modding

`Minecraft 1.21.11`

本项目第一阶段使用的 Minecraft 版本。

`NeoForge`

Minecraft Java 版的 Mod Loader 和开发生态。本项目选择它来开发服务端和客户端都能加载的 Mod。

`NeoForge 26.1`

当前采用的 NeoForged 官方文档路线。

`JDK 25`

NeoForged 26.1 入门文档列出的开发前置要求。

`Mod Generator`

NeoForged 官方推荐的项目生成方式。后续创建 `rpgcore/` 工程时，应优先使用它生成基础项目，而不是手写整个 Gradle 骨架。

`runClient`

Gradle 任务，用来启动开发环境中的 Minecraft 客户端。

`runServer`

Gradle 任务，用来启动开发环境中的专用服务器。服务端测试时通常需要接受 EULA，并在开发环境中调整 `server.properties`。

## RPGCore

`RPGCore`

本项目第一个 Mod 的名称。第一阶段只负责 RPG 等级和经验核心。

`level`

玩家 RPG 等级。默认值为 1。

`xp`

玩家当前等级内经验。达到升级阈值后扣除阈值并升级。

`totalXp`

玩家累计获得的 RPG 经验。第一阶段主要用于记录和展示，不参与升级计算。

`XP threshold`

升级阈值。第一阶段公式为 `100 * 当前等级`。

`Data Attachment`

NeoForge 的数据附件系统，可以把额外数据挂到实体、区块、方块实体和世界等对象上。第一阶段优先用于保存玩家 RPG 数据。

`ServerPlayer`

服务端上的玩家对象。第一阶段所有 RPG 数据修改都应该在服务端逻辑中进行。
