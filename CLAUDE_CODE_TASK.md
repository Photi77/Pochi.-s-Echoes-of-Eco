# Claude Code への作業指示：PochiMod に新しい地形生成（GeoMap）を組み込む

> このファイルを Claude Code に読ませて作業を任せる。最初に貼るプロンプトは末尾の「開始プロンプト」を参照。

## 0. 背景（なぜこの作業をするか）

PochiMod（NeoForge、`1.21.11` ブランチ）の地形を、よりリアルな生成に置き換える。地形はマイクラの外で設計・検証済みで、このフォルダの `prototype/` にある。

- **ステップ1**：プレートテクトニクス風の大陸と山脈（`GeoMap`）
- **ステップ2**：川を先に決めて谷を削る（`RiverNetwork` / `RiverField`）。川幅は5〜40ブロック、水面の傾斜は上流1/30〜下流1/500、湖あり
- **ステップ3**：乾いた谷による山の侵食、大河の蛇行
- **ステップ4（今回）**：マイクラへの接続。コードと JSON は用意済みだが、**作成した環境では NeoForge と Minecraft をダウンロードできず、実際のビルドとゲーム内での確認ができていない**。それを Claude Code が行う。

設計方針：PochiMod の方針は「よりリアルだけど、マイクラらしさは残す」。既存の PochiMod のシステム（栄養、地質の `BiomeGeologyCalculator`、季節、エンティティ）には手を入れない。

## 1. このフォルダの中身

```
mod/src/main/java/pochimod/geo/          地形のロジック（マイクラ非依存。prototype と同じコード）
    GeoMap, Noise, GeoSettings, GeoSample  ステップ1
    river/                                 ステップ2・3（RiverNetwork, RiverField, RiverSettings, TerrainColumn）
    world/                                 マイクラとの橋渡し（GeoWorld: キャッシュとバイオーム値、WaterPlan: 水の配置計画）
mod/src/main/java/pochimod/geo/mc/        NeoForge 接続コード（未ビルド）
    GeoFieldFunction                       密度関数 pochimod:geo_field
    GeoWaterPlacer                         川と湖の水を列ごとに置く
    GeoRegistration                        登録（密度関数の型、サーバー停止時のキャッシュ破棄）
    GeoRandomStateAccess                   RandomState に付けるインターフェース
    mixin/RandomStateMixin                 ワールドのシードを密度関数に渡す
    mixin/NoiseBasedChunkGeneratorMixin    buildSurface の直前に水を置く
mod/src/main/resources/
    pochimod_geo.mixins.json
    data/minecraft/dimension_type/overworld.json         高さ Y -64〜639（バニラ1.21.11を元に変更）
    data/minecraft/worldgen/noise_settings/overworld.json  Noise Router を差し替え（同上）
    data/pochimod/worldgen/density_function/*.json         geo_field を使う密度関数
prototype/                                 ビューア（run2.bat）とマイクラなしのテスト（test.bat）
```

## 2. 仕組み（読めば実装の意図がわかるように）

- **地形の高さ**：`pochimod:terrain_y`（`geo_field` の `terrain_y`、`cache_2d` 付き）がステップ3の地面の高さを返す。
  - `pochimod:sloped_cheese` = 0.1 × (terrain_y − y)。バニラの `final_density` の中で `minecraft:overworld/sloped_cheese` を参照している3か所だけを差し替えているので、**洞窟（cheese、spaghetti、noodle、entrances）はバニラのまま動く**。
  - バニラの `final_density` にある上端のフェード（Y240→256 で地形を消す）は、Y620→636 に移動済み。
- **ルーターのその他の出力**：
  - `preliminary_surface_level` = terrain_y（1.21.9以降の項目。地表の高さを直接渡す）
  - `depth` = 0.0078125 × (terrain_y − y)
  - `continents`、`erosion`、`ridges` = geo_field の各値。海・海岸・山頂・川のバイオームが地形と一致するように `GeoWorld` で計算する。川の上では ridges が 0 になり、バニラの川バイオームが選ばれる。
  - `temperature`、`vegetation` はバニラのノイズのまま。
- **シード**：密度関数は JSON から読まれた時点ではシードを知らない。`RandomStateMixin` が `RandomState` のコンストラクタ内の `NoiseRouter#mapAll` を差し替え、`GeoFieldFunction.Marker` を、そのシードの `GeoWorld` を持つ `Bound` に置き換える（ReTerraForged の MixinRandomState と同じ手法）。
- **川と湖の水**：帯水層（Aquifer）は16ブロック間隔で水位を取るので、幅5ブロックの川には粗すぎる。そこで `buildSurface` の先頭で、列ごとに正確な高さで水を置く（`GeoWaterPlacer` と `WaterPlan`）。
  - 地形は4ブロック間隔のセルで補間されるため、細い川筋が少し埋まることがある。川の列では、水を置く高さまでの固体ブロックを水に置き換え、その上に残った固体ブロックは空気にする。
  - 水面が1段下がる場所は `markPosForPostprocessing` で流れを起こし、小さな段差の流れ（早瀬）にする。
- **海の水**：バニラの帯水層のまま。

## 3. 作業手順（段階ごとに確認してから次へ）

### フェーズA：準備
1. リポジトリの状態を確認し、`1.21.11` ブランチから作業ブランチ `feature/geo-worldgen` を作る。
2. 次を調べてメモする。
   - MOD ID とメインクラスの場所、パッケージ名
   - 既存の mixin 設定ファイル
   - `neoforge.mods.toml` の場所
   - NeoForge のバージョン
3. **既存のワールド生成の上書きがないかを確認する**：`data/minecraft/worldgen/noise_settings/overworld.json`、`dimension_type/overworld.json`、`world_preset`、TerraBlender や Biolith の利用、PochiMod の10個のバイオームの登録方法。
   - 衝突する場合は作業を止め、どう統合するかの案を出してユーザーに確認する。
   - **Tectonic と同時に入れると、noise_settings の上書きが衝突する。** この地形生成は Tectonic の役割を置き換えるものなので、開発環境では Tectonic を外す。

### フェーズB：組み込みとビルド
4. `mod/src/main/java/pochimod/geo/**` を PochiMod のソースツリーへコピーする。
   - パッケージは PochiMod の命名に合わせて移す（例：`<PochiModのルートパッケージ>.worldgen.geo`）。IDE のリファクタリングか、一括置換で行う。
   - `mixin` サブパッケージは mixin 設定の `package` と一致させる。
5. `GeoRegistration.register(modEventBus, MOD_ID)` を、メインクラスのコンストラクタから呼ぶ。
6. mixin 設定は `pochimod_geo.mixins.json` をそのまま追加して `neoforge.mods.toml` に `[[mixins]]` で登録するか、既存の設定ファイルに統合する。
7. JSON を `src/main/resources/data/` にコピーする。
   - **MOD ID が `pochimod` でない場合**は、JSON の `pochimod:` を MOD ID に置き換え、`data/pochimod/` フォルダ名も変える。
8. `./gradlew build` でビルドし、コンパイルエラーを直す。
   - 接続コードは、作成環境では形だけのクラスに対してしかコンパイルできていない。実際の 1.21.11 の API と食い違う可能性があるのは次の箇所（コードに `VERIFY` コメントあり）。デコンパイル済みのソース（IDE、または Gradle キャッシュの NeoForge userdev のソース）で確かめる。

| 確認箇所 | 想定している形 |
|---|---|
| `RandomState` のコンストラクタ | `(NoiseGeneratorSettings, HolderGetter<NormalNoise.NoiseParameters>, long)` で、中で `NoiseRouter#mapAll(DensityFunction.Visitor)` を呼ぶ |
| `NoiseBasedChunkGenerator#buildSurface` | `(WorldGenRegion, StructureManager, RandomState, ChunkAccess)` の public メソッドがある |
| `DensityFunction.SimpleFunction` | `fillArray` と `mapAll` に既定の実装があるインターフェース |
| `KeyDispatchDataCodec.of(MapCodec)` / `.codec()` | Tectonic 3.0.19（1.21.11 対応）で使われている形 |
| `Codec.STRING.xmap(...).fieldOf(...).xmap(...)` | DFU の標準 API |
| `ChunkAccess#getSectionIndex` / `getSectionsCount` / `getSection` / `markPosForPostprocessing` / `getOrCreateHeightmapUnprimed` | 1.21 系の名前 |
| `LevelChunkSection#setBlockState(x, y, z, state, boolean)` / `getBlockState(x, y, z)` | 同上 |
| `Heightmap#update(int, int, int, BlockState)` | ローカル座標を受け取る |
| `ServerStoppedEvent`（`net.neoforged.neoforge.event.server`） | NeoForge のイベント |

   名前が違うものは実際の API に合わせて直す。**ロジックは変えない。**

### フェーズC：ゲーム内での確認（`runClient`）
9. 新しいワールドを作る。設定は「ワールドタイプ：標準」、**シード `19980907`**。既存のテスト用ワールドは使わない。消してもいいワールドで行う。
10. ログを確認する。
    - mixin の適用エラーがないこと
    - `[pochimod] geo_field sampled before a seed was attached` が**出ない**こと（出たら RandomStateMixin が効いていない）
11. 地形がプロトタイプと一致するかを座標で確かめる。`/tp` で移動し、F3 の座標と足元のブロックの高さを見る。期待値は `GeoWorld` から計算したもの。地面の高さは、補間により ±2 ブロック程度ずれてよい。

| 座標 (x, z) | 期待値 |
|---|---|
| (0, 0) | 海。海底は Y≈-3、水面は 63 |
| (4401, -3656) | 河口付近の陸。地面は Y≈63 |
| (3916, -4012) | 幅35ブロックの大河の中心。川底は Y≈61、水面は Y64（ブロックでは64段目の水） |
| (5600, 300) | 山地。地面は Y≈223 |
| (6580, 944) | この付近の最高地点。Y≈507 |
| (2864, -5312) | 深い湖。湖底は Y≈70、水面は Y≈124 |

12. 見た目と挙動を確かめる。スクリーンショットを撮って報告する。
    - 川に水があり、水面が1ブロックずつ段になって下流へ下がっている。段差では水が流れている
    - 川の水が岸から溢れて、周りを水浸しにしていない
    - 湖の水面が平らで、出口から川が続いている
    - 海岸に砂浜がある。川の上が川バイオームになっている（F3 で確認）。高い山の頂上に雪がある
    - 洞窟、鉱石、村などの構造物が生成される。スポーン地点が陸上にある
    - 世界の上限が Y639 で、山頂が途中で平らに切れていない
13. 速度を確かめる。チャンクの生成速度が実用的か（飛んで移動して、読み込みが追いつくか）。メモリ使用量も見る。
    - プロトタイプのテストでは、地形の計算は1チャンクあたり約2ms。新しい地域に入った最初だけ、川の計算に数百ミリ秒〜1秒程度かかる。
14. ワールドを保存して読み込み直しても、地形が同じであることを確かめる。

### フェーズD：問題があった場合の切り分け
- **地形がバニラのまま**：noise_settings の上書きが読み込まれていない（データパックの読み込み順、MOD のリソースが入っているか）か、他の MOD が上書きしている。
- **地形が平ら（高さが一定）**：geo_field が 0 を返している。RandomStateMixin の適用と、`GeoFieldFunction.Marker` が `Bound` に置き換わっているかを確認する。置き換えのときにログを出して確かめる。
- **川に水がない／溢れている**：`GeoWaterPlacer` が呼ばれているか（ログ）、`WaterPlan` の範囲を確認する。溢れる場合は、その列の `TerrainColumn`（地面の高さ、水面の高さ、種類）をログに出して、隣の列と比べる。
- **バイオームがおかしい**（海に陸のバイオーム、川に川バイオームが出ない等）：`GeoWorld` の `continents` / `erosion` / `ridges` の値の対応を調整する。ここは調整してよい。
- **段差のある地形（4ブロック単位の筋）**：密度の補間によるもの。目立つ場合は報告する（`size_horizontal` は変えない）。
- **遅い**：`GeoWorld.column` が呼ばれる回数と、地域（`RiverField`）が作られる回数をログで数える。キャッシュが効いているかを見る。
- **原因の調べ方**：PochiMod の進め方どおり、ログを足してデータの流れを追い、部品ごとに切り分けてから直す。

## 4. 調整してよいこと／してはいけないこと

- **調整してよいこと**
  - API の名前合わせ
  - パッケージの移動
  - ログの追加
  - `GeoWorld` のバイオーム値の対応
  - `GeoWaterPlacer` の細部（溢れ対策など）
- **相談が必要なこと**
  - 地形のロジック（`GeoMap`、`river/`）の変更
  - 世界の高さの変更
  - 既存の PochiMod のシステムへの変更
  - 既存の noise_settings の上書きや、バイオームの登録方法との統合方針
- **してはいけないこと**
  - ユーザーの既存ワールドを消す・上書きする
  - リモートへの push（コミットまで。push はユーザーの確認後）

地形のロジックを変えたときは、`prototype/` 側のコードも同じように直す。そのうえで `prototype/test.bat`（`McSimTest`、5項目）が全部通ることを確かめる。プロトタイプとMODのコードは同じ内容を保つ。

## 5. コミットと報告

- フェーズごとに小さくコミットする。例：
  - 「GeoMap コアを追加」
  - 「geo_field 密度関数と Mixin を追加」
  - 「overworld の noise_settings と dimension_type を差し替え」
  - 「API 名を 1.21.11 に合わせて修正」
- 最後に次をまとめて報告する。
  - 変更したファイルの一覧
  - フェーズCの確認結果（座標の表の実測値、スクリーンショット）
  - 直した箇所（特に `VERIFY` の項目の実際の形）
  - 残った問題と次の提案

## 6. 合格基準

- [ ] `./gradlew build` が通る
- [ ] シード 19980907 の新しいワールドで、座標の表の期待値と地面の高さが ±3 ブロック以内で一致する
- [ ] 大河に水があり、溢れていない。湖がある
- [ ] 洞窟、鉱石、構造物、スポーンが正常
- [ ] 保存して読み込み直しても地形が変わらない
- [ ] 既存の PochiMod の機能が壊れていない（起動してアイテムやエンティティを確認する）

---

## 開始プロンプト（Claude Code に最初に貼る文）

```
PochiMod の 1.21.11 ブランチに、新しい地形生成（GeoMap）を組み込んでほしい。
指示書は <このフォルダのパス>/CLAUDE_CODE_TASK.md。最初に全部読んで、フェーズAの調査結果と作業計画を報告してから進めて。
フェーズごとに確認しながら進め、地形ロジックの変更や既存システムとの統合方針で迷ったら止めて相談して。push はしないで。
```
