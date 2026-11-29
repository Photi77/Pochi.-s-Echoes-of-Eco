# 不具合一覧

- 優先度：**P0** クラッシュ・データ消失 / **P1** 機能が動かない / **P2** 動くが 1.21.1 と挙動が違う / **P3** 見た目
- 状態：`未着手` / `調査中` / `修正済み（未確認）` / `確認済み`
- 「根拠」は、原因を何で確かめたかを示す。`ソース確認` は 1.21.11 のデコンパイル済みソースで裏を取ったもの。`推定` はまだ実行して確かめていないもの

## 栄養・GUI（今回の対象）

| ID | 分野 | 症状 | 再現手順 | 推定原因 | 優先度 | 状態 |
|---|---|---|---|---|---|---|
| N-01 | GUI | Vital Check を使うと、画面が開かずに落ちる（または例外が出る） | ワールドに入る → Vital Check を右クリック | 1.21.6 以降、`Screen.renderWithTooltipAndSubtitles` が先に `renderBackground` を呼ぶ。`VitalCheckScreen.render` の中でも呼んでいるので、ぼかしが2回かかり、`GuiRenderState.blurBeforeThisStratum` が `IllegalStateException("Can only blur once per frame")` を出す（ぼかしの設定が 0 なら落ちない）。根拠：ソース確認 | P0 | 未着手 |
| N-02 | GUI | Vital Check の画面と HUD に、文字が1つも出ない | N-01 を直したあとで画面を開く。HUD は常に見える | 1.21.6 以降、`GuiGraphics.drawString` はアルファ値が 0 の色を描かない（`ARGB.alpha(color) != 0` の確認）。1.21.1 では `Font` がアルファを自動で補っていた。`0xFFFFFF` を使っている箇所が全滅する。根拠：ソース確認 | P1 | 未着手 |
| N-03 | GUI | Vital Check の栄養素バーの中身（色）が見えない | 画面を開く | `NutritionType` の色が `0xFFDD55` のようにアルファなしで、`fill` に渡すと透明になる。**1.21.1 でも同じだった可能性が高い**（fill は 1.21.1 でもアルファを補わない）。根拠：推定 | P3 | 未着手 |
| N-04 | GUI | 画面とツールチップの文字が、翻訳キーのまま出る（`gui.pochimod.vital_check.title` など） | 画面を開く | lang にキーがない。1.21.1 は `yourmod.*` で、そちらも未登録だった。さらに 1.21.11 では、生成済みの lang（`src/generated/resources/assets/pochimod/lang/*.json`）そのものがコミット 247abf6 で消えている（G-01 を参照） | P3 | 未着手 |
| N-05 | 栄養 | 尻尾ベルトを装備できない。蓄える、尻尾を切る、速度ボーナスがすべて動かない | ベルトを持って脚の装備欄に入れようとする | `LeopardGeckoArmor` が `Item` を継承するだけで、素材と部位を捨てている。1.21.2 以降の防具は `Item.Properties#humanoidArmor(material, type)`（Equippable コンポーネント）が必要。耐久値もないので、尻尾を切るときの耐久消費も効かない。根拠：コード確認 | P1 | 未着手 |
| N-06 | 栄養 | 栄養系の食べ物（ARROW、INV、MOON、HABU など15種）を食べても、効果が付かない | 該当する食べ物を食べる | `ModFoods` の移行で `.effect(...)` がすべて消えた。1.21.2 以降の効果は `Consumable` の `onConsume(ApplyStatusEffectsConsumeEffect)` で付ける | P1 | 未着手 |
| N-07 | 栄養 | `ModFoods` を使う食べ物で、満腹度の回復量（saturation）と食べる速さが 1.21.1 と違う | VEGETABLE1〜4、FRYPAN5〜8 の食べ物を食べる | `saturationModifier(m)` を `new FoodProperties(n, m, false)` に置き換えたので、旧 n×m×2 が新 m になった（例：FRYPAN5 は 12 → 1.2）。`.fast()`（食べる時間 0.8 秒）もなくなった | P2 | 未着手 |
| N-08 | 互換 | Pam's HC2 などの JSON 設定（`nutrition_compat.json`）が反映されない | 設定ファイルに値を書いて、クラフトや食事を試す | `JsonNutritionRegistry.load()` がどこからも呼ばれていない。※1.21.1 にはなかったクラス | P1 | 未着手 |
| N-09 | 栄養 | 栄養→満腹度の同期を設定で ON にしても動かない | `vital.toml` で `enableNutritionHungerSync=true` | `NutritionHungerSyncHandler` がイベントバスに登録されていない。※1.21.1 にはなかった機能 | P1 | 未着手 |
| N-10 | 栄養 | 食べ物を**どのレシピで**作っても、結果に材料の栄養の合計が書き込まれる（バニラのパンなども対象）。`quality_shapeless` では、レシピが書いた値をハンドラが上書きする | 小麦3つでパンを作り、ツールチップを見る | `CraftingNutritionInheritanceHandler`（1.21.11 で追加・未コミット）。1.21.1 の挙動ではない。**意図した変更かどうか、ユーザーに確認が必要** | P2 | 確認待ち |
| N-11 | 栄養 | 食べたときと、クラフトや精錬で、栄養の決め方が違う（食べたときは Resolver を使わない） | Registry にない独自の食べ物を食べる → 0、クラフトの材料にする → 推定値 | `FoodEatEventHandler` は NBT → Registry だけを見る。食べたときの処理は 1.21.1 と同じなので、移行のバグではない。設計の確認事項 | P2 | 確認待ち |
| N-12 | 栄養 | 走っている間、ログが INFO で何度も出る | ダッシュし続ける | `ActionBasedConsumptionHandler` の 88、98 行目の `LOGGER.info`（1.21.1 と同じ） | P3 | 未着手 |
| N-13 | 栄養 | 尻尾ベルトのメッセージと、一部のコメントが文字化けしている | ベルトを付けて満腹のときに食べる | Shift_JIS と UTF-8 の取り違えで、ソースの中の文字列が壊れている（`LeopardGeckoArmorEventHandler`、`ActionBasedConsumptionHandler`）。1.21.1 も同じ | P3 | 未着手 |
| N-14 | アイテム | Vital Check のテクスチャが紫と黒になる | インベントリで見る | 起動ログ：`Missing textures in model pochimod:item/vital_check`。`textures/item/vital_check.png` がない | P3 | 未着手 |
| N-15 | 栄養 | 設計にある「壊血病、痛風、糖尿病」などの病名が出ない | — | 1.21.1 にも 1.21.11 にも実装がない。レベルに応じてバニラの効果を付けるだけ。移行のバグではない | — | 記録のみ |
| N-16 | 同期 | （起きる可能性）専用サーバーで、クライアント専用のクラスを読み込んで落ちる | 専用サーバーで起動 → Vital Check を使う、など | `VitalCheckItem` が `Minecraft` と `VitalCheckScreen` を直接 import している。`@OnlyIn` も外された。`SyncVitalDataPacket` の dist 確認も消えた。根拠：推定（専用サーバーでは未確認） | P0? | 未着手 |

## 栄養以外（一覧に載せるだけ。直すのはユーザーが優先順位を決めてから）

| ID | 分野 | 症状 | 再現手順 | 推定原因 | 優先度 | 状態 |
|---|---|---|---|---|---|---|
| G-01 | 描画 | MOD のアイテム名などが、すべて翻訳キーのまま出る可能性が高い | ゲーム内で MOD のアイテムを見る | 生成済みの lang（`src/generated/resources/assets/pochimod/lang/en_us.json`、`ja_jp.json`）がコミット 247abf6 で消え、作り直されていない。`ModLangProvider` はあるので、`runData` を実行すれば直る可能性がある | P1 | 未着手 |
| G-02 | アイテム | MOD の防具がすべて装備できない（10クラス） | 防具を装備欄に入れようとする | 全クラスが `Item` を継承するだけで、`humanoidArmor` / Equippable がない（N-05 と同じ原因） | P1 | 未着手 |
| G-03 | エンティティ | 新しいエンティティを出すと落ちる可能性がある | 卵やコマンドで出す | 起動ログ：`Entity pochimod:{yakushima_mouse, yakushima_deer, yakushima_akakokko, wobbegong, octopus, flamingo} has no attributes`（`EntityAttributeCreationEvent` に登録されていない。未コミットの新しいエンティティ） | P0 | 未着手 |
| G-04 | 描画 | 陶器の釉薬の色が付かない | 釉薬付きの陶器を焼く | `ClientEvents` から `GlazeColor` の色付けが消え、代わりがない（1.21.4 以降は ItemTintSource が必要。鉱物には `MineralTintSource` を作った） | P3 | 未着手 |
| G-05 | 描画 | 一部のブロックとアイテムのモデル、テクスチャがない | 起動ログ | `Missing model for variant: pochimod:white_grape_juice…` ほか12件。`Unresolved texture references` が pottery_on_wheel と鉱物の bud で約20件 | P3 | 未着手 |
| G-06 | 描画 | セミの音の字幕が翻訳キーのまま出る | 字幕を ON にする | `Missing subtitle translation sounds.pochimod.cicada_*`（G-01 と関係する） | P3 | 未着手 |
| G-07 | 互換 | `PotionItem` を継承した飲み物（浄水、牛乳など）の名前と、飲むときの動きがおかしい可能性がある | 飲み物を見る、飲む | 1.21.2 以降の `PotionItem` は `POTION_CONTENTS` で名前を決める。`.food()` で消費アニメが食べる動きになる。根拠：推定 | P3 | 未確認 |
| G-08 | その他 | 起動ログの例外：JEI の設定キー、mixin の `ApiStatus$Internal` | 起動するだけ | 外部の MOD とライブラリのもの。PochiMod 側の原因ではないと思われる | — | 記録のみ |

## フェーズAで確かめたこと
- `./gradlew build`：成功。`compileJava --rerun-tasks`：成功、Java の警告なし
- `./gradlew runClient`：タイトル画面まで起動できた（2026-11-30）。ワールドには入っていない。ERROR は9件（G-03、G-06）、WARN は127件（主に G-05）
- 古いログ（2026-09-09）には、ワールドを読み込むときの `Unbound values in registry`（placed_feature、biome）があった。今回はワールドに入っていないので、直ったかどうかは未確認
