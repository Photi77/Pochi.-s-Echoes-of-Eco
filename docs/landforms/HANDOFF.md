# ランドフォーム拡張 引き継ぎ（2026-12-07 更新、メサ・S1〜S3 まで）

新しいチャットで続きをするための記録。まずこれと `PLAN.md`（付録を含む）を読む。地形の不具合と小さな残りは `docs/BUGS.md` の「地形」（L-xx）にまとめてある。

資料は 1 つの作業に 1 つ：`volcano.md`（成層火山・カルデラ）、`hotspot.md`（火山島の列・環礁・イエローストーン）、`plates.md`（海溝・断層・プレートの年齢・大陸の内部）、`climate.md`（気候の場・塩原・案 C）、`rainbow_crystal.md`（レインボーフォレスト・水晶洞窟）、ほかは地形ごと（2026-12-07 にまとめ直した）。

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
| 成層火山 | A | `stratovolcano` | `volcano.md` | 938e46c |
| カルデラ | A（火山の一部） | `caldera` | `volcano.md` | 11b911c |
| タワーカルスト | C | `tower_karst` | `tower_karst.md` | 11b911c、7daa071 |
| テプイ（ギアナ高地） | C | `tepui` | `tepui.md` | 20a8c13 |
| カッパドキア | C | `cappadocia` | `cappadocia.md` | 20a8c13 |
| ジャイアンツ・コーズウェイ | C | `basalt_coast` | `basalt_coast.md` | 20a8c13 |
| パムッカレ | C（池の水つき） | `pamukkale` | `pamukkale.md` | f41514f |
| 塩原 | B（乾いた所の湖） | `salt_flat` | `climate.md` | 3330b84 |
| レインボーフォレスト | C（気候を使う） | `rainbow_forest` | `rainbow_crystal.md` | 0a81861 |
| 水晶洞窟（鍾乳洞） | 地下（立体） | `crystal_cave` | `rainbow_crystal.md` | a998d67 |
| ホットスポット（火山島の列） | A（プレートの拡張） | `hotspot` | `hotspot.md` | ea54f13、f168683（谷）、f2c98fd（溶岩湖） |
| 環礁・裾礁・堡礁 | A（ホットスポットの一部） | `atoll`・`reef_sea` | `hotspot.md` | 389f9d6 |
| イエローストーン | A（大陸の上のホットスポット） | `yellowstone` | `hotspot.md` | 29100a0 |
| 海溝 | A（プレートの拡張） | `trench` | `plates.md` | ea54f13 |
| 断層（トランスフォーム） | A（プレートの拡張） | `fault` | `plates.md` | ea54f13 |
| プレートの年齢（海の底の深さ） | A（プレートの拡張） | `plate_age` | `plates.md` | 192014d、4bd752a（段をならす） |
| 大陸の内部（安定陸塊） | A（プレートの拡張） | `craton` | `plates.md` | b3f3ab4、531b6ca（縁） |
| メサ（モニュメント・バレー） | C（気候を使う） | `mesa` | `mesa.md` | b67a9cf（試作）、171146e |
| 気候でバイオームを選ぶ（案 C） | 気候 | `climate_biomes` | `climate.md` 8・9章 | 8589e88 |
| 設定ファイル（S1） | 設定 | `geo.json` | `PLAN.md` 5章 | （以前） |
| 確かめるコマンド `/geo`（S3） | 道具 | — | この md の「確かめ方」 | 501d801 |
| ワールド作成画面（S2） | 設定 | — | この md の「確かめ方」 | 428672e |

- 新しいワールドの既定（`GeoConfig.defaults()`）では、すべて `normal`。`geo.json` の `landforms` に無い既存ワールドには出ない
- 設定の無い旧ワールド（`GeoConfig.legacy()`）の地形は変えていない（4シードで確認済み）
- それぞれ手書きのバイオーム JSON（`src/main/resources/data/pochimod/worldgen/biome/`）を持ち、バイオームの源に「出うる」と知らせるのは `GeoBiomes` と `MultiNoiseBiomeSourceMixin`（TerraBlender は外した）
- マイクラ側は `geo/mc/GeoLandformPlacer`：`trim`（余分を消し、地面から正確な高さまでの空気・水を石で埋める。池の水もここで置く）、`biomes`（モジュール id → バイオーム）、`paint`（モジュールごとの岩の層）、`refillPools`（洞窟の後に池の水を戻す）
- ランドフォームの水（PLAN.md の土台7）は `LandformColumn.water`（NaN なら無し）。池の4方が閉じているかは McSimTest 9番が数える
- 気候の場（土台8）は `geo/climate/ClimateField`（乾燥・暖かさ・風）。数値は `geo.json` の `climate.*`。`salt_flat`・`rainbow_forest`・`mesa`・`climate_biomes` のどれかが有効なワールドだけで作る。塩原の判定と、`climate_biomes` のある新しいワールドではバイオームの気温・湿り気（`ClimateBiomes`、密度関数 `pochimod:geo_climate`。`climate.md` 9章）に使う
- 塩原は `TerrainColumn.salt`（種類は LAND）。湖ごとに、水が流れ出る所（`RiverNetwork.lakeOutlet`）の乾燥で決める。McSimTest 11番が確かめる
- 構造物：新しいワールド（landforms の `no_site_structures`）では、地上の構造物がランドフォームのサイトの中で始まらない（`geo/mc/mixin/StructureMixin`、BUGS.md L-06）
- 洞窟（carver）は表面ルールの後に走り、水・方解石・石・土を削る（`overworld_carver_replaceables`）。水を持つ地形の壁には、このタグに無いブロックを使う

## 次の予定（2026-12-07、ユーザーの方針：残りの地形・気候・細かな不具合）

### 残りの地形（`CLAUDE_CODE_TASK_LANDFORMS.md` 3章のうち、まだのもの）

| 地形 | 段 | 難しさ | メモ |
|---|---|---|---|
| 山間盆地 | A | ★2 | **2026-12-09 に組み込み**（`intermontane_basin`、basin.md、既定オン）。山脈の中の平らな盆地、川が流れ出る |
| 地塁・地溝（ブロック山地） | A | ★2 | **2026-12-08 に組み込み**（`horst_graben`、horst_graben.md）。大陸どうしの裂け目だけ。谷に細長い湖ができることがある |
| 地溝帯と地溝湖 | A | ★3 | **2026-12-08 に組み込み**（`horst_graben_lakes`、horst_graben.md）。谷の底をまだらに下げ、細長い湖に。裂け目の湖 1〜6% → 3〜7% |
| 褶曲山地 | A | ★2 | **2026-12-09 に組み込み**（`fold_mountains`、fold.md）。既定オフ、作成画面で選べる（ユーザーの判断） |
| 楯状火山 | A | ★2 | **2026-12-09 に組み込み**（`shield_volcano`、shield.md）。陸の上の広いドーム・山頂カルデラ・リフトゾーン |
| インゼルベルク（ウルル型） | C | ★1 | **2026-12-08 に組み込み済み**（`inselberg`、inselberg.md） |
| カルスト台地（ドリーネ） | 川の後 | ★2 | **2026-12-08 に組み込み**（`doline`、doline.md）。場所はタワーカルストと同じ石灰岩の地域 |
| 海食崖・海食柱 | 川の後 | ★2 | **2026-12-09 に組み込み**（`sea_cliff`、sea_cliff.md）。サーバーでの確認はまだ |
| 峡谷（グランドキャニオン型） | A | ★3 | **2026-12-09 に組み込み**（`canyon`、canyon.md）。乾いた所の高原と、段々の壁の峡谷・支谷。壁は badlands |
| リアス式海岸 | A | ★3 | **2026-12-09 に組み込み**（`ria`、ria.md）。枝分かれした入り江を段A で掘る |
| フィヨルド | A | ★4 | **2026-12-10 に組み込み**（`fjord`、glacial.md）。過去の氷河の強さ（`GlacialField`）が強い山がちな海岸に、敷居のある深い U 字谷の入り江と懸谷 |
| 氷河地形（U字谷・カール・ホルン） | A | ★4 | **2026-12-10 に組み込み**（`glacial_valleys`、glacial.md 3章）。氷の強い高い頂のまわりにカール 2〜4 つ（カール湖）、そこから U 字谷が下る（段々、谷の終わりに細長い湖） |
| 砂州・扇状地・三角州 | B | ★3〜4 | **2026-12-10 に組み込み**（`delta`・`alluvial_fan`・`sand_bar`、sediment.md）。川の後で列を変える。三角州は河口から沖へ扇形の低い陸と分流、扇状地は山の出口の円錐、砂州は鉤の砂嘴と潟を囲む沿岸州 |

土台では、地質の場（PLAN.md 3.2 の 6、`geo/geology/GeologyField`）がまだ無い。

### 気候

1. 案 C をゲームの中で見る（地表・木・雪の見え方）。見た目で直すところがあれば直す
2. 分位表：**2026-12-08 に済み**。3 シードの平均ではシードどうしの違いが残るので、新しいワールドは自分の気候の分位を測る（`climate_own_quantiles`、climate.md 11章）。12345 の暑・乾 32% → 21%
3. 過去の氷河の強さ：**2026-12-10 に済み**（`geo/climate/GlacialField`、glacial.md）
4. 湿地：2026-12-08 に `wetlands` で出るようにした（それまで 0%。climate.md 10章）
4. `climate.md` 7章の「確かめていないこと」

### 細かな不具合

`docs/BUGS.md` の「地形」（L-01〜L-16）。

## 確かめ方

- ワールド作成画面（S2、`geo/mc/client/GeoSettingsScreen`）：「標準」のワールドタイプの「カスタマイズ」から。プリセット（`geo/config/GeoPresets`）、スライダー、ランドフォームの頻度、プレートの地図（`geo/world/GeoPreview`、GeoMap だけ、3万2千ブロック四方）。「完了」の値は `GeoConfigStore` の保留になり、次に作る新しいワールドの geo.json に書かれる。ワールド一覧かタイトルに戻ると保留は消える。「ワールドを再作成」は設定を引き継がない（未対応）
- ゲームの中（OP のみ、`geo/mc/GeoCommand`）：`/geo info [x z]` でその列のプレート・川（集水面積）・ランドフォーム・火山・サンゴ礁・水晶洞窟・気候、`/geo locate <id>` でいちばん近いサイト（ランドフォームの id と `volcano`・`caldera`・`hotspot`・`atoll`・`yellowstone`。6万4千ブロックまで、座標をクリックすると /tp が入る。`salt_flat` は重いので別のスレッドで 1万6千ブロックまで）。ワールドは何も変えない。バニラの `/locate biome pochimod:<ランドフォーム>` も、同じサイトを探して答える（`GeoBiomeLocate`、6400 四方まで）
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
- 元からある川の谷の「丸い崖」が地形全体にある（BUGS.md L-01）
- 急な斜面では、ノイズの段の地面が計算と1ずれる列が1割ほどある（BUGS.md L-02。サーバーの照合で「地面」の項目が少し合わないのはこのため）
