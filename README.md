<p align="center">
<img src="images/branding/joinboard_title_2k.png" width="600" alt="Joinboard">
</p>

![Minecraft](https://img.shields.io/badge/Minecraft-26.3-62B47A?style=flat-square)
![Fabric](https://img.shields.io/badge/Loader-Fabric-DBD0B4?style=flat-square)
![Environment](https://img.shields.io/badge/Environment-Client-55C7BF?style=flat-square)
[![Release](https://img.shields.io/github/v/release/BingleyPro/joinboard?style=flat-square)](https://github.com/BingleyPro/joinboard/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/BingleyPro/joinboard/total?style=flat-square)](https://github.com/BingleyPro/joinboard/releases)
[![License](https://img.shields.io/github/license/BingleyPro/joinboard?style=flat-square)](LICENSE)

Joinboard is a client-side mod that enhances Minecraft's multiplayer experience with server history, address privacy, favourites, colour coding and context menus.

![An image showcasing an overview of the mod.](images/hero.png)

## Features
**Address privacy**
- Hide server addresses in Direction Connection and Add/Edit Server screens
- Reveal hidden addresses temporarily using an eye button

**Server organisation**
- Mark favourite servers
- Assign colour strips to servers
- Access quick server actions with right-click context menus

**Server history**
- Track successful, failed and aborted connection attempts to a server
- View previous connections in a server history list

**Customisation**
- Configuration through [YACL](https://github.com/isXander/YetAnotherConfigLib) and [Mod Menu](https://github.com/TerraformersMC/ModMenu)

## Installation
If you are using the Modrinth launcher, follow the below instructions. For other setups, follow the Manual section.

Please note that Joinboard is a client-side only mod, and does not need to be installed on the server. It also doesn't modify anything in-game.

### Modrinth launcher
1. Search for 'Joinboard' in the mods list.
2. Install the mod into your chosen instance.
3. Ensure that the dependencies listed below have also been installed.

### Manual installation
1. Download the mod from [GitHub Releases](https://github.com/BingleyPro/joinboard/releases), or [Modrinth](https://modrinth.com/mod/joinboard) (once it's reviewed there). Make sure to choose the most up-to-date compatible version.
2. Download the dependent mods listed below.
3. Place the downloaded mods into your Minecraft `mods` folder.

### Dependencies
|Dependency |Requirement |
|-----|-----|
|Minecraft: Java Edition |26.3|
|Fabric Loader|0.20.1+ |
|Fabric API|Required|
|Fabric Langauge Kotlin|Required|
|YetAnotherConfigLib|Required|
|Mod Menu|Optional (required for configuration)|

## Configuration

## Privacy and data storage
The mod stores uses multiple files to store mod preferences; entries in the server list with favourite status and colours; entries in the history list with addresses, timestamps and results; and previous versions of saved data in same cases.

TODO: Add links with contents.

## Roadmap
### Planned Features
- Search, sort, and filter options for servers
- Server folders
- Multi-selection
- Multiple connection profiles per server
- Automatic fallback addresses
- Server notes
- Undo/redo
- Import/export servers and metadata
- Statistics like playtime, number of joins, uptime, ping history, player count
- Custom icons and MOTDs
- Pinned servers (potentially)
- Show servers that friends are on (potentially)
- 
## Issues
- Server data is only stored by IP address
- Highlighting appears broken over a hidden address

## Contributing
This is currently a personal project that I am working, so I won't be accepting pull requests or other contributions at this stage. You can help by reporting issues if you find any.

That said, feel free if you want to fork this project and change or add some things!

## Why I made it
I have always wanted a good mod that improves the multiplayer screen with some polished extra features. I wanted to make finding and organising servers easier while keeping a vanilla approach.

## Licence and credits
Joinboard is licenced under the [Mozilla Public License 2.0](LICENSE).

Created by Bingley!
