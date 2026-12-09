package net.pochi.pochimod.bestiary;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.DyeColor;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.pochi.pochimod.entity.ModEntityTypes;
import net.pochi.pochimod.item.ModItems;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static net.pochi.pochimod.bestiary.BestiaryCategory.*;

/**
 * 図鑑に載る動物の一覧。並びが図鑑のページ順になる。
 * <p>
 * 各分類で、MOD の動物を先に、バニラの動物を後に並べる。
 * 動物を足したら、ここに1行足し、BestiaryLang に説明と能力を足す。
 * 登録を外した（コメントアウトした）動物は載せないこと。図鑑を埋められなくなる。
 */
public final class BestiaryRegistry {

    private static final List<BestiaryEntry> ENTRIES = new ArrayList<>();
    private static Map<EntityType<?>, BestiaryEntry> byType;
    private static Map<Identifier, BestiaryEntry> byId;

    static {
        // ---- 哺乳類 ----
        add(ModEntityTypes.DEER, MAMMAL, ModItems.CINNAMON);
        add(ModEntityTypes.DOE, MAMMAL, ModItems.CINNAMON);
        add(ModEntityTypes.YAKUSHIMA_DEER, MAMMAL, () -> Items.RABBIT);
        add(ModEntityTypes.YAKUSHIMA_MOUSE, MAMMAL, () -> Items.WHEAT_SEEDS);
        add(ModEntityTypes.SQUIRREL, MAMMAL);
        add(ModEntityTypes.ASIAN_BEAR, MAMMAL, ModItems.LUNAR_CLAW_BLADE);
        add(ModEntityTypes.MOLE, MAMMAL);
        add(ModEntityTypes.SEAL, MAMMAL);
        add(ModEntityTypes.GIANT_OTTER, MAMMAL);
        add(ModEntityTypes.BEAVER, MAMMAL);
        add(ModEntityTypes.CAPYBARA, MAMMAL);
        add(ModEntityTypes.TAPIR, MAMMAL);
        add(ModEntityTypes.MINI_HIPO, MAMMAL);
        add(ModEntityTypes.RHINO, MAMMAL);
        add(ModEntityTypes.GIRAFFE, MAMMAL);
        add(ModEntityTypes.IBERIAN_PIG, MAMMAL, () -> Blocks.MUSHROOM_STEM);
        add(ModEntityTypes.MUSK_CAT, MAMMAL, ModItems.MUSK_COFFEE_BEANS);
        add(ModEntityTypes.MONGOOSE, MAMMAL);
        add(ModEntityTypes.MEERKAT, MAMMAL);
        add(ModEntityTypes.RATEL, MAMMAL);
        add(ModEntityTypes.SKUNK, MAMMAL);
        add(ModEntityTypes.PALLAS_CAT, MAMMAL);
        add(ModEntityTypes.FELIS, MAMMAL);
        add(ModEntityTypes.PANGOLIN, MAMMAL);
        add(ModEntityTypes.PORCUPINE, MAMMAL);
        add(ModEntityTypes.WOMBAT, MAMMAL);
        add(ModEntityTypes.QUOKKA, MAMMAL);
        add(ModEntityTypes.PLATYPUS, MAMMAL, () -> Items.EGG);
        // バニラ
        add(() -> EntityTypes.COW, MAMMAL, () -> Items.BEEF, () -> Items.LEATHER, () -> Items.MILK_BUCKET);
        add(() -> EntityTypes.MOOSHROOM, MAMMAL, () -> Items.BEEF, () -> Items.LEATHER, () -> Items.RED_MUSHROOM);
        add(() -> EntityTypes.PIG, MAMMAL, () -> Items.PORKCHOP);
        add(() -> EntityTypes.SHEEP, MAMMAL, () -> Items.MUTTON, () -> Items.WOOL.pick(DyeColor.WHITE));
        add(() -> EntityTypes.GOAT, MAMMAL, () -> Items.GOAT_HORN, () -> Items.MILK_BUCKET);
        add(() -> EntityTypes.RABBIT, MAMMAL, () -> Items.RABBIT, () -> Items.RABBIT_HIDE, () -> Items.RABBIT_FOOT);
        add(() -> EntityTypes.HORSE, MAMMAL, () -> Items.LEATHER);
        add(() -> EntityTypes.DONKEY, MAMMAL, () -> Items.LEATHER);
        add(() -> EntityTypes.MULE, MAMMAL, () -> Items.LEATHER);
        add(() -> EntityTypes.LLAMA, MAMMAL, () -> Items.LEATHER);
        add(() -> EntityTypes.CAMEL, MAMMAL);
        add(() -> EntityTypes.WOLF, MAMMAL);
        add(() -> EntityTypes.CAT, MAMMAL, () -> Items.STRING);
        add(() -> EntityTypes.OCELOT, MAMMAL);
        add(() -> EntityTypes.FOX, MAMMAL);
        add(() -> EntityTypes.PANDA, MAMMAL, () -> Items.BAMBOO);
        add(() -> EntityTypes.POLAR_BEAR, MAMMAL, () -> Items.COD, () -> Items.SALMON);
        add(() -> EntityTypes.ARMADILLO, MAMMAL, () -> Items.ARMADILLO_SCUTE);
        add(() -> EntityTypes.BAT, MAMMAL);
        add(() -> EntityTypes.SNIFFER, MAMMAL, () -> Items.TORCHFLOWER_SEEDS, () -> Items.PITCHER_POD);

        // ---- 鳥類 ----
        add(ModEntityTypes.SPARROW, BIRD);
        add(ModEntityTypes.LONG_TIT, BIRD);
        add(ModEntityTypes.YAKUSHIMA_AKAKOKKO, BIRD, () -> Items.FEATHER, () -> Items.SWEET_BERRIES);
        add(ModEntityTypes.URAL_OWL, BIRD);
        add(ModEntityTypes.WOOD_PECKER, BIRD, ModItems.MAPLE_SYRUP);
        add(ModEntityTypes.BURROWING_OWL, BIRD);
        add(ModEntityTypes.ETUPIRKA, BIRD);
        add(ModEntityTypes.SOOTY_SHEARWATER, BIRD);
        add(ModEntityTypes.ROCK_PENGUIN, BIRD, ModItems.ROCK_PENGUIN_BOOTS);
        add(ModEntityTypes.FLAMINGO, BIRD);
        add(ModEntityTypes.PEACOCK, BIRD);
        add(ModEntityTypes.PERISSO, BIRD, ModItems.PERISO_HELMET);
        add(ModEntityTypes.GUYANA_RUPICOLA, BIRD);
        add(ModEntityTypes.FOLIVORE, BIRD);
        add(ModEntityTypes.HARPY_EAGLE, BIRD);
        add(ModEntityTypes.INDICATOR_IDAE, BIRD);
        add(ModEntityTypes.KIWI, BIRD);
        add(ModEntityTypes.EMU, BIRD, ModItems.HABU);
        add(ModEntityTypes.CASSOWARY, BIRD);
        // バニラ
        add(() -> EntityTypes.CHICKEN, BIRD, () -> Items.CHICKEN, () -> Items.FEATHER, () -> Items.EGG);
        add(() -> EntityTypes.PARROT, BIRD, () -> Items.FEATHER);

        // ---- 水の生き物 ----
        add(ModEntityTypes.SAKABAN, AQUATIC);
        add(ModEntityTypes.STURGEON, AQUATIC, ModItems.CAVIAR);
        add(ModEntityTypes.BETTA, AQUATIC);
        add(ModEntityTypes.ELECTRIC_CATFISH, AQUATIC);
        add(ModEntityTypes.HAMMER_HEAD, AQUATIC, ModItems.HAMMER_HEAD);
        add(ModEntityTypes.WOBBEGONG, AQUATIC);
        add(ModEntityTypes.LEAFY_SEA, AQUATIC);
        add(ModEntityTypes.OCTOPUS, AQUATIC);
        add(ModEntityTypes.CLIONE, AQUATIC, ModItems.CLIONE_STAFF);
        add(ModEntityTypes.MANTIS_SHRIMP, AQUATIC);
        add(ModEntityTypes.HERMIT_CRAB, AQUATIC);
        // バニラ
        add(() -> EntityTypes.COD, AQUATIC, () -> Items.COD, () -> Items.BONE_MEAL);
        add(() -> EntityTypes.SALMON, AQUATIC, () -> Items.SALMON, () -> Items.BONE_MEAL);
        add(() -> EntityTypes.TROPICAL_FISH, AQUATIC, () -> Items.TROPICAL_FISH, () -> Items.BONE_MEAL);
        add(() -> EntityTypes.PUFFERFISH, AQUATIC, () -> Items.PUFFERFISH, () -> Items.BONE_MEAL);
        add(() -> EntityTypes.SQUID, AQUATIC, () -> Items.INK_SAC);
        add(() -> EntityTypes.GLOW_SQUID, AQUATIC, () -> Items.GLOW_INK_SAC);
        add(() -> EntityTypes.DOLPHIN, AQUATIC, () -> Items.COD);
        add(() -> EntityTypes.NAUTILUS, AQUATIC, () -> Items.NAUTILUS_SHELL);

        // ---- 爬虫類 ----
        add(ModEntityTypes.SNAKE, REPTILE, ModItems.HABU);
        add(ModEntityTypes.CHAMELEON, REPTILE);
        add(ModEntityTypes.LEOPARD_GECKO, REPTILE, ModItems.LEOPARD_GECKO_TAIL_BELT);
        add(ModEntityTypes.ANCIENT_LIZARD, REPTILE, ModItems.ANCIENT_LIZARD_HELMET);
        add(ModEntityTypes.CROCODILE, REPTILE, ModItems.CROCODILE_JAW_CHAIN);
        // バニラ（両生類もここ）
        add(() -> EntityTypes.TURTLE, REPTILE, () -> Items.TURTLE_SCUTE, () -> Items.SEAGRASS);
        add(() -> EntityTypes.FROG, REPTILE, () -> Items.OCHRE_FROGLIGHT);
        add(() -> EntityTypes.AXOLOTL, REPTILE);

        // ---- 虫 ----
        add(ModEntityTypes.ANT, INSECT);
        add(ModEntityTypes.BUTTERFLY, INSECT);
        add(ModEntityTypes.DRAGONFLY, INSECT);
        add(ModEntityTypes.CICADA, INSECT);
        add(ModEntityTypes.FRUIT_FLY, INSECT);
        add(ModEntityTypes.FLOWER_MANTIS, INSECT, ModItems.FLOWER_MANTIS_STAFF);
        // バニラ
        add(() -> EntityTypes.BEE, INSECT, () -> Items.HONEYCOMB, () -> Items.HONEY_BOTTLE);
    }

    private BestiaryRegistry() {}

    @SafeVarargs
    private static void add(Supplier<? extends EntityType<?>> type, BestiaryCategory category,
                            Supplier<? extends ItemLike>... drops) {
        ENTRIES.add(new BestiaryEntry(type, category, List.of(drops)));
    }

    /** 図鑑のページ順 */
    public static List<BestiaryEntry> entries() {
        return Collections.unmodifiableList(ENTRIES);
    }

    public static int size() {
        return ENTRIES.size();
    }

    /** その分類に載っている数 */
    public static int size(BestiaryCategory category) {
        return countsByCategory().get(category);
    }

    public static Map<BestiaryCategory, Integer> countsByCategory() {
        Map<BestiaryCategory, Integer> counts = new EnumMap<>(BestiaryCategory.class);
        for (BestiaryCategory category : BestiaryCategory.values()) counts.put(category, 0);
        for (BestiaryEntry entry : ENTRIES) counts.merge(entry.category(), 1, Integer::sum);
        return counts;
    }

    /** 図鑑に載っていなければ null */
    public static BestiaryEntry find(EntityType<?> type) {
        if (byType == null) buildIndex();
        return byType.get(type);
    }

    /** 図鑑に載っていなければ null */
    public static BestiaryEntry find(Identifier id) {
        if (byId == null) buildIndex();
        return byId.get(id);
    }

    /** レジストリが固まってから最初に引かれたときに作る */
    private static synchronized void buildIndex() {
        Map<EntityType<?>, BestiaryEntry> types = new HashMap<>();
        Map<Identifier, BestiaryEntry> ids = new HashMap<>();
        for (BestiaryEntry entry : ENTRIES) {
            types.put(entry.type().get(), entry);
            ids.put(entry.id(), entry);
        }
        byId = ids;
        byType = types;
    }
}
