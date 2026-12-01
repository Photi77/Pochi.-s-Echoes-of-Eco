# 栄養システムの数値（既定値）

設定ファイル：`config/EchoesOfEco/vital.toml`（`config/VitalConfig`）。すでにある設定ファイルの値が優先される。
20 tick = 1秒。栄養は 0〜150（初期値 80）、水分は 0〜100（初期値 100）。

## 時間で減る量
| 項目 | 設定のキー | 値 |
|---|---|---|
| 間隔 | `depletionInterval` | 1200 tick（1日に20回） |
| 水分 | `hydrationDepletionRate` | 1 |
| 栄養（全種） | `nutritionDepletionRate` | 1 |
| 難易度の倍率 | `difficultyPeaceful` / `Easy` / `Normal` / `Hard` | 0.5 / 1.0 / 1.5 / 2.0 |

「量×倍率」の端数は、次の回に持ち越す。1日に減る量は、ピースフル 10、イージー 20、ノーマル 30、ハード 40。

## 行動で減る量
| 行動 | 間隔 | 炭水化物 | タンパク質 | 脂質 | ビタミン | ミネラル | 水分 |
|---|---|---|---|---|---|---|---|
| 走る（sprint） | 400 tickごと | 1 | 0 | 1 | 0 | 0 | 1（160 tick ごと） |
| 泳ぐ（swim） | 200 tickごと | 0 | 0 | 1 | 0 | 1 | 1（800 tick ごと） |
| 登る（climb） | 100 tickごと | 0 | 1 | 0 | 0 | 0 | - |
| ジャンプ（jump） | 40 回ごと | 1 | 0 | 0 | 0 | 0 | - |
| ブロックを壊す（blockBreak） | 60 回ごと | 1 | 0 | 0 | 0 | 1 | - |
| 攻撃する（attack） | 10 回ごと | 1 | 1 | 0 | 0 | 0 | - |
| ダメージを受ける（damage） | 毎回（毒とウィザーは除く） | 0 | 1 | 0 | 1 | 0 | - |

キーは「行動名＋栄養素名＋Cost」（例：`sprintCarbohydrateCost`）。

## 不足と過剰
| 重さ | 不足（この値以下） | 過剰（この値より上） |
|---|---|---|
| 軽い | 30（`deficiencyMild`） | 120（`excessMild`） |
| 中くらい | 15（`deficiencyModerate`） | 135（`excessModerate`） |
| 重い | 5（`deficiencySevere`） | 145（`excessSevere`） |

水分は不足だけで、同じ値を使う。確認は 100 tick ごと（`effectCheckInterval`）、効果は 120 tick（`effectDuration`）。
死んだとき、40（`respawnMinimum`）より低い値を 40 まで戻す。
付く効果の種類は `vital/VitalDeficiencyEffects` にある。

## 加工
| 項目 | 値 | 場所 |
|---|---|---|
| クラフト | この MOD の料理は登録値。ほかは、材料の合計を完成品の個数で割る（1つの栄養素は 100 まで） | `CraftingNutritionInheritanceHandler` |
| 精錬の倍率（登録のない食べ物だけ） | 1.5 | `smeltingMultiplier` |
| 品質の範囲 | 0.5〜1.5 | `FoodQualityHelper` |

## 尻尾ベルト
| 項目 | 設定のキー | 値 |
|---|---|---|
| 蓄えられる量 | `tailMaxNutrition` | 20.0 |
| 空腹を1戻すのに使う量 | `tailRestorePerTick` | 0.05 |
| 再生 | `tailRegenerationTicks` | 1200 tick |
| 再生中の速度 | `tailRegenerationSpeed` | -0.2 |
| 自切で使う耐久 | `tailAutotomyDurability` | 50 |
| 自動で自切する体力の割合 | `tailAutotomyHealth` | 0.3 |
| 手動の長押し | `tailManualTicks` | 40 tick |
| 無敵 | `tailInvulnerableTicks` | 60 tick |
| 速度の効果 | `tailSpeedTicks`、`tailSpeedAmplifier` | 100 tick、強さ 2 |
| 速度ボーナス | `tailSpeedTier1〜3` | 5以上 +5%、10以上 +10%、15以上 +20% |
| ベルトの耐久値 | コード（`LeopardGeckoArmor.DURABILITY`） | 250 |

## 食べ物ごとの値
- MOD の食べ物：`item/ModItems`（`food` / `drink` / `withNutrition`）。書いた値に `FOOD_NUTRITION` などの倍率（今は 0.5、食べ物の水分だけ 1.0）を掛ける
- バニラの食べ物：`nutrition/FoodNutritionRegistry`
- ほかの MOD の食べ物の推定：`AutoNutritionRegistry`（ID の単語）、`TagNutritionRegistry`（タグ）
