![Fabric Trade](https://media.forgecdn.net/avatars/thumbnails/1408/454/256/256/638912725376402999.png)

# Fabric Trade

**Trade items safely with any player on the server, wherever they are. All Server-Sided; Players don't need any mods.**

[![Minecraft Version](https://cf.way2muchnoise.eu/versions/Minecraft_1331023_latest.svg?badge_style=for_the_badge)](https://www.curseforge.com/minecraft/mc-mods/fabric-trade/files) [![Server-side](https://img.shields.io/badge/Environment-Server--side-C65135?style=for-the-badge)](https://www.curseforge.com/minecraft/mc-mods/fabric-trade/files) [![Requires Fabric API](https://img.shields.io/badge/Requires-Fabric_API-DBD0B4?style=for-the-badge)](https://www.curseforge.com/minecraft/mc-mods/fabric-api)

[![Discord](https://img.shields.io/discord/1403978074550439966?style=for-the-badge&logo=discord&logoColor=white&label=Discord&color=5865F2)](https://discord.gg/dTKPeNEg6r) [![Source](https://img.shields.io/badge/Source-GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/borisshoes/fabric-trade) [![Donate](https://img.shields.io/badge/Support-Donate-EA4AAA?style=for-the-badge)](https://borisshoes.net/donate)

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

## Server Setup

1. Install Fabric Loader and [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) on your server, then put the Fabric Trade jar in the `mods` folder. Every other library is bundled, and players do not need to install anything.
2. (Optional) For custom textures in the trade menu, launch the server once, open `config/polymer/auto-host.json` and change `"enabled": false` to `true`. The server now generates a resource pack and sends it to players when they connect. Without it, the menu shows vanilla items.

## Need a Server?

[![RealisticNode Server Hosting](https://raw.githubusercontent.com/borisshoes/ArcanaNovum/main/non-mod-resources/realistic_node_837x80.png)](https://realisticnode.com/boris)

I've partnered with **[RealisticNode](https://realisticnode.com/boris)** for Minecraft server hosting. As someone with 15 years of Server Hosting experience, I can say they do everything right: You know exactly what hardware you are paying for, their dashboard is modern and their prices are fair. I put their Ryzen 9 9950X plan through hell with a group of friends and it held up. Use code **`BORIS`** at checkout for **10% off**.

*Disclaimer: I do earn a commission anytime someone uses my link and code, so if you are looking to host a server for you and your friends and you want to support my work, this is one way to do so.*

## Commands

* `/trade` Opens a menu of online players to send a trade request to.
* `/trade <player>` Sends a trade request to a player.
* `/tradeaccept [<player>]` Accepts a trade request.
* `/tradedeny [<player>]` Denies a trade request.
* `/tradecancel [<player>]` Cancels a trade request you have sent.

The request timeout, the cooldown and the item blacklist can be viewed and changed in game with `/tradeconfig`, and every command has a Fabric API permission node with a vanilla permission level fallback.

The full reference is on GitHub: [commands](https://github.com/borisshoes/fabric-trade#commands), [configuration](https://github.com/borisshoes/fabric-trade#configuration) and [permission nodes](https://github.com/borisshoes/fabric-trade#permission-nodes).

## Try My Other Mods!

All server-side Fabric mods — no client installation required.

| | Mod | Description | Links |
|:---:|---|---|---|
| ![Arcana Novum](https://media.forgecdn.net/avatars/thumbnails/1408/440/64/64/638912711745820513.png) | **Arcana Novum** | Minecraft's biggest server-side magic mod: powerful items, multiblock structures, custom bosses and deep lore. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/ArcanaNovum) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/arcana-novum) |
| ![Ancestral Archetypes](https://media.forgecdn.net/avatars/thumbnails/1408/450/64/64/638912717043980891.png) | **Ancestral Archetypes** | A highly configurable, Origins-style mod that lets players pick a mob to gain unique abilities! | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/AncestralArchetypes) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/ancestral-archetypes) |
| ![Ender Nexus](https://media.forgecdn.net/avatars/thumbnails/1408/451/64/64/638912720263764058.png) | **Ender Nexus** | Highly configurable /home, /spawn, /warp, /tpa and /rtp commands all in one, and individually disablable. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/EnderNexus/) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/ender-nexus-fabric-teleports) |
| ![Fabric Mail](https://media.forgecdn.net/avatars/thumbnails/1408/452/64/64/638912722073531988.png) | **Fabric Mail** | An in-game virtual mailbox system for sending packages and messages between online and offline players. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/fabric-mail/) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/fabric-mail) |
| ![Limited AFK](https://media.forgecdn.net/avatars/thumbnails/1408/458/64/64/638912727134752343.png) | **Limited AFK** | AFK detection and management with configurable kick thresholds for servers. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/LimitedAFK/) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/limited-afk) |
| ![Links in Chat](https://media.forgecdn.net/avatars/thumbnails/1408/459/64/64/638912728833894506.png) | **Links in Chat** | Makes URLs posted in chat clickable. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/fabric-linksinchat/) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/links-in-chat) |
| ![PulseNet](https://media.forgecdn.net/avatars/thumbnails/1869/980/64/64/639172576844358822.png) | **PulseNet** | A networking optimization mod that uses packet batching and other optimizations. Fully compatible with Krypton. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/Pulse-MC/PulseNet) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/pulsenet) |

## Support

Questions go to the [Discord](https://discord.gg/dTKPeNEg6r), and bug reports and suggestions go to [GitHub Issues](https://github.com/borisshoes/fabric-trade/issues).

Translations: Russian by Reset1712.

## Support My Work

Fabric Trade and all of my other mods are free and will stay that way. I make them in my spare time, so if they have been useful to you or your server and you would like to help keep development going, you can chip in at [borisshoes.net/donate](https://borisshoes.net/donate). Supporters get access to special skins in [Arcana Novum](https://www.curseforge.com/minecraft/mc-mods/arcana-novum), along with a special role and channel on the [Discord](https://discord.gg/dTKPeNEg6r). Every bit is always appreciated.

### License Notice

By using this project in any form, you hereby give your "express assent" for the terms of the license of this project, and acknowledge that I, BorisShoes, have fulfilled my obligation under the license to "make a reasonable effort under the circumstances to obtain the express assent of recipients to the terms of this License."
