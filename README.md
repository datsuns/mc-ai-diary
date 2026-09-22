# [日本語の説明はこちら](./README.ja.md)

## AI Diary Mod

[![Automatic Build](https://github.com/datsuns/mc-ai-diary/actions/workflows/build.yml/badge.svg)](https://github.com/datsuns/mc-ai-diary/actions/workflows/build.yml)
[![Modrinth downloads](https://img.shields.io/modrinth/dt/NBv764f5?logo=modrinth&label=Modrinth&color=2200FF)](https://modrinth.com/mod/ai-diary)

Automatic Diary Generator by Gemini AI. Supports both Fabric and NeoForge.  
Generated Diary will be posted as chat. Diary text depends on your playing✌️  
Diaries are automatically saved per world/server and can be reviewed anytime in a book UI📖

![Play Screen](./images/screenshot.png)

## Diary History & Book Feature (v4.0.0+)

### How to Read Diaries

1. **Chat Link / Command (Default)**:
   * Click `[📖 Open Diary]` at the end of the chat diary message, or run `/aidiary open` in chat to open the book UI anytime without needing an item.
   * <img src=./images/diary_book_link_en.png alt="link to open diary" width="500"/>
2. **AI Diary Book Item (Optional / Single Play Only)**:
   * Enable "**Give Diary Book Item**" in the mod config screen (Mod Menu / Mod list config). When enabled, an "AI Diary" book is automatically delivered to your inventory at sunrise in singleplayer (default is **OFF**).
      * <img src=./images/config_screen_en.png alt="the config screen" width="500"/>
   * Right-click the book to open the book screen and browse your diary history.
      * <img src=./images/read_diary_book_en.png alt="diary book item" width="500"/>
   * Even if you lose or discard the book, opening any newly delivered book later will still show the full history from Day 1.

### Storage Locations

* **Singleplayer**: `.minecraft/saves/<world_name>/aidiary/history.json`
   * Stored inside your world save, so your diaries stay with your world during backups or migrations.
* **Multiplayer**: `.minecraft/aidiary/servers/<server_name_ip>/history.json`

### NOTE for Storage Locations

**Multiplayer Server Notice**  

That storage location is decided by IP address and name of server.
If a server at the same IP and saved server name resets or recreates its world, **diaries will continue in the same file.**

You need one of fllowings to start fresh.

* Change the saved server name in your multiplayer list.
* Delete/Move the `history.json` file.


## Download

please download published .jar from [Modrinth ai-diary](https://modrinth.com/mod/ai-diary/versions#all-versions)

## Setup

You need 3 steps to use this mod.

1. Install dependency
1. Generate Gemini API key
1. Set API key to this mod

### Install dependency

This mod ships builds for Fabric and NeoForge.

* **Fabric**: install the following dependencies.
  * [fabric API](https://modrinth.com/mod/fabric-api)
  * [cloth-config](https://modrinth.com/mod/cloth-config)
* **NeoForge**: install the following dependencies.
  * [cloth-config](https://modrinth.com/mod/cloth-config)

### Generate Gemini API key

* prepare your Google account
* Access to [Google AI Studio](https://aistudio.google.com/)
* Select `Get API key`, and `Create API Key`
  * ![Select API Key](./images/setup_01_select_get_api_key.png)
* Select `Create API key in new project`
  * ![Create API key](./images/setup_02_generate_api_key.png)
* Copy Generated API key.
  * ![save API Key](./images/setup_03_copy_api_key.png)
  * **NOTE:** Don't share this API key to ANYONE.

### Set API key to this mod

#### after v3.1.0 ~

* set API key by config menu
  * ![config screen](./images/config_screen_en.png)

#### ~ v3.0.0

* Install this mod, and once start Minecraft.
* Open environment folder of Minecraft, and open `config` folder.
  * ![config location](./images/config_01_location.png)
* Check `config/aidiary.toml` (this file is created for both Fabric and NeoForge).
  Open the file (it is a text file).
  * ![the config file](./images/config_02_config_file.png)
* Set API key into the line start as `GeminiApikey = ""`
  * ![the config file](./images/config_03_replace_api_key.png)
* Restart Minecraft
  * **NOTE:** This configuration will be applyed after RESTARTED

## Note

* This mod relies on the Gemini API being available for free.  
  so, this mod may stop working if the API becomes paid.
