package net.pochi.pochimod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.custom.DirtGolem;
import net.pochi.pochimod.entity.projectile.DecoyTailEntity;
import net.pochi.pochimod.entity.projectile.SummonedClioneEntity;

import java.util.Map;
import java.util.function.Supplier;

import static net.minecraft.world.entity.ai.attributes.Attributes.*;
import static net.pochi.pochimod.entity.ModEntityTypes.*;

/**
 * エンティティの属性（体力、速さなど）。Mob を足したら、ここにも登録しないと出したときに落ちる。
 *
 * <p>動物の能力はこの表だけで決める（各クラスには持たせない）。
 * 目安はバニラの動物：ニワトリ HP4、ブタ・ウシ HP10、オオカミ HP8 攻撃4、ヤマネコ HP10 攻撃3、
 * パンダ HP20 攻撃6、ホッキョクグマ HP30 攻撃6、ホグリン HP40 攻撃6、ラヴェジャー HP100 攻撃12。
 * 速さ（MOVEMENT_SPEED）は陸の動物で 0.15（遅い）〜 0.35（とても速い）。
 * 飛ぶ速さ（FLYING_SPEED）は鳥ごとの飛び方の処理に合わせてあるので、変えるときは飛び方を見て確かめる。
 *
 * <p>ここの値は種の基準。個体ごとに {@link #SPEED_SPREAD} の幅でずれる（{@link Individuality}）。
 */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public final class ModEntityAttributes {

    private ModEntityAttributes() {}

    /**
     * 足の速さの個体差。基準の ±この割合までずれる（0.1 なら 0.9〜1.1 倍、真ん中ほど多い）。0 で個体差なし。
     * 陸・水の速さと飛ぶ速さの両方に効く。すでにいる個体の幅は変わらない（変えたら出し直して確かめる）。
     */
    public static final double SPEED_SPREAD = 0.1;

    /** 種ごとに幅を変えるときはここに書く。例：{@code Map.entry(DEER, 0.15)} */
    private static final Map<Supplier<? extends EntityType<?>>, Double> SPEED_SPREAD_OF = Map.ofEntries(
    );

    public static double speedSpread(EntityType<?> type) {
        for (Map.Entry<Supplier<? extends EntityType<?>>, Double> e : SPEED_SPREAD_OF.entrySet()) {
            if (e.getKey().get() == type) {
                return e.getValue();
            }
        }
        return SPEED_SPREAD;
    }

    /** 動物の基本（体力と歩く速さ）。TemptGoal が TEMPT_RANGE を読むので Animal 用の属性から作る */
    private static AttributeSupplier.Builder base(double health, double speed) {
        return Animal.createAnimalAttributes()
                .add(MAX_HEALTH, health)
                .add(MOVEMENT_SPEED, speed);
    }

    /** 攻撃する動物（攻撃の AI を持たない動物でも、反撃や将来の AI のために入れておく） */
    private static AttributeSupplier.Builder fighter(double health, double speed, double attack) {
        return base(health, speed).add(ATTACK_DAMAGE, attack);
    }

    /** 飛ぶ鳥・虫 */
    private static AttributeSupplier.Builder flyer(double health, double speed, double flyingSpeed, double attack) {
        return fighter(health, speed, attack).add(FLYING_SPEED, flyingSpeed);
    }

    private static <T extends LivingEntity> void put(EntityAttributeCreationEvent event,
                                                     Supplier<? extends EntityType<T>> type,
                                                     AttributeSupplier.Builder builder) {
        event.put(type.get(), builder.build());
    }

    @SubscribeEvent
    public static void register(EntityAttributeCreationEvent event) {
        // ---- 小さな哺乳類 ----
        put(event, YAKUSHIMA_MOUSE, base(4, 0.3));
        put(event, SQUIRREL, base(6, 0.3).add(JUMP_STRENGTH, 0.8));
        put(event, MOLE, base(6, 0.15));                                  // 地中暮らしで地上は遅い
        put(event, MEERKAT, fighter(6, 0.3, 2));
        put(event, QUOKKA, fighter(8, 0.3, 1));
        put(event, PLATYPUS, fighter(8, 0.25, 2));                        // 後ろ足に毒のけづめ
        put(event, MONGOOSE, fighter(8, 0.35, 3));                        // すばやくハブを狩る
        put(event, FELIS, fighter(10, 0.3, 3));                           // スナネコ（ヤマネコと同じ）
        put(event, PALLAS_CAT, fighter(10, 0.3, 3));
        put(event, MUSK_CAT, fighter(10, 0.3, 2));
        put(event, SKUNK, fighter(10, 0.25, 2));
        put(event, PANGOLIN, fighter(10, 0.2, 1).add(ARMOR, 8));          // うろこの鎧
        put(event, PORCUPINE, fighter(12, 0.25, 4));                      // 針で刺す
        put(event, RATEL, fighter(16, 0.3, 4).add(ARMOR, 4));             // 厚い皮で恐れ知らず
        put(event, WOMBAT, fighter(16, 0.25, 2).add(ARMOR, 2).add(KNOCKBACK_RESISTANCE, 0.3)); // 硬いお尻
        put(event, BEAVER, fighter(16, 0.25, 2).add(STEP_HEIGHT, 1.0));      // ジャンプしないので、1 段は歩いて登る
        put(event, IBERIAN_PIG, base(10, 0.25));                          // ブタと同じ
        put(event, CAPYBARA, base(16, 0.25));

        // ---- 大きな哺乳類 ----
        put(event, DEER, base(15, 0.30).add(JUMP_STRENGTH, 0.9));
        put(event, DOE, base(15, 0.35).add(JUMP_STRENGTH, 0.9));
        put(event, YAKUSHIMA_DEER, base(12, 0.22));                       // 本土のシカより小さい
        put(event, TAPIR, fighter(20, 0.25, 2));
        put(event, SEAL, fighter(20, 0.25, 3).add(STEP_HEIGHT, 1.0));
        put(event, GIANT_OTTER, fighter(24, 0.3, 5).add(STEP_HEIGHT, 1.0));                     // 川の猛者。ガーディアンにも挑む
        put(event, MINI_HIPO, base(24, 0.25).add(ARMOR, 2));
        put(event, ASIAN_BEAR, fighter(30, 0.25, 6).add(FOLLOW_RANGE, 20)); // ホッキョクグマと同じ
        put(event, GIRAFFE, base(40, 0.25).add(KNOCKBACK_RESISTANCE, 0.5));
        put(event, RHINO, fighter(50, 0.25, 10).add(ARMOR, 6).add(KNOCKBACK_RESISTANCE, 0.8)); // 突進のダメージもこの攻撃力

        // ---- 爬虫類 ----
        put(event, LEOPARD_GECKO, base(6, 0.25));
        put(event, CHAMELEON, base(8, 0.25).add(ARMOR, 2));
        put(event, SNAKE, fighter(8, 0.25, 3));                           // ハブ。毒は攻撃の処理で付く
        put(event, ANCIENT_LIZARD, base(10, 0.2));                        // ムカシトカゲ。動きはゆっくり
        put(event, CROCODILE, fighter(30, 0.25, 7).add(ARMOR, 4).add(KNOCKBACK_RESISTANCE, 0.5));

        // ---- 鳥（飛ぶ速さは今の飛び方に合わせたまま） ----
        put(event, SPARROW, flyer(4, 0.3, 4.0, 1));
        put(event, BURROWING_OWL, flyer(6, 0.3, 4.0, 1));
        put(event, GUYANA_RUPICOLA, flyer(6, 0.3, 4.0, 1));
        put(event, PERISSO, flyer(6, 0.3, 4.0, 1));
        put(event, INDICATOR_IDAE, flyer(6, 0.3, 4.0, 1));
        put(event, WOOD_PECKER, flyer(6, 0.3, 4.0, 2));
        put(event, FOLIVORE, flyer(8, 0.3, 4.0, 1));
        put(event, LONG_TIT, flyer(8, 0.3, 4.0, 2));                      // クモへの追加ダメージは攻撃の処理で付く
        put(event, ETUPIRKA, flyer(8, 0.3, 4.0, 2));
        put(event, PEACOCK, flyer(10, 0.3, 4.0, 1));
        put(event, SOOTY_SHEARWATER, flyer(10, 0.3, 0.5, 2).add(FOLLOW_RANGE, 32));
        put(event, URAL_OWL, flyer(10, 0.5, 1.5, 3));
        put(event, HARPY_EAGLE, flyer(24, 0.5, 1.5, 6));                  // 最強の猛禽
        put(event, YAKUSHIMA_AKAKOKKO, base(6, 0.25));
        put(event, KIWI, base(8, 0.25));
        put(event, FLAMINGO, base(10, 0.2));
        put(event, ROCK_PENGUIN, fighter(12, 0.3, 2).add(STEP_HEIGHT, 1.0));
        put(event, EMU, base(24, 0.35));                                  // 走るのが速い
        put(event, CASSOWARY, fighter(30, 0.33, 6));                      // 蹴りが危ない大きな鳥

        // ---- 虫など ----
        put(event, BUTTERFLY, base(2, 0.25));
        put(event, CICADA, base(2, 0.25));
        put(event, DRAGONFLY, fighter(3, 0.25, 1));
        put(event, FRUIT_FLY, flyer(2, 0.3, 0.6, 1));
        put(event, ANT, fighter(4, 0.3, 1));
        put(event, FLOWER_MANTIS, fighter(6, 0.3, 2));
        put(event, HERMIT_CRAB, base(6, 0.25).add(ARMOR, 4));             // 貝殻の鎧
        put(event, MANTIS_SHRIMP, fighter(8, 0.1, 6));                    // パンチが強い

        // ---- 水の生き物 ----
        put(event, SAKABAN, base(3, 0.3));
        put(event, BETTA, base(3, 0.7));
        put(event, LEAFY_SEA, fighter(4, 1.2, 1));
        put(event, CLIONE, fighter(4, 1.2, 1));
        put(event, OCTOPUS, base(12, 0.8).add(WATER_MOVEMENT_EFFICIENCY, 0.5));
        put(event, ELECTRIC_CATFISH, fighter(12, 1.2, 4));
        put(event, STURGEON, fighter(20, 1.2, 2));
        put(event, WOBBEGONG, fighter(20, 0.8, 4).add(ATTACK_KNOCKBACK, 0.1).add(WATER_MOVEMENT_EFFICIENCY, 0.5));
        put(event, HAMMER_HEAD, fighter(24, 1.2, 5));

        // ---- 動物ではないもの ----
        event.put(ORE_SEARCH.get(), Zombie.createAttributes().build());
        event.put(DIRT_GOLEM.get(), DirtGolem.createAttributes().build());
        event.put(PICKAXE_HEAD.get(), IronGolem.createAttributes().build());
        event.put(SUMMONED_CLIONE.get(), SummonedClioneEntity.createAttributes().build());
        event.put(DECOY_TAIL.get(), DecoyTailEntity.createAttributes().build());
    }
}
