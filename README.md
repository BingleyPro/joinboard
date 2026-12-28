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
- Hide server addresses in Direct Connection and Add/Edit Server screens
- Reveal hidden addresses temporarily using an eye button

**Server organisation**
- Mark favourite servers
- Assign colour strips to servers
- Access quick server actions with right-click context menus
- Organise servers within folders

**Server history**
- Track successful, failed and aborted connection attempts to a server
- View previous connections in a server history list

**Customisation**
- Configuration through [YACL](https://github.com/isXander/YetAnotherConfigLib) and [Mod Menu](https://github.com/TerraformersMC/ModMenu)

## Installation
If you are using the Modrinth launcher, follow the below instructions. For other setups, follow the Manual section.

Please note that Joinboard is a client-side only mod, and does not need to be installed on the server. It also doesn't modify anything in-game.

### Modrinth launcher
**Note: The mod has not been approved by Modrinth at the time of writing, so  this guide will not work until then. Follow the manual installation below instead.**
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
|[Fabric API](https://modrinth.com/mod/fabric-api)|Required|
|[Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin)|Required|
|[YetAnotherConfigLib](https://modrinth.com/mod/yacl)|Required|
|[Mod Menu](https://modrinth.com/mod/modmenu)|Optional (required for configuration)|

## Configuration
<details>
<summary>General</summary>
<br>

**Server History**

|Setting|Description|Options|Default|
|---|---|---|---|
|Record Server History|The feature where Direct Connection server attempts are recorded.|false/true|true|
|Record Failed Attempts|Include unsuccessful connection attempts in the server history.|false/true|true|
|Record Aborted Attempts|Include user cancelled connection attempts in the server history.|false/true|true|
|Maximum History Entries|The maximum number of server history entries to retain, excluding persistent entries. Once this limit is reached, older entries will be deleted. If set to -1, there will be no limit.|-1, 0 to 500|50|
|Maximum Tooltip Entries|The maximum number of connection attempts/groups displayed in the history tooltips.|1 to 25|10|
|Always Combine Attempts|Always group consecutive attempts with the same result within 60 seconds, even when all attempts fit in the tooltip.|false/true|false|

</details>

<details>
<summary>Privacy</summary>
<br>

**IP Hiding**

|Setting|Description|Options|Default|
|---|---|---|---|
|Hide Server Addresses|Whether server addresses should be hidden by default when viewing them.|false/true|true|
|Hide Direct Connection Server Addresses|Whether server addresses on the direct connection should be hidden by default when viewing them.|false/true|true|
|Allowing Hidden Editing|Whether server addresses can be edited when hidden.|false/true|false|
|Masking Character Style|The style of masking to use for hidden server addresses.|Asterisks, Bullets, Equals, Blank, Obfuscated|Asterisks|

</details>

<details>
<summary>Appearance</summary>
<br>

**General**

|Setting|Description|Options|Default|
|---|---|---|---|
|Accent Colour|The accent colour used in various places.|Red, Blue, Yellow, Green, Turquoise|Turquoise|

**Favourite/Stars**

|Setting|Description|Options|Default|
|---|---|---|---|
|Show Favourite Stars|Shows stars next to favourite servers.|false/true|true|
|Show Colour Strips|Shows colour strips next to servers.|false/true|true|
|Colour Strip Width|The width of the colour strip next to servers, in pixels.|1 to 8|3|

</details>

## Privacy and data storage
The mod uses multiple files to store mod preferences; entries in the server list with favourite status and colours; entries in the history list with addresses, timestamps and results; and previous versions of saved data in some cases.

Below are the files that the mod creates. The `config` folder is in the same directory as the `saves` folder.

|File|Contents|
|---|---|
|`config/joinboard.json`|Configuration|
|`config/joinboard/servers.json`|Server addresses, favourites and colours|
|`config/joinboard/history.json`|Connection addresses, timestamps and results|
|`*.bak`|Previous versions of saved data|

Masking is visual only, so the storage of those server addresses are not affected. All files are unencrypted. and stored locally. Features like history recording can be disabled in the configuration.

## Roadmap
### Planned Features
- Search, sort, and filter options for servers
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

## Issues
- Highlighting appears broken over a hidden address
- Server history doesn't hide addresses
- Hovering over colour dropdown on the create/edit folder screen still highlights things behind it

## Contributing
This is currently a personal project that I am working on, so I won't be accepting pull requests or other contributions at this stage. You can help by reporting issues if you find any.

That said, feel free if you want to fork this project and change or add some things!

## Why I made it
I have always wanted a good mod that improves the multiplayer screen with some polished extra features. I wanted to make finding and organising servers easier while keeping a vanilla approach.

## Licence and credits
Joinboard is licensed under the [Mozilla Public License 2.0](LICENSE).

Created by Bingley!
