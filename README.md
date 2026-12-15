<div align="center">

<img src="src/main/resources/assets/trade/icon.png" alt="Fabric Trade" width="160">

# Fabric Trade

**Trade items safely with any player on the server, wherever they are.<br/>All Server-Sided; Players don't need any mods.**

[![Modrinth Downloads](https://img.shields.io/modrinth/dt/u40ARaBc?style=for-the-badge&logo=modrinth&logoColor=white&label=Modrinth&color=00AF5C)](https://modrinth.com/mod/fabric-trade)
[![CurseForge Downloads](https://img.shields.io/curseforge/dt/1331023?style=for-the-badge&logo=curseforge&logoColor=white&label=CurseForge&color=F16436)](https://www.curseforge.com/minecraft/mc-mods/fabric-trade)
[![Minecraft Version](https://img.shields.io/modrinth/game-versions/u40ARaBc?style=for-the-badge&label=Minecraft&color=1FB5C4)](https://modrinth.com/mod/fabric-trade/versions)
[![Latest Release](https://img.shields.io/github/v/release/borisshoes/fabric-trade?style=for-the-badge&label=Release&color=1FB5C4)](https://github.com/borisshoes/fabric-trade/releases/latest)

[![Discord](https://img.shields.io/discord/1403978074550439966?style=for-the-badge&logo=discord&logoColor=white&label=Discord&color=5865F2)](https://discord.gg/dTKPeNEg6r)
[![Donate](https://img.shields.io/badge/Support-Donate-EA4AAA?style=for-the-badge)](https://borisshoes.net/donate)
[![Requires Fabric API](https://img.shields.io/badge/Requires-Fabric_API-DBD0B4?style=for-the-badge)](https://modrinth.com/mod/fabric-api)
[![Server-side](https://img.shields.io/badge/Environment-Server--side-C65135?style=for-the-badge)](#installation)

</div>

Fabric Trade adds `/trade`, a trading menu that lets two players swap items from anywhere on the server. Both players see both offers, and nothing changes hands until both of them have confirmed the same offer. It only needs to be installed on the server.

## Contents
- [Features](#features)
- [Getting Started](#getting-started)
- [Installation](#installation)
- [Need a Server?](#need-a-server)
- [Commands](#commands)
- [Configuration](#configuration)
- [Permission Nodes](#permission-nodes)
- [Building from Source](#building-from-source)
- [Support and Contributing](#support-and-contributing)
- [Support My Work](#support-my-work)
- [Try My Other Mods!](#try-my-other-mods)
- [Translation Credits](#translation-credits)
- [License](#license)

## Features
- **Trade from anywhere.** Send a request by name with `/trade <player>`, or pick an online player from a menu with `/trade`.
- **No last-second swaps.** Nothing is exchanged until both players confirm, and any change to either offer clears both confirmations.
- **Nothing gets lost.** Cancelling or closing the menu hands every item back to its owner. Items that do not fit in a full inventory wait until there is room, even across a restart or a logout, and are dropped at the player's feet if their inventory stays full for too long.
- **Clickable requests.** Requests come with clickable accept and deny buttons in chat, and they expire on their own after a configurable time.
- **Item blacklist.** Keep chosen items or whole item tags out of trades, such as backpacks that could hide other items.
- **Cooldowns.** An optional wait after each completed trade, for the player who started it or for both players.
- **Built for servers.** No client mods, settings that can be changed without a restart, and a permission node for every command.

## Getting Started
1. **Send a request.** `/trade <player>` asks a player to trade with you, or `/trade` opens a menu of online players to pick from.
2. **Accept it.** The other player clicks the accept button in chat or runs `/tradeaccept`. A trade menu opens for both of you.
3. **Make your offer.** Put up to 12 stacks in your half of the menu. The other half shows what the other player is offering.
4. **Confirm.** Click the confirm button once you are happy with both offers. When both players have confirmed, the items are exchanged and the menu closes.
5. **Back out.** Click the cancel button or close the menu at any time before both players confirm, and everyone gets their items back.

## Installation
1. Install [Fabric Loader](https://fabricmc.net/use/server/) and [Fabric API](https://modrinth.com/mod/fabric-api) on your server.
2. Download Fabric Trade from [Modrinth](https://modrinth.com/mod/fabric-trade), [CurseForge](https://www.curseforge.com/minecraft/mc-mods/fabric-trade) or [GitHub Releases](https://github.com/borisshoes/fabric-trade/releases) and put the jar in the server's `mods` folder. Every other library the mod uses, including [BorisLib](https://github.com/borisshoes/BorisLib), is bundled in the jar.

Players do not need to install anything.

### Resource Pack
The resource pack is optional. Without it, the trade menu works the same, but its confirm buttons and frame show vanilla items instead of custom textures. To have the server generate the pack and send it to players when they connect:
1. Launch the server with the mod installed at least once to generate the configs.
2. Open `config/polymer/auto-host.json` in the server folder.
3. In the first few lines there will be a line that says `"enabled": false`. Change this to `true`.
4. (Optional) You can also make the resource pack required, or set the `"message"` line to tell players why they are being asked to download it.

## Need a Server?
[![RealisticNode Server Hosting](https://raw.githubusercontent.com/borisshoes/ArcanaNovum/main/non-mod-resources/realistic_node.png)](https://realisticnode.com/boris)

I've partnered with **[RealisticNode](https://realisticnode.com/boris)** for Minecraft server hosting. As someone with 15 years of Server Hosting experience, I can say they do everything right: You know exactly what hardware you are paying for, their dashboard is modern and their prices are fair. I put their Ryzen 9 9950X plan through hell with a group of friends and it held up. Use code **`BORIS`** at checkout for **10% off**.

*Disclaimer: I do earn a commission anytime someone uses my link and code, so if you are looking to host a server for you and your friends and you want to support my work, this is one way to do so.*

## Commands
* `/trade` Opens a menu of online players to send a trade request to.
* `/trade <player>` Sends a trade request to a player.
* `/tradeaccept [<player>]` Accepts a trade request. The player can be left out when you only have one request.
* `/tradedeny [<player>]` Denies a trade request.
* `/tradecancel [<player>]` Cancels a trade request you have sent.

When you have more than one request and leave out the player, the command lists the requests as clickable names.

## Configuration
Settings are stored in `config/Trade.properties`. They can also be viewed and changed in game, where changes take effect immediately and are saved.

* `/tradeconfig` Lists all settings.
* `/tradeconfig <setting> [value]` Shows a setting, or changes it if a value is given.
* `/tradeconfig reset <setting>` Resets a setting to its default.
* `/tradeconfig resetAll` Resets every setting to its default.

| Setting | Default | Description |
|---|---|---|
| `timeout` | `60` | Seconds before an unanswered trade request expires. |
| `cooldown` | `60` | Seconds after a completed trade before a new request can be sent. 0 disables the cooldown. |
| `cooldown-mode` | `WHO_INITIATED` | Who waits out the cooldown: `WHO_INITIATED` for the player who sent the request, or `BOTH_USERS` for both players. |
| `blacklist` | `#travelersbackpack:custom_travelers_backpack` | Comma-separated items that cannot be put in a trade. Use an item id such as `minecraft:bundle`, or `#` and a tag id for every item in a tag. |
| `logCommandUsage` | `false` | Whether successful command usage is logged to the server console. |

## Permission Nodes
Fabric Trade uses Fabric API's permission API for command permissions, so it works with permission mods like LuckPerms. The node names are the same as before Minecraft 26.4, so existing grants keep working. Each node has a fallback vanilla permission level for servers without a permissions mod.

### Player Commands
| Node | Default | Description |
|------|---------|-------------|
| `trade.trade.gui` | `ALL` | Open the player menu with `/trade` |
| `trade.trade.others` | `ALL` | Send a trade request with `/trade <player>` or from the `/trade` menu |
| `trade.tradeaccept` | `ALL` | Accept a trade request |
| `trade.tradedeny` | `ALL` | Deny a trade request |
| `trade.tradecancel` | `ALL` | Cancel a trade request you have sent |

### Config Commands
| Node | Default | Description |
|------|---------|-------------|
| `trade.config` | `GAMEMASTERS` | List all config values |
| `trade.config.<name>.get` | `GAMEMASTERS` | Read a specific config value |
| `trade.config.<name>.set` | `GAMEMASTERS` | Change or reset a specific config value |
| `trade.config.reset_all` | `GAMEMASTERS` | Reset every config value to its default |

`<name>` is the setting's name in lower case. For example, the nodes for `logCommandUsage` are `trade.config.logcommandusage.get` and `trade.config.logcommandusage.set`.

## Building from Source
Building requires JDK 25.

```bash
./gradlew build
```

The mod jar is written to `build/libs/`. The build also runs the unit tests.

## Support and Contributing
- Questions and discussion: [Discord](https://discord.gg/dTKPeNEg6r)
- Bug reports and suggestions: [GitHub Issues](https://github.com/borisshoes/fabric-trade/issues)
- Pull requests are welcome. Each supported Minecraft version has its own branch, so please target the one you are working on.
- Translations are welcome. The language files are in `src/main/resources/assets/trade/lang`.

## Support My Work
Fabric Trade and all of my other mods are free and will stay that way. I make them in my spare time, so if they have been useful to you or your server and you would like to help keep development going, you can chip in at [borisshoes.net/donate](https://borisshoes.net/donate). Supporters get access to special skins in [Arcana Novum](https://modrinth.com/mod/arcana-novum), along with a special role and channel on the [Discord](https://discord.gg/dTKPeNEg6r). Every bit is always appreciated.

## Try My Other Mods!
All server-side Fabric mods — no client installation required.

| | Mod | Description | Links |
|:---:|---|---|---|
| <img src="https://cdn.modrinth.com/data/9J7sCd3t/e6ce366187de25be0efc7ecc736fc27f05452888_96.webp" alt="Arcana Novum" width="64"> | **Arcana Novum** | Minecraft's biggest server-side magic mod: powerful items, multiblock structures, custom bosses and deep lore. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/ArcanaNovum) [![Modrinth](https://img.shields.io/badge/Modrinth-00AF5C?logo=modrinth&logoColor=white)](https://modrinth.com/mod/arcana-novum) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/arcana-novum) |
| <img src="https://cdn.modrinth.com/data/xHHbHfVj/c6c224a3d8068cfb9b054e2a03eb9704906dd8cb_96.webp" alt="Ancestral Archetypes" width="64"> | **Ancestral Archetypes** | A highly configurable, Origins-style mod that lets players pick a mob to gain unique abilities! | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/AncestralArchetypes) [![Modrinth](https://img.shields.io/badge/Modrinth-00AF5C?logo=modrinth&logoColor=white)](https://modrinth.com/mod/ancestral-archetypes) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/ancestral-archetypes) |
| <img src="https://cdn.modrinth.com/data/QfXOzeIK/b35cbf33da842f170d0aa562033aaddc2a9ab653_96.webp" alt="Ender Nexus" width="64"> | **Ender Nexus** | Highly configurable /home, /spawn, /warp, /tpa and /rtp commands all in one, and individually disablable. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/EnderNexus/) [![Modrinth](https://img.shields.io/badge/Modrinth-00AF5C?logo=modrinth&logoColor=white)](https://modrinth.com/mod/ender-nexus) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/ender-nexus-fabric-teleports) |
| <img src="https://cdn.modrinth.com/data/Z63eULDV/dae01789d609498b8f1637ab31d8fe20b6108020_96.webp" alt="Fabric Mail" width="64"> | **Fabric Mail** | An in-game virtual mailbox system for sending packages and messages between online and offline players. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/fabric-mail/) [![Modrinth](https://img.shields.io/badge/Modrinth-00AF5C?logo=modrinth&logoColor=white)](https://modrinth.com/mod/fabric-mail) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/fabric-mail) |
| <img src="https://cdn.modrinth.com/data/WdlqG9Gd/a401b9bf08c33d85c907025d6689c657b5168508_96.webp" alt="Limited AFK" width="64"> | **Limited AFK** | AFK detection and management with configurable kick thresholds for servers. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/LimitedAFK/) [![Modrinth](https://img.shields.io/badge/Modrinth-00AF5C?logo=modrinth&logoColor=white)](https://modrinth.com/mod/limited-afk) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/limited-afk) |
| <img src="https://cdn.modrinth.com/data/klpvLefw/97afbda2e56c3f14e04d0f9e0e1fe99db6bd2f27_96.webp" alt="Links in Chat" width="64"> | **Links in Chat** | Makes URLs posted in chat clickable. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/fabric-linksinchat/) [![Modrinth](https://img.shields.io/badge/Modrinth-00AF5C?logo=modrinth&logoColor=white)](https://modrinth.com/mod/links-in-chat) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/links-in-chat) |
| <img src="https://cdn.modrinth.com/data/C5TrjUEt/dc939ba47afafd637182bff0e566a80173d94c12_96.webp" alt="PulseNet" width="64"> | **PulseNet** | A networking optimization mod that uses packet batching and other optimizations. Fully compatible with Krypton. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/Pulse-MC/PulseNet) [![Modrinth](https://img.shields.io/badge/Modrinth-00AF5C?logo=modrinth&logoColor=white)](https://modrinth.com/mod/pulsenet) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/pulsenet) |

## Translation Credits
- Russian - Reset1712

## License
Fabric Trade is licensed under the [Open Software License 3.0](LICENSE).

By using this project in any form, you hereby give your "express assent" for the terms of the license of this project, and acknowledge that I, BorisShoes, have fulfilled my obligation under the license to "make a reasonable effort under the circumstances to obtain the express assent of recipients to the terms of this License."
