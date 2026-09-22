# AI Diary v4.0.0
 
## 日本語
 
日記保存・閲覧機能（Book UI）を追加した大型アップデート **v4.0.0** です！（Fabric & NeoForge）
 
### 主な新機能
- **日記の自動保存機能**:
  - 生成された日記がワールドごと（シングルプレイ）またはサーバーごと（マルチプレイ）に自動でファイル（`history.json`）へ保存されます。
  - ワールドセーブデータ内に格納されるため、バックアップや別PCへの移行時にも日記データが保持されます。
- **ゲーム内本（Book UI）による閲覧**:
  - チャット欄の日記末尾に表示される `[📖 日記を開く]` リンク、または `/aidiary open` コマンドで、いつでも過去の日記を見開き本画面で振り返ることができます。
  - 長文日記の自動行折り返し（フォント幅基準）および複数ページへの自動ページネーションに対応。
  - 設定で「日記本アイテムを配布 (シングルプレイ専用)」を ON にすると、シングルプレイ時にインベントリへ特製「AI Diary」本アイテムが自動配布されます（デフォルトはインベントリを圧迫しないよう **OFF**）。
 
### 変更点・改善
- **Gemini モデルの更新**: 使用する AI モデルを `gemini-3.1-flash-lite` に更新し、安定性と応答品質を向上
 
---
 
## English
 
The new Diary History & Book UI feature! (Fabric & NeoForge)
 
### Key Features
- **Automatic Diary Persistence**:
  - Automatically saves generated diary entries to `history.json` per world (singleplayer) or per server (multiplayer).
  - Stored inside world saves so your adventure logs stay with your world during backups or migrations.
- **In-Game Book Screen (Book UI)**:
  - Open and read past diaries anytime via the `[📖 Open Diary]` link in chat or the `/aidiary open` client command.
  - Automatic font-width text wrapping and pagination for long entries across multiple pages.
  - Optional "Give Diary Book Item (Single Play Only)" setting to receive an "AI Diary" book item in singleplayer (defaults to **OFF** to preserve inventory space).
 
### Improvements & Fixes
- **Gemini Model Update**: Updated AI model to `gemini-3.1-flash-lite` for better stability, loosened rate limits, and refined output quality.

