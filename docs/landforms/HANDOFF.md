# ランドフォーム拡張 引き継ぎ（2026-12-02）

新しいチャットで続きをするための記録。まずこれと `PLAN.md`、`custom_biomes.md` を読む。

## 守ること（指示書とユーザーの決まり）

- 返答は日本語。正直に報告し、確かめていないことは「未確認」と書く
- 既存のワールドを壊さない・上書きしない。地形の決定性を壊さない（順番に依存しない）
- push しない。コミットはユーザーに言われたときだけ
- 地形以外（栄養など）に触らない
- 試作の `geo`（`src/pochimod/geo`）と MOD の `geo`（`src/main/java/net/pochi/pochimod/geo`）は、組み込むときに一致させる（package 名だけ違う）
- 新しい地形は 資料 → 試作の画像と数字 → ユーザーの了承 → MOD に組み込み → サーバーで照合 の順
- 見た目全体が変わる変更・既定値の変更・気候でバイオームを選ぶことは相談する
- コミットに混ぜない：`run.bat`、`run2.bat`、`run2.sh`、`README.md`、`CLAUDE_CODE_TASK.md`（ユーザーの未コミットの変更）、ステージ済みの `CLAUDE_CODE_TASK_LANDFORMS.md`。コミットは `git commit -- <ファイル>` で対象を限る
- 1チャンクあたり約 10 ms 以内

## できたもの（ブランチ `feature/landforms`、push なし）

| 地形 | 段 | id | 資料 | コミット |
|---|---|---|---|---|
| 武陵源 | C | `wulingyuan` | `wulingyuan.md` | 9660153 |
| 成層火山 | A | `stratovolcano` | `stratovolcano.md` | 938e46c |
| カルデラ | A（火山の一部） | `caldera` | `caldera.md` | 11b911c |
| タワーカルスト | C | `tower_karst` | `tower_karst.md` | 11b911c、7daa071 |
| テプイ（ギアナ高地） | C | `tepui` | `tepui.md` | 20a8c13 |
| カッパドキア | C | `cappadocia` | `cappadocia.md` | 20a8c13 |
| ジャイアンツ・コーズウェイ | C | `basalt_coast` | `basalt_coast.md` | 20a8c13 |

- 新しいワールドの既定（`GeoConfig.defaults()`）では、すべて `normal`。`geo.json` の `landforms` に無い既存ワールドには出ない
- 設定の無い旧ワールド（`GeoConfig.legacy()`）の地形は変えていない（4シードで確認済み）
- それぞれ手書きのバイオーム JSON（`src/main/resources/data/pochimod/worldgen/biome/`）を持ち、TerraBlender の地域に気候の届かない点で登録している（`ModOverworldRareRegion`、10f〜14f）
- マイクラ側は `geo/mc/GeoLandformPlacer`：`trim`（余分を消し、地面から正確な高さまでの空気・水を石で埋める）、`biomes`（モジュール id → バイオーム）、`paint`（モジュールごとの岩の層）

## 保留中：パムッカレ（ユーザーが「形状をもう少し練りたい」と保留）

- 試作：`src/pochimod/geo/landform/Pamukkale.java`、`PamukkaleSettings.java`、`docs/landforms/pamukkale.md`（未コミット）
- まだ `Landforms.modules` に入れていない（入れると試作が既定で動く。設定・既定も未）
- 池の水の仕組み（PLAN.md の土台7）は試作用の写しだけにある：`docs/landforms/wip/pamukkale/`
  - `LandformColumn.java.txt`：`water`（池の水面、NaN なら無し）を足し、3引数の互換コンストラクタを残した
  - `LandformLayer.java.txt`：`clamp` で `water` を引き継ぐ（1行）
  - `LandformViewer.java.txt`：池を水として描く
  - 試すには、この3つと `Landforms.modules` に `new Pamukkale(PamukkaleSettings.defaults())` を足したものを、別の `-sourcepath`（例：scratchpad の `ksrc`）に置いて `src` より先に読ませてコンパイルする
- 今の状態：池が横に開いた列 0（3シード×5サイト）、外形が覆わない列 0。最後の直しで筋ごとにずらした池・1ブロックずつの小さな段・曲がった壁を入れた
- ユーザーの意見の履歴：「池の形状が規則的すぎる」「段々に連なる形状が少ない」→ 直したが、さらに練りたいとのこと
- MOD に組み込むときに要るもの：上の水の仕組みを本体へ、`GeoLandformPlacer` で水を置く（trim の後、`floor(exact)+1`〜`floor(water)`）、白い石灰華（`ModBlocks.PAMMUKALE_BLOCK` と方解石）、バイオーム、サーバーで池から水がこぼれないかの照合

## 次の予定（`custom_biomes.md`）

1. パムッカレの形を練る（ユーザーと相談）
2. 塩原（気候の場＝土台8 が先に要る）
3. 虹の木・水晶洞窟：TerraBlender の代わりに「気候の値からバイオームを選ぶ小さな仕組み」を自前で作る（ユーザー決定）
4. 張家界の廃止、TerraBlender を外す（自作バイオームをすべて置き換えてから）

## 確かめ方

- 試作のコンパイル：`javac -encoding UTF-8 -sourcepath src -d out/classes src/pochimod/tool/*.java`
- 画像：`java -Xmx5g -cp out/classes pochimod.tool.LandformViewer --seed 777 --id <id> --site 0 [--range 40000] --out out/<名前>`（火山・カルデラは `--id stratovolcano` / `caldera`）
- テスト：`java -Xmx6g -cp out/classes pochimod.tool.McSimTest <seed>` を 19980907・777・12345 で。1シード 10〜15 分（カルデラを 6万四方で探すため遅い）。出力は終わるまで grep で止まるので、バックグラウンドで回す
- MOD のビルド：`./gradlew.bat build`
- 既存ワールドが変わらないか：`docs/landforms/wip/tools/Dump.java.txt` で 8万列を書き出し、前のコミットの出力（`git archive HEAD src/pochimod` を別にコンパイル）と `cmp` で比べる
- サーバーでの照合：`docs/landforms/wip/tools/` の `start.sh`・`init.gradle`（runServer の gameDirectory を scratchpad の `game` に向ける）、`Rcon2`（`#waitload` で読み込みを待ち、`#check ラベル コマンド` を数える）、`CProbe`・`GProbe`・`TProbe`（照合のコマンドを作る）、`Scan`（列のブロックを調べる）
  - サーバーは `server.properties` の `max-tick-time=-1`、rcon はポート 25998・パスワード `scratch`
  - forceload は 96 四方を1つずつにする（100 か所をまとめて読み込むと詰まった）
  - 照合用のデータパック（`probe_*` のブロックタグ）はワールドの `datapacks/probe` に置く。scratchpad のワールド w5〜w11 は消えてもよい一時のもの
- 外形の確認：`Unc2`（覆わない列を出す）、池の確認：`Pools`（池の4方を調べる）、池の近景：`PView`

## 気づいたこと（今後のため）

- 外形が届かない所は、`trim` が地面から正確な高さまでを石で埋めるので、ゲームでは正確になる。ただし McSimTest 9番は外形の届き方も調べる
- 9番の「水の4ブロック以内の岩」は、コーズウェイだけ海を数えない（川・湖は数える）
- 川の段の breach は高い所ほど深く削る（`breach + breachRise ×（海面からの高さ − 50）`）。閉じた盆地を残すには、それ＋約20より深くする
- 元からある川の谷の「丸い崖」が地形全体にある（ランドフォームとは別の問題。未対応）
