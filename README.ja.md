# AI日記生成mod

[![Automatic Build](https://github.com/datsuns/mc-ai-diary/actions/workflows/build.yml/badge.svg)](https://github.com/datsuns/mc-ai-diary/actions/workflows/build.yml)
[![Modrinth downloads](https://img.shields.io/modrinth/dt/NBv764f5?logo=modrinth&label=Modrinth&color=2200FF)](https://modrinth.com/mod/ai-diary)

マイクラの日記をAIで自動生成します  
Fabric版とNeoForge版に対応しています。  
日付が変わるとチャットに自動生成された日記がポストされます  
生成する日記の中身はプレイ内容で変化します✌️  
生成された日記はワールド/サーバーごとに自動保存され、特製の本アイテムやチャットのリンクからいつでも過去の日記を読み返すことができます📖

![Play Screen](./images/screenshot.ja.png)

## 日記の保存と閲覧機能 (v4.0.0以降)

### 日記の読み方

1. **チャットのリンク / コマンド（標準）**:
   * チャットの日記末尾に表示される `[📖 日記を開く]` をクリックするか、チャット欄で `/aidiary open` を実行すると、いつでも見開き本画面を開いて過去の日記を閲覧できます。
   * <img src=./images/diary_book_link_ja.png alt="link to open diary" width="500"/>
2. **日記帳アイテム (AI Diary) (シングルプレイ時専用)**:
   * 設定画面（Mod Menu / MOD一覧の設定）で「**日記本アイテムを配布**」を **ON** にすると、シングルプレイ時に朝を迎えて日記が生成された際、インベントリへ自動配布されます（デフォルトは **OFF**）。
      * <img src=./images/config_screen_ja.png alt="the config screen" width="500"/>
   * 手に持って右クリックすると見開き本画面が開き、過去の日記を振り返ることができます。
      * <img src=./images/read_diary_book_ja.png alt="diary book item" width="500"/>
   * もし本を無くしたり捨てたりしても、翌朝に再度配布される本を開けば過去全日分の日記がそのまま読めます。

### 保存場所

* **シングルプレイ**: `.minecraft/saves/<ワールド名>/aidiary/history.json`
  * ワールドセーブデータ内に保存されるため、ワールドのバックアップや別PCへの移行時にも日記が一緒に移動します。
* **外部サーバー**: `.minecraft/aidiary/servers/<サーバー名_IPアドレス>/history.json`

#### 保存場所の注意点

**マルチプレイサーバーでの注意点**  

保存場所のフォルダ名は「サーバー名」と「IPアドレス」でフォルダ名が決まります。
ので、IPアドレス・登録サーバー名が全く同じサーバーでワールドが初期化・リセットされた場合、**日記データは同じファイルに継続して追記されます。**

別の日記として新しく開始したい場合は、以下のいずれかの実施が必要です。

* マルチプレイ一覧でのサーバー表示名を変更する
* 上記フォルダ内の `history.json` を削除・退避する

## ダウンロード

こちらサイトからダウンロードください  
[Modrinth ai-diary](https://modrinth.com/mod/ai-diary/versions#all-versions)

## 設定方法

以下の設定が必要です

1. 依存するmodのインストール
1. GeminiのAPIキーの取得
1. 取得したGeminiのAPIキーをmodに設定する

### 依存するmodのインストール

本modはFabric版とNeoForge版があります。

* **Fabric版**: 以下の依存modをインストールしてください
  * [Fabric API](https://modrinth.com/mod/fabric-api)
  * [Cloth Config API](https://modrinth.com/mod/cloth-config)
* **NeoForge版**: 以下の依存modをインストールしてください
  * [Cloth Config API](https://modrinth.com/mod/cloth-config)

### GeminiのAPIキーの取得

* googleアカウントを用意してください
* [Google AI Studio](https://aistudio.google.com/)にアクセスします
* `Get API key`を選択し、`Create API Key`を選択します
  * ![Select API Key](./images/setup_01_select_get_api_key.png)
* `Create API key in new project`を選択します
  * ![Create API key](./images/setup_02_generate_api_key.png)
* APIキーが生成されますので、コピーしておいてください
  * ![save API Key](./images/setup_03_copy_api_key.png)
  * **注意:** このAPIキーは自分以外の人には見せないようにしましょう

### 取得したGeminiのAPIキーをmodに設定する

#### ver3.1.0以降

* 設定メニューからAPIキーを設定してください
  * ![the config screen](./images/config_screen_ja.png)

#### ver3.1.0まで

* 本modをインストールし、一度Minecraftを起動してください
* Minecraftの起動構成フォルダの`config`フォルダを確認します
  * ![config location](./images/config_01_location.png)
* Fabric/NeoForgeともに `config/aidiary.toml` が作成されますので開いてください (テキストファイルです)
  * ![the config file](./images/config_02_config_file.png)
* `GeminiApikey = ""`という行の内容にAPIキーを記載してください
  * ![the config file](./images/config_03_replace_api_key.png)
* Minecraftを再起動します
  * **注意:** APIキーの設定はMinecraftを再起動しないと反映されません

## 補足(注意事項)

* 現在Gemini APIが無料で利用できることに依存したmodです。  
  将来無料ではなくなった場合に、modが動作できなくなる可能性があります
