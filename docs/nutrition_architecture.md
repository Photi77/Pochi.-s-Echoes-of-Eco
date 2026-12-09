# 栄養システム 全体図（1.21.11 / `fix/nutrition-1.21.11`）

フェーズAの調査結果（2026-11-30）。比べた相手は `feature/neoforge1.21.1` ブランチ。
調べた 1.21.11 側は、`feature/geo-worldgen`（59ed799）に未コミットの作業ツリーを含めた状態。

> パッケージの根元は `net.pochi.pochimod`。以下のパスはそこからの相対パス。

## 1. クラス一覧と役割

### データ・定義
| クラス | 役割 | 1.21.1 との違い |
|---|---|---|
| `nutrition/NutritionType` | 栄養素の enum（CARBOHYDRATE / PROTEIN / LIPID / VITAMIN / MINERAL）。範囲は 0〜150、初期値 100。色と翻訳キー（`nutrition.type.<name>`）を持つ | 同じ |
| `nutrition/PlayerVitalData` | プレイヤー1人分の値。水分（0〜100）と `EnumMap<NutritionType,Integer>` | `INBTSerializable` を `ValueIOSerializable` に変えた（保存キーは同じ） |
| `nutrition/PlayerVitalCapability` | 中身が空。後方互換のためだけに残っている | 同じ |
| `nutrition/FoodNutritionData` | 食べ物1つ分の栄養値（不変、Builder 付き、`scaled(quality)`） | 使われていなかったフィールド6個を削除 |
| `nutrition/FoodNutritionHelper` | ItemStack の `CUSTOM_DATA` NBT から栄養値を読み書きする | `getInt` を `getIntOr` に変更 |
| `nutrition/FoodNutritionRegistry` | アイテムから基本栄養値への静的 HashMap。バニラの食べ物（加工品を含む。BREAD、COOKED_BEEF など）を登録している。独自の食べ物は `CustomFoodItems` のコンストラクタで登録される | 同じ |
| `item/food/FoodQualityHelper` | 品質係数（float）を NBT で読み書きする | `getFloatOr` に変更 |
| `ferm/CropNutrientRegistry` | 品質の対象になる作物のホワイトリスト | 同じ |

### 1.21.11 にだけあるもの（未コミット・1.21.1 には存在しない）
| クラス | 役割 | 呼ばれている場所 |
|---|---|---|
| `nutrition/NutritionResolver` | 6段階のフォールバック：NBT → Registry×品質 → JSON → キーワード推定 → タグ → FoodProperties から導出 | クラフトと精錬のハンドラ**だけ**。食べたときの処理では**使われていない** |
| `nutrition/JsonNutritionRegistry` | `config/EchoesOfEco/nutrition_compat.json` を読む（Pam's HC2 などの互換用） | **`load()` がどこからも呼ばれていない** → 中身が常に空 |
| `nutrition/AutoNutritionRegistry` | アイテム ID のキーワードから栄養を推定する | Resolver から |
| `nutrition/TagNutritionRegistry` | `neoforge` タグ（Farmer's Delight 互換）と FoodProperties からの導出 | Resolver から |
| `event/CraftingNutritionInheritanceHandler` | `ItemCraftedEvent`：食べ物を**どのレシピで**作っても、材料の栄養の合計を結果に書き込む | 自動登録 |
| `event/SmeltingNutritionHandler` | `ItemSmeltedEvent`：材料の栄養×1.5 を結果に書き込む | 自動登録 |
| `event/NutritionHungerSyncHandler` | 栄養の平均値をバニラの満腹度に合わせる（設定の既定は OFF） | **登録されていない**（`@EventBusSubscriber` がなく、`register` も呼ばれていない） |

## 2. データの保存先
- **プレイヤー**：NeoForge Data Attachment `pochimod:vital_data`（`attachment/ModAttachments.PLAYER_VITAL`）
  - `AttachmentType.serializable(PlayerVitalData::new).copyOnDeath()`
  - 保存キー：`Hydration`、`Nutrition_carbohydrate` / `_protein` / `_lipid` / `_vitamin` / `_mineral`（int）
  - **1.21.1 と同じキー名**なので、1.21.1 のワールドのデータはそのまま読めるはず（フェーズBで確認する）
- **食べ物**：`DataComponents.CUSTOM_DATA` の NBT
  - 栄養：`FoodNutritionHelper.NBT_PREFIX + name`、水分：`NBT_HYDRATION`
  - 品質：`FoodQualityHelper.NBT_KEY`（float）
- **尻尾ベルト**：ItemStack の `CUSTOM_DATA`（蓄えた栄養、再生中フラグ、再生の残り tick）
- **土**：チャンクの Attachment `pochimod:soil_data`（`ferm/SoilData`）

## 3. 同期（サーバー → クライアント）
- パケット：`nutrition/SyncVitalDataPacket`（`pochimod:sync_vital_data`、水分の int と、栄養値の int 配列）
- 登録：`networking/ModMessages`（`RegisterPayloadHandlersEvent`、`playToClient`）
- 受け取り：`event/ClientPacketHandler.handleSyncVitalData`。クライアント側の Attachment に値を入れる
- 送るタイミング：
  - ログイン、ディメンション移動、リスポーン（`VitalCapabilityHandler`）
  - 時間で減ったとき（`VitalDepletionHandler`）
  - 行動で減ったとき（`ActionBasedConsumptionHandler`）
  - 食べたとき（`FoodEatEventHandler`）
- 1.21.1 との違い：`FMLEnvironment.dist == CLIENT` の確認が消された（コメントのみ）。ハンドラは `playToClient` なので、実際の害は小さい

## 4. イベントのフック
| イベント | クラス | 内容 |
|---|---|---|
| `PlayerTickEvent.Post` | `VitalDepletionHandler` | `depletionInterval`（2140 tick）ごとに、水分と全栄養素を `rate×難易度倍率` だけ減らす |
| `PlayerTickEvent.Post` | `ActionBasedConsumptionHandler` | ダッシュ、水泳、はしごを登る、の消費 |
| `LivingJumpEvent` / `BlockEvent.BreakEvent` / `LivingIncomingDamageEvent` | `ActionBasedConsumptionHandler` | ジャンプ、採掘、攻撃、被ダメージの消費 |
| `PlayerTickEvent.Post` | `VitalDebuffHandler` | 欠乏と過剰のレベルに応じて、`VitalDeficiencyEffects` の状態異常を付ける |
| `LivingEntityUseItemEvent.Finish` | `FoodEatEventHandler` | NBT（なければ Registry×品質）の値を足す。**Resolver は使わない** |
| `LivingEntityUseItemEvent.Finish` | `LeopardGeckoArmorEventHandler` | 満腹のときに食べると、尻尾に蓄える |
| `LivingIncomingDamageEvent` / Tick | `LeopardGeckoArmorEventHandler` | HP30%以下で尻尾を切る、蓄えた栄養を戻す、速度ボーナス |
| `BlockEvent.BreakEvent` | `ferm/CropHarvestEventHandler` | 土の N/P/K から作物の品質を付ける |
| `ItemCraftedEvent` / `ItemSmeltedEvent` | 1.21.11 で追加されたハンドラ | 上の表を参照 |
| `ItemTooltipEvent` | `item/food/TooltipEventHandler` | 品質と栄養をツールチップに出す |
| ログイン、ディメンション移動、リスポーン | `VitalCapabilityHandler` | 同期のみ |
| 死亡 | （ハンドラなし） | Attachment の `copyOnDeath` で値が引き継がれる |

## 5. レシピ
- `recipe/QualityShapelessRecipe`（`pochimod:quality_shapeless`）
  - `assemble`：品質は**平均**、栄養は**合計**（1.21.1 と同じ。設計表の「栄養も平均」とは違う。実装を正とする）
  - 使っている JSON は `data/pochimod/recipe/craft/template.json` の1つだけ
- 1.21.11 では `CraftingNutritionInheritanceHandler` も同じクラフトで栄養を上書きする（Resolver 経由、品質係数がかかる）

## 6. GUI
- `item/custom/tool/VitalCheckItem`：クライアント側で `use` が呼ばれると、`client/VitalCheckClient.openScreen` が `Minecraft.setScreen(new VitalCheckScreen(data))` を呼ぶ。パケットも Menu も使わない（31e950e で、client のクラスをアイテムから分けた）
- `nutrition/VitalCheckScreen`（`Screen`）：背景、水分バー、栄養素バー5本、閉じるボタン、ツールチップ
- `nutrition/VitalHudOverlay`（`GuiLayer`）：`RegisterGuiLayersEvent.registerAboveAll("vital_hud")` で**常に表示されるHUD**。左下にバー6本。1.21.1 でも登録されていた
- 翻訳キー：`gui.pochimod.vital_check.*`、`item.pochimod.vital_check.tooltip.*`、`nutrition.type.*`
  - 1.21.1 は `yourmod.*` だった。どちらのブランチの lang にも、このキーはない

## 7. 設定
- `config/VitalConfig`（COMMON、`config/EchoesOfEco/vital.toml`）：減る量と間隔、行動ごとの消費、難易度倍率、欠乏の効果を ON にするか、栄養→満腹度の同期（1.21.11 で追加）
- `vital.toml` の `debugNutritionLog`（開発用、既定 false）：`nutrition/NutritionDebug` を通して、GUI の各段と同期の受信をログに出す（31e950e で追加）
- `config/ActionConsumptionConfig`：`VitalConfig` の値を `Map<NutritionType,Integer>` にまとめて返すヘルパー
- `config/EchoesOfEco/nutrition_compat.json`：JsonNutritionRegistry 用（読み込まれていない）

## 8. 体調（状態異常）
- `vital/VitalDeficiencyEffects`：`DeficiencyLevel`（MILD / MODERATE / SEVERE）と `ExcessLevel`。栄養素ごとに、付ける効果の一覧を持つ
- 設計表にある「壊血病、痛風、糖尿病」という**病名の仕組みは、1.21.1 にも 1.21.11 にもない**。レベルに応じてバニラの効果を付けるだけ
- 1.21.11 での違い：MobEffects の名前の書き換えのみ（DIG_SLOWDOWN→MINING_FATIGUE など）。挙動は同じ

## 9. 移行で消された・空にされた処理（栄養に関係するもの）
| 場所 | 内容 |
|---|---|
| `item/ModFoods` | `.fast()` と、**すべての効果**（ARROW、INV、CRIME、MAGNET、MOON、SHIELD、FIRE_RES、REGEN、DAMAGE_BOOST、MOVE、DAMAGE_RES、WATER_BREATH、DIG、LUCK、HABU）が消えた。`saturationModifier(m)` を `new FoodProperties(n, m, false)` にしたので、満腹度の回復量の意味も変わった（旧：n×m×2、新：m） |
| `item/custom/armor/LeopardGeckoArmor` | `ArmorItem` を `Item` に変えた。素材と部位の引数は**捨てられている**。装備用のコンポーネント（Equippable）も耐久値もない |
| `event/ClientEvents` | 陶器の `GlazeColor` の色付け（`RegisterColorHandlersEvent.Item`）が消えた。代わりの処理はない |
| `nutrition/SyncVitalDataPacket` | 実行環境（dist）の確認をコメントアウトした |
| `nutrition/VitalCheckItem` / `VitalCheckScreen` | `@OnlyIn(Dist.CLIENT)` を削除した。アイテムのクラスが `Minecraft` と Screen を直接参照している |
