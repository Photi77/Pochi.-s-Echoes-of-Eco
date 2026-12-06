# ランドフォーム拡張 引き継ぎ（2026-12-04、大陸の内部まで）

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
| パムッカレ | C（池の水つき） | `pamukkale` | `pamukkale.md` | f41514f |
| 塩原 | B（乾いた所の湖） | `salt_flat` | `climate.md` | 3330b84 |
| レインボーフォレスト | C（気候を使う） | `rainbow_forest` | `rainbow_crystal.md` | 0a81861 |
| 水晶洞窟（鍾乳洞） | 地下（立体） | `crystal_cave` | `rainbow_crystal.md` | （コミット済み） |
| ホットスポット（火山島の列） | A（プレートの拡張） | `hotspot` | `hotspot.md` | （このコミット） |
| 海溝 | A（プレートの拡張） | `trench` | `trench.md` | （ホットスポットと同じコミット） |
| 断層（トランスフォーム） | A（プレートの拡張） | `fault` | `fault.md` | （ホットスポットと同じコミット） |
| プレートの年齢（海の底の深さ） | A（プレートの拡張） | `plate_age` | `plate_age.md` | 192014d |
| 大陸の内部（安定陸塊） | A（プレートの拡張） | `craton` | `craton.md` | （このコミット） |
| メサ（モニュメント・バレー） | C（気候を使う） | `mesa` | `mesa.md` | b67a9cf（試作）、（このコミット） |

- 新しいワールドの既定（`GeoConfig.defaults()`）では、すべて `normal`。`geo.json` の `landforms` に無い既存ワールドには出ない
- 設定の無い旧ワールド（`GeoConfig.legacy()`）の地形は変えていない（4シードで確認済み）
- それぞれ手書きのバイオーム JSON（`src/main/resources/data/pochimod/worldgen/biome/`）を持ち、バイオームの源に「出うる」と知らせるのは `GeoBiomes` と `MultiNoiseBiomeSourceMixin`（TerraBlender は外した）
- マイクラ側は `geo/mc/GeoLandformPlacer`：`trim`（余分を消し、地面から正確な高さまでの空気・水を石で埋める。池の水もここで置く）、`biomes`（モジュール id → バイオーム）、`paint`（モジュールごとの岩の層）、`refillPools`（洞窟の後に池の水を戻す）
- ランドフォームの水（PLAN.md の土台7）は `LandformColumn.water`（NaN なら無し）。池の4方が閉じているかは McSimTest 9番が数える
- 気候の場（土台8）は `geo/climate/ClimateField`（乾燥・暖かさ・風）。数値は `geo.json` の `climate.*`。`salt_flat`・`rainbow_forest`・`mesa`・`climate_biomes` のどれかが有効なワールドだけで作る。塩原の判定と、`climate_biomes` のある新しいワールドではバイオームの気温・湿り気（`ClimateBiomes`、密度関数 `pochimod:geo_climate`。`climate.md` 9章）に使う
- 塩原は `TerrainColumn.salt`（種類は LAND）。湖ごとに、水が流れ出る所（`RiverNetwork.lakeOutlet`）の乾燥で決める。McSimTest 11番が確かめる
- 洞窟（carver）は表面ルールの後に走り、水・方解石・石・土を削る（`overworld_carver_replaceables`）。水を持つ地形の壁には、このタグに無いブロックを使う

## 次の予定（`custom_biomes.md`）

1. プレートの拡張（PLAN.md 土台9）の4つ（ホットスポット・海溝・断層・プレートの年齢）は済んだ。大陸の内部（安定陸塊）も済んだ。プレートの境の年齢の段をならすのも済んだ（`plate_age.md`）。安定陸塊の縁も雑音でやわらげた（`craton.md`）。ホットスポットの続きは古い島の谷を組み込んだ。環礁（裾礁・堡礁も）も組み込んだ。イエローストーン（大陸の上のホットスポット、`yellowstone.md`）も組み込んだ。サンゴ礁のまわりも暖かい海のバイオームにした（`hotspot.md`、landforms の `reef_sea`）
2. 気候の場をバニラのバイオームに使うか（`climate.md` 2.1 の C）→ 済み（2026-12-05、ユーザー決定で C。landforms の `climate_biomes`、`climate.md` 8・9章）

## 確かめ方

- ワールド作成画面（S2、`geo/mc/client/GeoSettingsScreen`）：「標準」のワールドタイプの「カスタマイズ」から。プリセット（`geo/config/GeoPresets`）、スライダー、ランドフォームの頻度、プレートの地図（`geo/world/GeoPreview`、GeoMap だけ、3万2千ブロック四方）。「完了」の値は `GeoConfigStore` の保留になり、次に作る新しいワールドの geo.json に書かれる。ワールド一覧かタイトルに戻ると保留は消える。「ワールドを再作成」は設定を引き継がない（未対応）
- ゲームの中（OP のみ、`geo/mc/GeoCommand`）：`/geo info [x z]` でその列のプレート・川（集水面積）・ランドフォーム・火山・サンゴ礁・水晶洞窟・気候、`/geo locate <id>` でいちばん近いサイト（ランドフォームの id と `volcano`・`caldera`。6万4千ブロックまで、座標をクリックすると /tp が入る）。ワールドは何も変えない
- 試作のコンパイル：`javac -encoding UTF-8 -sourcepath src -d out/classes src/pochimod/tool/*.java`
- 画像：`java -Xmx5g -cp out/classes pochimod.tool.LandformViewer --seed 777 --id <id> --site 0 [--range 40000] --out out/<名前>`（火山・カルデラは `--id stratovolcano` / `caldera`）
- テスト：`java -Xmx6g -cp out/classes pochimod.tool.McSimTest <seed>` を 19980907・777・12345 で。1シード 10〜15 分（カルデラを 6万四方で探すため遅い）。出力は終わるまで grep で止まるので、バックグラウンドで回す
- MOD のビルド：`./gradlew.bat build`
- 既存ワールドが変わらないか：`docs/landforms/wip/tools/Dump.java.txt` で 8万列を書き出し、前のコミットの出力（`git archive HEAD src/pochimod` を別にコンパイル）と `cmp` で比べる
- サーバーでの照合：`docs/landforms/wip/tools/` の `start.sh`・`init.gradle`（runServer の gameDirectory を scratchpad の `game` に向ける）、`Rcon2`（`#waitload` で読み込みを待ち、`#check ラベル コマンド` を数える）、`CProbe`・`GProbe`・`TProbe`（照合のコマンドを作る）、`Scan`（列のブロックを調べる）
  - サーバーは `server.properties` の `max-tick-time=-1`、rcon はポート 25998・パスワード `scratch`
  - forceload は 96 四方を1つずつにする（100 か所をまとめて読み込むと詰まった）
  - 照合用のデータパック（`probe_*` のブロックタグ）はワールドの `datapacks/probe` に置く。scratchpad のワールド w5〜w11 は消えてもよい一時のもの
- 外形の確認：`Unc2`（覆わない列を出す）、池の確認：`Pools`（池の4方を調べる）、池の近景：`PView`、サイトの数：`Count`、断面：`Sec`
- 気候の地図：`ClimateViewer --seed <s> --range 24000 --dry 0.75 --out out/climate_<s>`、塩原の近景：`SaltView <seed> <x> <z> <size> <out>`、塩原のサーバー照合：`SProbe`、レインボーフォレスト：`RView`（珪化木の近景）・`RProbe`（サーバー照合）、ホットスポット：`HotspotViewer <seed> <pick> <out>`（列の全体と、いちばん新しい島）・`HProbe`（サーバー照合）、海溝：`TrenchViewer <seed> <out>`（地図と断面）・`TrProbe`・`FProbe`（海の底の高さを上下に調べる）、断層：`FaultViewer <seed> <out>`（断層あり・なしの地図）・`FtProbe`・`GProbe2`（地面の高さを上下に調べる）、プレートの年齢：`AgeViewer <seed> <out>`（年齢あり・なしの海の深さと、年齢そのもの）・`AProbe`、大陸の内部：`CratonViewer <seed> <out>`（あり・なしの陰影と安定陸塊の強さ）・`GProbe2`、水晶洞窟：`CaveViewer <seed> <pick> <out>`（上から・通路・結晶の部屋）・`CvProbe`（サーバー照合）
- 立体の地形は `geo/cave`。列の高さ（`LandformColumn`）ではなく、ブロックごとの純粋関数。マイクラ側は洞窟（carver）の後に `GeoCavePlacer` が置く
- 新しい数値（`geo.json` の点のつく名前）を足すときは、既定値が範囲に入っているか（McSimTest 15番）。範囲の外だと、作ったワールドを開き直せない
- 張家界の廃止は `no_zhangjia`（`landforms` の中の、地形でない印）で新しいワールドだけ。`GeoLandformPlacer.retire`
- 洞窟（carver）は隣のチャンクからも来る。ランドフォームの見える部分が carver に削られるブロック（水・方解石・テラコッタ・石・土など）なら、`refillPools`（carver の後）で埋め戻す
- パムッカレのサーバー照合：`PProbe`（池の水・底・横・バイオーム・段の頂上）、`Model`（計算の値と実際のブロックを並べる。`Scan` で読む）、`LProbe`（サイトから離れた急な斜面の地面。比べる元）
- Java にパスを渡すときは `E:/mod/...` の形にする（Git Bash の `/e/...` や、`;` でつないだ相対パスは Java に通じない）

## 気づいたこと（今後のため）

- 外形が届かない所は、`trim` が地面から正確な高さまでを石で埋めるので、ゲームでは正確になる。ただし McSimTest 9番は外形の届き方も調べる
- 9番の「水の4ブロック以内の岩」は、コーズウェイだけ海を数えない（川・湖は数える）
- 川の段の breach は高い所ほど深く削る（`breach + breachRise ×（海面からの高さ − 50）`）。閉じた盆地を残すには、それ＋約20より深くする
- 元からある川の谷の「丸い崖」が地形全体にある（ランドフォームとは別の問題。未対応）
- 急な斜面では、ノイズの段の地面が計算と1ずれる列が1割ほどある（ランドフォームとは別。サーバーの照合で「地面」の項目が少し合わないのはこのため）
