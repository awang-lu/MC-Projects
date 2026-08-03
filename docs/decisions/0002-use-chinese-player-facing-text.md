# Decision 0002: Use Chinese Player-Facing Text

Date: 2026-07-28

## Status

Accepted.

## Decision

本项目默认使用中文作为玩家可见文本。

适用范围：

- 命令反馈，例如 `/rpg stats`、`/rpg level`、`/rpg weapon` 的输出。
- 错误提示，例如未选择职业、职业已选择、不能领取职业武器。
- 击杀、加经验、升级等聊天栏提示。
- 物品显示名和语言资源。
- 后续新增的 HUD、按钮、提示、任务文本、系统消息。

以下内容可以继续保持英文：

- 命令本身，例如 `/rpg stats`、`/rpg class choose swordsman`。
- 存档 ID、注册 ID 和代码枚举 ID，例如 `none`、`swordsman`、`mage`、`apprentice_sword`。
- Java 类名、包名、方法名和测试名。
- 设计文档中的专业术语，例如 `RpgClass`、`maxHealth`、`physicalAttack`。

## Why

这个项目的主要使用者是中文玩家。玩家在游戏内看到中文反馈，比看到 `Class`、`Level`、`Correct Weapon` 更自然，也更适合之后和朋友一起玩。

命令和 ID 保持英文可以降低开发复杂度，并避免破坏已有存档、命令习惯和代码结构。

## Rules For Future Agents

- 新增 `Component.literal(...)` 玩家提示时，默认写中文。
- 新增语言文件 key 时，至少提供 `zh_cn.json`。
- 如果 `en_us.json` 也存在，本项目可以暂时放中文，保证默认语言环境下也符合用户偏好。
- 如果测试断言玩家可见文本，断言中文文本。
- 不要把存档 ID 或命令参数翻译成中文，除非另有设计决策。

## Examples

Good:

```text
职业: 剑士 | 等级: 2 | 经验: 150/200
RPG 等级提升！1 -> 2
请先选择职业，再领取职业武器。
```

Keep English:

```text
/rpg stats
/rpg class choose swordsman
rpgcore:apprentice_sword
```
