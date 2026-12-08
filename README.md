# Sable SubLevel Relocation Fix
### Sable 子结构重定位修复

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-green)
![NeoForge](https://img.shields.io/badge/Loader-NeoForge-orange)
![Version](https://img.shields.io/badge/Version-0.1.0--beta.1-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)

## Overview

An unofficial compatibility mod that repairs broken block references during Sable sublevel relocation.

Currently, the mod focuses on fixing Create Display Link connections when structures are copied, stored, or reconstructed.

Instead of patching individual structure tools, this mod integrates with Sable's shared serialization system, allowing compatible third-party mods to benefit from the same relocation fix.

## Features

- Automatic Display Link reference remapping.
- Cross-sublevel connection support.
- Shared Sable serialization hooks.
- Optional Sable Photomancy compatibility.
- Protection against invalid target references.
- No continuous tick-based scanning.
- No modifications to original mod JARs.
- No additional blocks or items.

## Requirements

| Dependency | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.x |
| Sable | 2.0.5 |
| Create | 6.0.10 |
| Java | 21 or later |

Install on both the client and server.

## Installation

1. Download the latest version from GitHub Releases.
2. Install the required dependencies.
3. Place the mod JAR into the `mods` directory.
4. Restart Minecraft and the server.

## Known Limitations

- Currently focuses on Create Display Links.
- Existing broken blueprints without relocation metadata may not be recoverable. Re-export working structures with this mod installed.
- Third-party tools that bypass Sable's shared serialization interfaces may require additional compatibility.
- This project is currently in beta.

---

## 中文介绍

本模组是一个非官方的 Sable 通用兼容补丁，旨在解决子结构复制、收纳及重建过程中产生的坐标引用失效问题。

目前主要修复机械动力显示连接器在跨子结构连接时出现的坐标重定位错误。

### 主要特点

- 自动修复显示连接器的目标坐标。
- 支持跨子结构连接。
- 基于 Sable 公共序列化接口自动介入。
- 无需针对每种结构复制工具分别安装补丁。
- 兼容 Sable Photomancy蓝图，工具枪等常用蓝图模组。
- 不进行持续性的游戏刻扫描。
- 不修改其他模组的原始文件。
- 不添加任何方块或物品。

### 注意事项

建议在客户端与服务器同时安装。

对于已经损坏且缺少重定位数据的旧蓝图，建议从正常工作的原始结构重新导出。

目前处于 Beta 阶段，欢迎通过 Issues 提交 Bug 报告及兼容性建议。

## Development & Credits

**Author / 作者：** 名字代替谢指教

This project was developed with substantial AI assistance, with technical requirements, integration testing, and in-game validation provided by the project owner.

The project icon is an AI-generated conceptual illustration.

This is an independent, unofficial compatibility project and is not affiliated with the developers of Sable or Create.

## License

Licensed under the MIT License.

Third-party dependencies remain subject to their respective licenses. See `LICENSE` and `THIRD_PARTY.md` for details.
