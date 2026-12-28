# General

## Features (The features that this mod has. They can be individually turned on and off.)

All Boolean, all default true

Server History (Save and display a server history list for Direct Connection. Note that turning this off will not delete server history, which can be done in the server history menu or in the settings.)
Server Address Masking (Hides server addresses.)
Server Folders (Show server folders.)

## Server History

|Setting|Description|Options|Default|
|---|---|---|---|
|Record Server History|The feature where Direct Connection server attempts are recorded.|false/true|true|
|Record Failed Attempts|Include unsuccessful connection attempts in the server history.|false/true|true|
|Record Aborted Attempts|Include user cancelled connection attempts in the server history.|false/true|true|
|Maximum History Entries|The maximum number of server history entries to retain, excluding persistent entries. Once this limit is reached, older entries will be deleted. If set to -1, there will be no limit.|-1, 0 to 500|50|
|Maximum Tooltip Entries|The maximum number of connection attempts/groups displayed in the history tooltips.|1 to 25|10|
|Always Combine Attempts|Always group consecutive attempts with the same result within 60 seconds, even when all attempts fit in the tooltip.|false/true|false|

# Privacy

## IP Hiding

|Setting|Description|Options|Default|
|---|---|---|---|
|Hide Server Addresses|Whether server addresses should be hidden by default when viewing them.|false/true|true|
|Hide Direct Connection Server Addresses|Whether server addresses on the direct connection should be hidden by default when viewing them.|false/true|true|
|Allowing Hidden Editing|Whether server addresses can be edited when hidden.|false/true|false|
|Masking Character Style|The style of masking to use for hidden server addresses.|Asterisks, Bullets, Equals, Blank, Obfuscated|Asterisks|

# Appearance

## General

|Setting|Description|Options|Default|
|---|---|---|---|
|Accent Colour|The accent colour used in various places.|Red, Blue, Yellow, Green, Turquoise|Turquoise|

## Favourite/Stars

|Setting|Description|Options|Default|
|---|---|---|---|
|Show Favourite Stars|Shows stars next to favourite servers.|false/true|true|
|Show Colour Strips|Shows colour strips next to servers.|false/true|true|
|Colour Strip Width|The width of the colour strip next to servers, in pixels.|1 to 8|3|