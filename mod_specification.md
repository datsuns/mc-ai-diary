# Mod Specification - AI Diary (Diary History & Book Feature)

- **Mod Name**: AI Diary
- **Mod ID**: `aidiary`
- **Target Minecraft Version**: 26.4.1
- **Platforms**: Fabric & NeoForge (Multi-loader)

---

## 1. 概要 (Overview)
AIによって自動生成されたマイクラ日記をワールド/サーバーごとに保存し、ゲーム内で本（Book UI）を開いていつでも過去の日記を振り返ることができる機能を追加する。

---

## 2. データ保存設計 (Storage Design)

### 2.1 保存場所 (File Location)
* **シングルプレイ**:
  * パス: `.minecraft/saves/<world_name>/aidiary/history.json`
  * ワールドのセーブデータ内に格納され、ワールドデータと共に持ち運び・バックアップが可能。
* **外部サーバー (マルチプレイ)**:
  * パス: `.minecraft/aidiary/servers/<sanitized_server_name_ip>/history.json`
  * マルチサーバー一覧の「サーバー名」と「IPアドレス」を組み合わせたフォルダ名で分離保存。
  * ※同一サーバー名・IPアドレスのサーバーでワールド初期化が行われた場合は日記が継続されるため、README等で案内を記載する。

### 2.2 データフォーマット (`history.json`)
```json
[
  {
    "day": 1,
    "timestamp": 1726900000000,
    "text": "1日目の日記本文..."
  },
  {
    "day": 2,
    "timestamp": 1726986400000,
    "text": "2日目の日記本文..."
  }
]
```

---

## 3. アイテムおよび閲覧UI設計 (Item & Book UI)

### 3.1 アイテム自動配布 (Auto Delivery)
* **設定オプション**: `giveDiaryBook` (デフォルト: **OFF**)
  * 設定画面（Mod Menu / NeoForge Config）または設定ファイルから ON/OFF を切り替え可能。
  * デフォルト（OFF）の場合、本アイテムはインベントリに追加されず、チャットリンクや `/aidiary open` コマンドで閲覧します。
* **対象環境**: シングルプレイ（Integrated Server）環境かつ上記オプションが ON の場合。
* **配布タイミング**: 朝になり日記が生成されたタイミング。
* **配布条件**: プレイヤーのインベントリに「AI Diary」が存在しない場合のみ1冊付与（`ServerPlayer` 経由でプレイヤーデータに永続化）。
  * 以前に配布された本を捨てていても、翌朝に再度配布される。
* **アイテム構成**:
  * バニラの `minecraft:written_book` をベースとする。
  * タイトル: `AI Diary`
  * 著者: `Gemini AI`
  * 説明文（Lore）: `Right-click to read your adventure diary`
  * ※新規カスタムアイテムのレジストリ登録を行わないため、外部サーバー接続時もハンドシェイクの不一致やクラッシュが起きない。

### 3.2 日記閲覧画面 (Book View UI)
* **起動トリガー**:
  1. インベントリ内の「AI Diary」を右クリック。
  2. チャットに日記が投稿された際の `[📖 日記を開く]` をクリック。
* **画面構成**:
  * バニラの本画面（`BookViewScreen`）を利用。
  * 現在のワールド/サーバーの `history.json` から過去全履歴を動的に読み込み、各日の日記をページ化。
  * **初期表示ページ**: 最新の日記ページを表示（左へページをめくることで過去の日記へ遡れる）。
  * 日記が1件もない場合は「まだ日記が記録されていません」と表示。

---

## 4. 外部サーバーへの配慮 (Multiplayer Safety)
* 外部サーバー接続時はクライアント側からインベントリ付与を行わず、チャットの `[📖 日記を開く]` リンク経由で本画面を開く。
* レジストリ変更を行わない完全なクライアントセーフ設計を維持。
