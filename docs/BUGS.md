# 不具合一覧

- 優先度：**P0** クラッシュ・データ消失 / **P1** 機能が動かない / **P2** 動くが 1.21.1 と挙動が違う / **P3** 見た目
- 状態：`未着手` / `調査中` / `修正済み（未確認）` / `確認済み`
- 「根拠」は、原因を何で確かめたかを示す。`ソース確認` は 1.21.11 のデコンパイル済みソースで裏を取ったもの。`推定` はまだ実行して確かめていないもの

## 栄養・GUI（今回の対象）

| ID | 分野 | 症状 | 再現手順 | 推定原因 | 優先度 | 状態 |
|---|---|---|---|---|---|---|
| N-01 | GUI | Vital Check を使うと、画面が開かずに落ちる（または例外が出る） | ワールドに入る → Vital Check を右クリック | 1.21.6 以降、`Screen.renderWithTooltipAndSubtitles` が先に `renderBackground` を呼ぶ。`VitalCheckScreen.render` の中でも呼んでいるので、ぼかしが2回かかり、`GuiRenderState.blurBeforeThisStratum` が `IllegalStateException("Can only blur once per frame")` を出す（ぼかしの設定が 0 なら落ちない）。根拠：ソース確認 | P0 | 修正済み（未確認） 31e950e |
| N-02 | GUI | Vital Check の画面と HUD に、文字が1つも出ない | N-01 を直したあとで画面を開く。HUD は常に見える | 1.21.6 以降、`GuiGraphics.drawString` はアルファ値が 0 の色を描かない（`ARGB.alpha(color) != 0` の確認）。1.21.1 では `Font` がアルファを自動で補っていた。`0xFFFFFF` を使っている箇所が全滅する。根拠：ソース確認 | P1 | 修正済み（未確認） 31e950e |
| N-03 | GUI | Vital Check の栄養素バーの中身（色）が見えない | 画面を開く | `NutritionType` の色が `0xFFDD55` のようにアルファなしで、`fill` に渡すと透明になる。**1.21.1 でも同じだった可能性が高い**（fill は 1.21.1 でもアルファを補わない）。根拠：推定 | P3 | 修正済み（未確認、2026-12-01） |
| N-04 | GUI | 画面とツールチップの文字が、翻訳キーのまま出る（`gui.pochimod.vital_check.title` など） | 画面を開く | lang にキーがない。1.21.1 は `yourmod.*` で、そちらも未登録だった。さらに 1.21.11 では、生成済みの lang（`src/generated/resources/assets/pochimod/lang/*.json`）そのものがコミット 247abf6 で消えている（G-01 を参照） | P3 | ユーザーが対応 |
| N-05 | 栄養 | 尻尾ベルトを装備できない。蓄える、尻尾を切る、速度ボーナスがすべて動かない | ベルトを持って脚の装備欄に入れようとする | `LeopardGeckoArmor` が `Item` を継承するだけで、素材と部位を捨てている。1.21.2 以降の防具は `Item.Properties#humanoidArmor(material, type)`（Equippable コンポーネント）が必要。耐久値もないので、尻尾を切るときの耐久消費も効かない。根拠：コード確認 | P1 | 修正済み（未確認） f5d7454。耐久値は N-17 で追加 |
| N-06 | 栄養 | 栄養系の食べ物（ARROW、INV、MOON、HABU など15種）を食べても、効果が付かない | 該当する食べ物を食べる | `ModFoods` の移行で `.effect(...)` がすべて消えた。1.21.2 以降の効果は `Consumable` の `onConsume(ApplyStatusEffectsConsumeEffect)` で付ける | P1 | 対応不要。効果付きの定義（ARROW など）は 1.21.1 でもどのアイテムからも使われていなかった。f1513cf でコメントに記録 |
| N-07 | 栄養 | `ModFoods` を使う食べ物で、満腹度の回復量（saturation）と食べる速さが 1.21.1 と違う | VEGETABLE1〜4、FRYPAN5〜8 の食べ物を食べる | `saturationModifier(m)` を `new FoodProperties(n, m, false)` に置き換えたので、旧 n×m×2 が新 m になった（例：FRYPAN5 は 12 → 1.2）。`.fast()`（食べる時間 0.8 秒）もなくなった | P2 | 修正済み（未確認） f1513cf |
| N-08 | 互換 | Pam's HC2 などの JSON 設定（`nutrition_compat.json`）が反映されない | 設定ファイルに値を書いて、クラフトや食事を試す | `JsonNutritionRegistry.load()` がどこからも呼ばれていない。※1.21.1 にはなかったクラス | P1 | 未着手 |
| N-09 | 栄養 | 栄養→満腹度の同期を設定で ON にしても動かない | `vital.toml` で `enableNutritionHungerSync=true` | `NutritionHungerSyncHandler` がイベントバスに登録されていない。※1.21.1 にはなかった機能 | P1 | 未着手 |
| N-10 | 栄養 | 食べ物を**どのレシピで**作っても、結果に材料の栄養の合計が書き込まれる（バニラのパンなども対象）。`quality_shapeless` では、レシピが書いた値をハンドラが上書きする | 小麦3つでパンを作り、ツールチップを見る | `CraftingNutritionInheritanceHandler`（1.21.11 で追加・未コミット）。1.21.1 の挙動ではない。**意図した変更かどうか、ユーザーに確認が必要** | P2 | 仕様（ユーザーが確認、2026-11-30） |
| N-11 | 栄養 | 食べたときと、クラフトや精錬で、栄養の決め方が違う（食べたときは Resolver を使わない） | Registry にない独自の食べ物を食べる → 0、クラフトの材料にする → 推定値 | `FoodEatEventHandler` は NBT → Registry だけを見る。食べたときの処理は 1.21.1 と同じなので、移行のバグではない。設計の確認事項 | P2 | 確認待ち |
| N-12 | 栄養 | 走っている間、ログが INFO で何度も出る | ダッシュし続ける | `ActionBasedConsumptionHandler` の 88、98 行目の `LOGGER.info`（1.21.1 と同じ） | P3 | 修正済み（未確認、2026-12-01） |
| N-13 | 栄養 | 尻尾ベルトのメッセージと、一部のコメントが文字化けしている | ベルトを付けて満腹のときに食べる | Shift_JIS と UTF-8 の取り違えで、ソースの中の文字列が壊れている（`LeopardGeckoArmorEventHandler`、`ActionBasedConsumptionHandler`）。1.21.1 も同じ | P3 | 修正済み（未確認、2026-12-01） |
| N-14 | アイテム | Vital Check のテクスチャが紫と黒になる | インベントリで見る | 起動ログ：`Missing textures in model pochimod:item/vital_check`。`textures/item/vital_check.png` がない | P3 | 未着手 |
| N-15 | 栄養 | 設計にある「壊血病、痛風、糖尿病」などの病名が出ない | — | 1.21.1 にも 1.21.11 にも実装がない。レベルに応じてバニラの効果を付けるだけ。移行のバグではない | — | 記録のみ |
| N-17 | 栄養 | 尻尾を切る（自切）が、手動でも自動でも発動しない。発動したとしても、再生中のまま戻らない | ベルトを付けて HP30%以下になる、または Shift を長押しする | ①ベルトに耐久値がない（最大耐久 0）ので、`耐久値 + 50 > 最大耐久` の判定で必ず止まる。②再生の残り時間を減らす `LeopardGeckoArmor.onArmorTick` を、どこからも呼んでいない（`@Override` でもない）。**どちらも 1.21.1 と同じ**で、移行のバグではない。直すには、耐久値を付けるかどうかを決める必要がある | P1 | 修正済み（未確認）。ユーザーの指示で直した（2026-11-30）。耐久値 250（自切5回分、仮の値）、修理は羽根、装備中に毎 tick onArmorTick を呼んで再生時間を進める |
| N-18 | 描画 | 尻尾ベルトを付けても、体に見た目が出ない（またはテクスチャがない） | ベルトを装備する | 1.21.4 以降の装備の見た目には `assets/pochimod/equipment/leopa.json` と `textures/entity/equipment/humanoid_leggings/leopa.png` が必要だが、どちらもない。1.21.1 でも、テクスチャが `assets/minecraft/` に置かれていて、参照先の `pochimod` とずれていた | P3 | 未着手 |
| N-19 | 描画 | 左下の栄養ゲージ（HUD）が、F3 を閉じていても出ない | デバッグ項目（`run/debug-profile.json` の `minecraft:biome` など）を1つでも「常に表示」にしてワールドに入る | HUD は `getDebugOverlay().showDebugScreen()` が true のとき描かない。1.21.9 以降、この関数は「常に表示」の項目が1つでもあれば、F3 を閉じていても true を返す。ユーザーの環境では biome が alwaysOn だった | P0 | 修正済み（未確認）。F3 を開いているか（`debugEntries.isOverlayVisible()`）だけで判断するようにした |
| N-16 | 同期 | （起きる可能性）専用サーバーで、クライアント専用のクラスを読み込んで落ちる | 専用サーバーで起動 → Vital Check を使う、など | `VitalCheckItem` が `Minecraft` と `VitalCheckScreen` を直接 import している。`@OnlyIn` も外された。`SyncVitalDataPacket` の dist 確認も消えた。根拠：推定（専用サーバーでは未確認） | P0? | 修正済み（未確認） 31e950e。VitalCheckItem から client の import をなくした。パケット側は playToClient かつラムダの中だけで参照するので変更なし |
| N-20 | 栄養 | 不足や過剰の効果が切れ切れになる（200 tick のうち 120 tick だけ） | タンパク質を 30 にして様子を見る | `VitalDebuffHandler.addEffects` が、同じ強さの効果が残っていると付け直さない。100 tick ごとの確認のとき残り 20 tick なので、切れてから次の確認まで空く。根拠：サーバーで実行して確認（2026-12-01） | P2 | 修正済み（未確認、2026-12-01） |
| N-21 | 栄養 | サボテンや溶岩に触れている1秒で、P と V が 60、M が 40 減る（既定値） | サボテンに触れ続ける | `LivingIncomingDamageEvent` は無敵時間の確認より前に出る。攻撃した側の回数も同じ。根拠：サーバーで実行して確認（2026-12-01） | P1 | 修正済み（未確認、2026-12-01） |
| N-22 | 栄養 | Shift クリックで取り出したクラフト品と精錬品には、栄養が書き込まれない（普通のクリックだと書き込まれ、値が違う） | パンを普通のクリックと Shift クリックで作り比べる | Shift のとき、イベントに渡るのは移動後のコピー。根拠：サーバーで実行して確認（2026-12-01） | P1 | 修正済み（未確認、2026-12-01） |
| N-23 | 栄養 | P または V が 5 以下になると、1分で P と V が 0 になる（毒やウィザーのダメージで、さらに P、V、M が減る。体力を保って確認）。死んでも値を引き継ぐ | ビタミンを 5 にして待つ | 行動の消費が、ダメージの種類を見ない。根拠：サーバーで実行して確認（2026-12-01） | P1 | 修正済み（未確認、2026-12-01） |
| N-24 | 栄養 | パンを作ると C30 P54 L24 V30 M24 H36 になり、1個で全部補える | 小麦3つをクラフトする（普通のクリック） | `FoodNutritionRegistry` の小麦の値が、ウサギシチューとまったく同じ（写し間違いの可能性）。1.21.1 も同じ | P2 | 修正済み（未確認、2026-12-01） |
| N-25 | 栄養 | 複数できるレシピ（ハンバーガー5個など）で、材料の合計が1個ずつに付く（5倍になる） | ハンバーガーを作る | `CraftingNutritionInheritanceHandler` が完成品の個数で割らない。根拠：コード確認。合算は仕様（N-10）なので、割るかどうかは確認が必要 | P2 | 修正済み（未確認、2026-12-01） |

## 栄養以外（一覧に載せるだけ。直すのはユーザーが優先順位を決めてから）

| ID | 分野 | 症状 | 再現手順 | 推定原因 | 優先度 | 状態 |
|---|---|---|---|---|---|---|
| G-01 | 描画 | MOD のアイテム名などが、すべて翻訳キーのまま出る可能性が高い | ゲーム内で MOD のアイテムを見る | 生成済みの lang（`src/generated/resources/assets/pochimod/lang/en_us.json`、`ja_jp.json`）がコミット 247abf6 で消え、作り直されていない。`ModLangProvider` はあるので、`runData` を実行すれば直る可能性がある | P1 | ユーザーが対応 |
| G-02 | アイテム | MOD の防具がすべて装備できない（10クラス） | 防具を装備欄に入れようとする | 全クラスが `Item` を継承するだけで、`humanoidArmor` / Equippable がない（N-05 と同じ原因） | P1 | 未着手 |
| G-03 | エンティティ | 新しいエンティティを出すと落ちる可能性がある | 卵やコマンドで出す | 起動ログ：`Entity pochimod:{yakushima_mouse, yakushima_deer, yakushima_akakokko, wobbegong, octopus, flamingo} has no attributes`（`EntityAttributeCreationEvent` に登録されていない。未コミットの新しいエンティティ） | P0 | 未着手 |
| G-04 | 描画 | 陶器の釉薬の色が付かない | 釉薬付きの陶器を焼く | `ClientEvents` から `GlazeColor` の色付けが消え、代わりがない（1.21.4 以降は ItemTintSource が必要。鉱物には `MineralTintSource` を作った） | P3 | 未着手 |
| G-05 | 描画 | 一部のブロックとアイテムのモデル、テクスチャがない | 起動ログ | `Missing model for variant: pochimod:white_grape_juice…` ほか12件。`Unresolved texture references` が pottery_on_wheel と鉱物の bud で約20件 | P3 | 未着手 |
| G-06 | 描画 | セミの音の字幕が翻訳キーのまま出る | 字幕を ON にする | `Missing subtitle translation sounds.pochimod.cicada_*`（G-01 と関係する） | P3 | 未着手 |
| G-07 | 互換 | `PotionItem` を継承した飲み物（浄水、牛乳など）の名前と、飲むときの動きがおかしい可能性がある | 飲み物を見る、飲む | 1.21.2 以降の `PotionItem` は `POTION_CONTENTS` で名前を決める。`.food()` で消費アニメが食べる動きになる。根拠：推定 | P3 | 未確認 |
| G-09 | その他 | コンパイル時に「削除予定の API」の警告が77件出る | `./gradlew compileJava --rerun-tasks` | `registerItem(name, func, Item.Properties)` が24件（Supplier か UnaryOperator 版に変える）。`ItemStackHandler` / `IItemHandler` が53件（ブロックエンティティ。NeoForge の新しい Transfer API に移る必要がある） | P3 | 未着手 |
| G-10 | アイテム | cola、almond、durian などの名前が、ブロック側の名前になる可能性がある | インベントリで見る | 1.21.1 の `ItemNameBlockItem` を `BlockItem` に置き換えた。1.21.2 以降、アイテム側の名前を使うには `Item.Properties#useItemDescriptionPrefix()` が必要。根拠：推定 | P3 | 未確認 |
| G-08 | その他 | 起動ログの例外：JEI の設定キー、mixin の `ApiStatus$Internal` | 起動するだけ | 外部の MOD とライブラリのもの。PochiMod 側の原因ではないと思われる | — | 記録のみ |

## 地形（ブランチ feature/landforms、2026-12-07 に各 md の「わかっている限界」などから集めた）

地形の不具合と小さな残り。出どころの md を「元」に書く。地形の資料は `docs/landforms/`。

| ID | 分野 | 症状 | 元 | 推定原因・メモ | 優先度 | 状態 |
|---|---|---|---|---|---|---|
| L-01 | 川 | 川の谷のふちに、高さ 100 を超えることもある「丸い崖」が地形全体にある（火山のすそにもかかる） | HANDOFF.md、volcano.md | 谷の削り方（valleyReach・hillslope）の形。ランドフォームとは別 | P3 | 未着手 |
| L-02 | 地面 | 急な斜面で、ノイズの段の地面が計算と 1 ずれる列が 1 割ほど | HANDOFF.md | 4 ブロックの補間。サーバー照合の「地面」が少し合わない理由 | P3 | 未着手 |
| L-03 | 海溝 | ゲームの海溝の底が計算より 0〜2 浅いことがある | plates.md | L-02 と同じ補間の可能性 | P3 | 未着手 |
| L-04 | 武陵源 | 海岸の崖ぎわで、外形が海の列に最大十数列はみ出す | wulingyuan.md | PLAN.md 9章の「周り4ブロックの切り取り」が要る | P3 | 未着手 |
| L-05 | 武陵源 | 急な斜面や割れ目の交わる所に、細い尖塔が残る（多いサイトで 34 列） | wulingyuan.md | | P3 | 未着手 |
| L-06 | 構造物 | 武陵源などの柱の上や間に、村などの構造物が出ることがある | wulingyuan.md | 構造物の判定はバイオーム源を見るので、ランドフォームのバイオームを知らない | P2 | 修正済み（2026-12-07）。新しいワールド（landforms の `no_site_structures`）では、地上の構造物（生成の段 SURFACE_STRUCTURES：村・前哨基地・寺院・荒廃したポータルなど）はサイトの中で始まらない（`StructureMixin`）。地下の構造物はそのまま。サーバー（777、45 サイトで /locate 180 回）：キー無し 63 → キーあり 0 |
| L-07 | パムッカレ | 地面が急に落ちる所で、段の面が細かい段々になる（19980907 のサイト0） | pamukkale.md | | P3 | 未着手 |
| L-08 | カルデラ | 縁が外から平らな台に見えることがある（12345 の0） | volcano.md | | P3 | 未着手 |
| L-09 | 水晶洞窟 | McSimTest 12番の時間が、同じ場所でも 5〜11 ms で揺れ、上限 10 ms をときどき超える | （2026-12-06 のテスト） | 計算の重さは上限のすぐ下。測り方か計算を見直す | P3 | 未着手 |
| L-10 | 火山島 | 溶岩の穴のそばの木や草が燃えるか | HANDOFF_SESSION.md | 未確認 | P3 | 未確認 |
| L-11 | 探す | `/locate biome` でランドフォームのバイオームとサンゴ礁の海が見つからない | HANDOFF_SESSION.md | バイオームを生成の後で置き換えているため。代わりに `/geo locate` | P3 | 未着手 |
| L-12 | 探す | `/geo locate` で塩原・ホットスポットの島・イエローストーンを探せない | （S3） | サイトの形を持たない／別の仕組み | P3 | 未着手 |
| L-13 | 設定 | 「ワールドを再作成」で、元のワールドの地形の設定（geo.json）を引き継がない | （S2） | 作成画面に元の値を渡す仕組みが無い | P2 | 未着手 |
| L-14 | 設定 | 作成画面の文字が日本語の直書き（翻訳キーでない） | （S2、S3 の /geo も同じ） | lang にするかは未定 | P3 | 未着手 |
| L-15 | 設定 | プリセット 7 つを McSimTest で試していない（範囲内なのは確認済み） | （S2） | | P3 | 未着手 |
| L-16 | 見た目 | テプイ・カッパドキア・コーズウェイ・武陵源のバイオームの木や草が、タイガの写し | 各 md | 地形ごとの植生を決める | P3 | 未着手 |

## フェーズAで確かめたこと
- `./gradlew build`：成功。`compileJava --rerun-tasks`：成功。※「警告なし」と書いたのは誤りで、日本語の「警告:」を数えていなかった。実際は削除予定の API の警告が77件（G-09）
- `./gradlew runClient`：タイトル画面まで起動できた（2026-11-30）。ワールドには入っていない。ERROR は9件（G-03、G-06）、WARN は127件（主に G-05）
- 古いログ（2026-09-09）には、ワールドを読み込むときの `Unbound values in registry`（placed_feature、biome）があった。今回はワールドに入っていないので、直ったかどうかは未確認

## フェーズBの記録（2026-11-30）
- 直したもの：N-01、N-02、N-16（31e950e）、N-05（f5d7454）、N-07（f1513cf）。すべて `compileJava` が通ることまで確認した
- **ゲーム内ではまだ試していない**。確認の手順：
  1. `config/EchoesOfEco/vital.toml` で `debugNutritionLog = true` にする（開発用、既定は false）
  2. 新しいテスト用ワールドで Vital Check を右クリックする → ログに `[NutritionDebug] [GUI 1/5]` から `[GUI 4/5]` まで出て、画面が開き、文字とバーが見えること（5/5 は目で見て確認）
  3. HUD（左下）の H / 栄養素のラベル文字が見えること。F3 のバイオーム表示などを「常に表示」にしていても、F3 を閉じれば HUD が出ること（N-19）
  4. 尻尾ベルトを脚の装備欄に入れられること。防御が5上がること。満腹のときに食べると「尻尾に蓄えた」メッセージが出ること（N-13 の文字化けは残る）
  4b. HP30%以下になる、または Shift を2秒長押しすると自切が発動すること。耐久が50減ること。60秒（1200 tick）たつと再生中の状態が終わること
  5. cola / almond / durian を食べる時間が短い（0.8 秒）こと
