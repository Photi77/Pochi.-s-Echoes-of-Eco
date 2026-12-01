# 栄養システムの数値（既定値）

設定ファイル：`config/EchoesOfEco/vital.toml`（`config/VitalConfig`）。すでにある設定ファイルの値が優先される。
20 tick = 1秒。栄養は 0〜150（初期値 100）、水分は 0〜100（初期値 100）。

## 時間で減る量
| 項目 | 設定のキー | 値 |
|---|---|---|
| 間隔 | `depletionInterval` | 2140 tick |
| 水分 | `hydrationDepletionRate` | 1 |
| 栄養（全種） | `nutritionDepletionRate` | 1 |
| 難易度の倍率 | `difficultyPeaceful` / `Easy` / `Normal` / `Hard` | 0.5 / 1.0 / 1.5 / 2.0 |

注意：減る量は「量×倍率」の**端数を切り捨てる**。今の量は 1 なので、ピースフルは 0、ノーマルは 1（イージーと同じ）、ハードは 2 になる。

## 行動で減る量
| 行動 | 間隔 | 炭水化物 | タンパク質 | 脂質 | ビタミン | ミネラル | 水分 |
|---|---|---|---|---|---|---|---|
| 走る（sprint） | 100 tickごと | 2 | 0 | 1 | 0 | 0 | 1（160 tick ごと） |
| 泳ぐ（swim） | 40 tickごと | 0 | 0 | 2 | 0 | 1 | 1（800 tick ごと） |
| 登る（climb） | 60 tickごと | 1 | 2 | 0 | 0 | 0 | - |
| ジャンプ（jump） | 5 回ごと | 1 | 1 | 0 | 0 | 0 | - |
| ブロックを壊す（blockBreak） | 10 回ごと | 1 | 2 | 0 | 0 | 2 | - |
| 攻撃する（attack） | 3 回ごと | 2 | 2 | 0 | 1 | 0 | - |
| ダメージを受ける（damage） | 毎回 | 0 | 3 | 0 | 3 | 2 | - |

キーは「行動名＋栄養素名＋Cost」（例：`sprintCarbohydrateCost`）。

## 不足と過剰
| 重さ | 不足（この値以下） | 過剰（この値より上） |
|---|---|---|
| 軽い | 30（`deficiencyMild`） | 120（`excessMild`） |
| 中くらい | 15（`deficiencyModerate`） | 135（`excessModerate`） |
| 重い | 5（`deficiencySevere`） | 145（`excessSevere`） |

水分は不足だけで、同じ値を使う。確認は 100 tick ごと（`effectCheckInterval`）、効果は 120 tick（`effectDuration`）。
付く効果の種類は `vital/VitalDeficiencyEffects` にある。

## 加工
| 項目 | 値 | 場所 |
|---|---|---|
| クラフト | 材料の合計（1つの栄養素は 100 まで） | `CraftingNutritionInheritanceHandler` |
| 精錬の倍率 | 1.5 | `smeltingMultiplier` |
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
- MOD の食べ物：`item/ModItems`（`food` / `drink` / `withNutrition`）
- バニラの食べ物：`nutrition/FoodNutritionRegistry`
- ほかの MOD の食べ物の推定：`AutoNutritionRegistry`（ID の単語）、`TagNutritionRegistry`（タグ）
