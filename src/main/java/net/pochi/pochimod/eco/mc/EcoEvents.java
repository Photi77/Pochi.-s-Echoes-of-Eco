package net.pochi.pochimod.eco.mc;

import net.minecraft.commands.suggestions.SuggestionProviders;

import net.minecraft.tags.FluidTags;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.pochi.pochimod.entity.ai.EcoPerchFavor;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.attachment.ModAttachments;
import net.pochi.pochimod.eco.core.Action;
import net.pochi.pochimod.eco.core.DamPlan;
import net.pochi.pochimod.eco.core.Advert;
import net.pochi.pochimod.eco.core.EcoSpecies;
import net.pochi.pochimod.eco.core.Habitat;
import net.pochi.pochimod.eco.core.Mind;
import net.pochi.pochimod.eco.core.MindState;
import net.pochi.pochimod.eco.core.Motive;
import net.pochi.pochimod.eco.core.Personality;
import net.pochi.pochimod.eco.core.Species;

import java.util.ArrayList;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RunAroundLikeCrazyGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.pochi.pochimod.entity.ai.EcoSkill;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Stream;

/**
 * 生態系の AI の試作をつなぐ所。
 * <ul>
 *   <li>表（{@link EcoSpecies}）にある動物がワールドに入ったら {@link EcoGoal} を足し、タグ "eco" を付けて新しい AI で動かす
 *       （自然にスポーンした動物も。元の Minecraft の AI は外す。飼われる動物（シマエナガ）だけは元の Goal を残す）</li>
 *   <li>繁殖で生まれた子に、親のタグ（親子のつながり）を付ける</li>
 *   <li>/eco コマンド（OP のみ）：spawn・on・off・show・hunger・breed・grow・land・arrive・days・status・inspect・dam</li>
 * </ul>
 */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public final class EcoEvents {
    private static final int RADIUS = 32;

    private EcoEvents() {}

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof PathfinderMob mob)) {
            return;
        }
        Species s = EcoSpecies.get(EcoGoal.idOf(mob));
        if (s != null && BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace().equals(PochiMod.MOD_ID)) {
            if (!(mob instanceof TamableAnimal)) {
                // 親クラス（カメ・ホッキョクグマ・ハチ・魚など）から受け継いだ元の Goal も外す。
                // 残すのは特技（EcoSkill）、水に浮く FloatGoal、シカをなつかせるときの RunAroundLikeCrazyGoal だけ
                mob.goalSelector.removeAllGoals(g -> !(g instanceof EcoSkill) && !(g instanceof FloatGoal) && !(g instanceof RunAroundLikeCrazyGoal));
                // 標的選びは、襲う相手を決める NearestAttackableTargetGoal だけ残す（新しい AI が「食べないが襲う相手」として受け取る）
                mob.targetSelector.removeAllGoals(g -> g.getClass() != NearestAttackableTargetGoal.class);
            }
            mob.goalSelector.addGoal(0, new EcoGoal(mob, s));
            mob.removeTag("eco_off"); // 前に /eco off で元の AI に戻した個体も、新しい AI にする
            mob.addTag(EcoGoal.TAG);
        }
    }

    /** 繁殖で生まれた子に親を覚えさせる（親が新しい AI なら子も） */
    @SubscribeEvent
    public static void onBaby(BabyEntitySpawnEvent event) {
        Mob child = event.getChild();
        if (child == null) {
            return;
        }
        for (Mob parent : new Mob[]{event.getParentA(), event.getParentB()}) {
            if (parent != null) {
                child.addTag(EcoGoal.PARENT_PREFIX + parent.getUUID());
                if (parent.entityTags().contains(EcoGoal.TAG)) {
                    child.addTag(EcoGoal.TAG);
                }
            }
        }
        // 両親とも新しい AI なら、性格を受け継ぐ
        EcoGoal a = event.getParentA() instanceof PathfinderMob pa ? EcoGoal.of(pa) : null;
        EcoGoal b = event.getParentB() instanceof PathfinderMob pb ? EcoGoal.of(pb) : null;
        if (a != null && b != null) {
            child.getData(ModAttachments.ECO_MIND)
                    .preset(MindState.newborn(a.mind(), b.mind(), new Random(child.getRandom().nextLong())));
        }
    }

    /** 10 秒ごとに動物のいる土地を記録し、1 分ごとに外から来る動物を決める */
    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            long t = level.getGameTime();
            if (t % BeaverDams.POND_STEP == 0) {
                BeaverDams.of(level).tickPonds(level);
            }
            if (t % 200 == 0) {
                EcoGoal.noteAll(level);
            }
            if (t % 1200 == 0) {
                EcoLand.of(level).minute(level);
            }
        }
    }

    /** 食べられたり狩られたりすると、その土地の豊かさが減る */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof PathfinderMob mob && mob.level() instanceof ServerLevel level && EcoGoal.of(mob) != null) {
            EcoLand.of(level).died(level, mob);
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("eco")
                .requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("spawn")
                        .executes(ctx -> spawn(ctx, "all"))
                        .then(Commands.literal("herd").executes(ctx -> spawn(ctx, "herd")))
                        .then(Commands.literal("small").executes(ctx -> spawn(ctx, "small")))
                        .then(Commands.literal("capybara").executes(ctx -> spawn(ctx, "capybara")))
                        .then(Commands.literal("crocodile").executes(ctx -> spawn(ctx, "crocodile")))
                        .then(Commands.literal("deer").executes(ctx -> spawn(ctx, "deer")))
                        .then(Commands.literal("wombat").executes(ctx -> spawn(ctx, "wombat")))
                        .then(Commands.literal("beaver").executes(ctx -> spawn(ctx, "beaver")))
                        .then(Commands.literal("porcupine").executes(ctx -> spawn(ctx, "porcupine")))
                        .then(Commands.literal("seal").executes(ctx -> spawnDivers(ctx, "seal", 3)))
                        .then(Commands.literal("otter").executes(ctx -> spawnDivers(ctx, "giant_otter", 4)))
                        .then(Commands.literal("penguin").executes(ctx -> spawnDivers(ctx, "rock_penguin", 6)))
                        .then(Commands.argument("species", StringArgument.word())
                                .suggests(SuggestionProviders.serverOnly((server, ctx, b) -> SuggestionContext.suggest(
                                        Stream.concat(GROUPS.stream(), EcoSpecies.all().stream().map(Species::id)), b)))
                                .executes(ctx -> spawnAny(ctx, StringArgument.getString(ctx, "species")))))
                .then(Commands.literal("show").executes(EcoEvents::show))
                .then(Commands.literal("hunger")
                        .then(Commands.argument("percent", IntegerArgument.integer(0, 100))
                                .executes(ctx -> hunger(ctx, IntegerArgument.getInteger(ctx, "percent")))))
                .then(Commands.literal("breed").executes(EcoEvents::breed))
                .then(Commands.literal("grow").executes(EcoEvents::grow))
                .then(Commands.literal("land").executes(EcoEvents::land))
                .then(Commands.literal("arrive").executes(EcoEvents::arrive))
                .then(Commands.literal("days")
                        .then(Commands.argument("days", IntegerArgument.integer(1, 60))
                                .executes(ctx -> days(ctx, IntegerArgument.getInteger(ctx, "days")))))
                .then(Commands.literal("status").executes(EcoEvents::status))
                .then(Commands.literal("dam").executes(EcoEvents::dam))
                .then(Commands.literal("inspect").executes(EcoEvents::inspect)));
    }

    /**
     * 周りに試しの一式を出す。
     * <ul>
     *   <li>herd：クオッカの群れ（大人 5・子 3、子には親が決まっている）とスナネコ 1（空腹 70%）</li>
     *   <li>small：リス 4・ヘビ 1・ミーアキャット 3（子 1）・マングース 1</li>
     *   <li>all：herd と small</li>
     *   <li>capybara：カピバラの群れ（大人 5・子 3）とラーテル 1（空腹 70%）</li>
     *   <li>crocodile：カピバラの群れ（大人 5・子 3）と、近くの水にワニ 1（空腹 70%）</li>
     *   <li>deer：シカ 1・メスジカ 4・子 2、wombat：ウォンバット 2、beaver：ビーバー 3・子 1（捕食者は出さない）</li>
     *   <li>seal・otter・penguin：潜る動物の群れ（空腹 60%）と魚 10 匹を、近くの水に（{@link #spawnDivers}）</li>
     *   <li>porcupine：ヤマアラシ 3 とスナネコ 1（空腹 70%）</li>
     * </ul>
     */
    private static int spawn(CommandContext<CommandSourceStack> ctx, String scene) {
        ServerLevel level = ctx.getSource().getLevel();
        Vec3 c = ctx.getSource().getPosition();
        List<Entity> made = new ArrayList<>();
        if (scene.equals("capybara") || scene.equals("crocodile")) {
            List<Entity> adults = spawnSome(level, c, "capybara", 5, false, null);
            made.addAll(adults);
            made.addAll(spawnSome(level, c, "capybara", 3, true, adults));
            if (scene.equals("capybara")) {
                made.addAll(spawnSome(level, c.add(14, 0, 0), "ratel", 1, false, null));
            } else {
                List<Entity> crocodile = spawnSome(level, c.add(14, 0, 0), "crocodile", 1, false, null);
                BlockPos water = nearestWater(level, c);
                if (water != null) {
                    crocodile.forEach(e -> e.teleportTo(water.getX() + 0.5, water.getY(), water.getZ() + 0.5));
                } else {
                    ctx.getSource().sendFailure(Component.literal("24 ブロック以内に水が無いので、ワニは陸に出しました。水辺で試してください"));
                }
                made.addAll(crocodile);
            }
        } else if (scene.equals("porcupine")) {
            made.addAll(spawnSome(level, c, "porcupine", 3, false, null));
            made.addAll(spawnSome(level, c.add(14, 0, 0), "felis", 1, false, null));
        }
        if (scene.equals("deer")) {
            made.addAll(spawnSome(level, c, "deer", 1, false, null));
            List<Entity> does = spawnSome(level, c, "doe", 4, false, null);
            made.addAll(does);
            made.addAll(spawnSome(level, c, "doe", 1, true, does));
            made.addAll(spawnSome(level, c, "deer", 1, true, does.subList(Math.min(1, does.size()), does.size())));
        } else if (scene.equals("wombat")) {
            made.addAll(spawnSome(level, c, "wombat", 2, false, null));
        } else if (scene.equals("beaver")) {
            List<Entity> adults = spawnSome(level, c, "beaver", 3, false, null);
            made.addAll(adults);
            made.addAll(spawnSome(level, c, "beaver", 1, true, adults));
        }
        if (scene.equals("all") || scene.equals("herd")) {
            List<Entity> adults = spawnSome(level, c, "quokka", 5, false, null);
            made.addAll(adults);
            made.addAll(spawnSome(level, c, "quokka", 3, true, adults));
            List<Entity> cat = spawnSome(level, c.add(14, 0, 0), "felis", 1, false, null);
            made.addAll(cat);
        }
        if (scene.equals("all") || scene.equals("small")) {
            made.addAll(spawnSome(level, c, "squirrel", 4, false, null));
            made.addAll(spawnSome(level, c, "snake", 1, false, null));
            List<Entity> meerkats = spawnSome(level, c, "meerkat", 3, false, null);
            made.addAll(meerkats);
            made.addAll(spawnSome(level, c, "meerkat", 1, true, meerkats));
            made.addAll(spawnSome(level, c, "mongoose", 1, false, null));
        }
        int count = made.size();
        ctx.getSource().sendSuccess(() -> Component.literal("生態系の AI で動く動物を " + count + " 匹出しました"
                + (Set.of("small", "deer", "wombat", "beaver").contains(scene) ? "" : "（捕食者は少し離れた所。空腹 70% にしてあります）")), true);
        return count;
    }

    /** まとめて出せる仲間分け */
    private static final List<String> GROUPS = List.of("birds", "bugs", "walkers", "fishes");

    private static boolean inGroup(Species s, String group) {
        return switch (group) {
            case "birds" -> s.traits().flies() && s.traits().walkRange() > 0;
            case "bugs" -> s.traits().flies() && s.traits().walkRange() <= 0;
            case "fishes" -> s.traits().aquatic();
            default -> !s.traits().flies() && !s.traits().aquatic() && !s.traits().dives();
        };
    }

    /** 種の名前なら、その種を（群れなら 5 匹、単独なら 2 匹）、仲間分けの名前なら、全部の種を 2 匹ずつ出す。水の動物は近くの水に */
    private static int spawnAny(CommandContext<CommandSourceStack> ctx, String name) {
        ServerLevel level = ctx.getSource().getLevel();
        Vec3 c = ctx.getSource().getPosition();
        List<Species> list = GROUPS.contains(name) ? EcoSpecies.all().stream().filter(s -> inGroup(s, name)).toList()
                : EcoSpecies.get(name) != null ? List.of(EcoSpecies.get(name)) : List.of();
        if (list.isEmpty()) {
            ctx.getSource().sendFailure(Component.literal("生態系の AI の表に無い動物です: " + name));
            return 0;
        }
        BlockPos water = list.get(0).traits().aquatic() ? nearestWater(level, c) : null;
        if (water == null && list.get(0).traits().aquatic()) {
            ctx.getSource().sendFailure(Component.literal("24 ブロック以内に水がありません。水辺で試してください"));
            return 0;
        }
        int n = 0;
        for (Species s : list) {
            int count = list.size() > 1 || s.group() == Species.GroupStyle.SOLITARY ? 2 : 5;
            for (Entity e : spawnSome(level, c, s.id(), count, false, null)) {
                if (water != null) {
                    e.teleportTo(water.getX() + level.getRandom().nextDouble(), water.getY(), water.getZ() + level.getRandom().nextDouble());
                }
                pendingHunger((PathfinderMob) e, 0.5);
                n++;
            }
        }
        int made = n;
        ctx.getSource().sendSuccess(() -> Component.literal("生態系の AI で動く動物を " + made + " 匹（" + list.size() + " 種、空腹 50%）出しました"), true);
        return made;
    }

    /** 潜る動物の群れ（空腹 60%）と魚 10 匹を、近くの水に出す */
    private static int spawnDivers(CommandContext<CommandSourceStack> ctx, String name, int count) {
        ServerLevel level = ctx.getSource().getLevel();
        BlockPos water = nearestWater(level, ctx.getSource().getPosition());
        if (water == null) {
            ctx.getSource().sendFailure(Component.literal("24 ブロック以内に水がありません。水辺で試してください"));
            return 0;
        }
        for (Entity e : spawnSome(level, ctx.getSource().getPosition(), name, count, false, null)) {
            e.teleportTo(water.getX() + level.getRandom().nextDouble(), water.getY(), water.getZ() + level.getRandom().nextDouble());
            pendingHunger((PathfinderMob) e, 0.6);
        }
        BlockPos deep = water;
        while (deep.getY() > water.getY() - 4 && level.getFluidState(deep.below()).is(FluidTags.WATER)) {
            deep = deep.below();
        }
        for (int i = 0; i < 10; i++) {
            Entity fish = (i % 2 == 0 ? EntityTypes.COD : EntityTypes.SALMON).create(level, EntitySpawnReason.COMMAND);
            if (fish != null) {
                fish.snapTo(deep.getX() + level.getRandom().nextDouble(), deep.getY(), deep.getZ() + level.getRandom().nextDouble(), 0, 0);
                level.addFreshEntity(fish);
            }
        }
        ctx.getSource().sendSuccess(() -> Component.literal("潜る動物 " + count + " 匹（空腹 60%）と魚 10 匹を、近くの水に出しました"), true);
        return count;
    }

    /** 登録されていない種は飛ばす。baby なら parents の誰かを親にする */
    /** 近くの水面（24 ブロックまで、岸から少し離れた所を先に） */
    private static BlockPos nearestWater(ServerLevel level, Vec3 c) {
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int dx = -24; dx <= 24; dx++) {
            for (int dz = -24; dz <= 24; dz++) {
                int x = (int) Math.floor(c.x) + dx, z = (int) Math.floor(c.z) + dz;
                BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
                double d = dx * dx + dz * dz;
                if (d < bestD && Math.abs(pos.getY() - c.y) < 8 && level.getFluidState(pos).is(FluidTags.WATER)
                        && level.getFluidState(pos.offset(dx < 0 ? -2 : 2, 0, 0)).is(FluidTags.WATER)) {
                    best = pos;
                    bestD = d;
                }
            }
        }
        return best;
    }

    private static List<Entity> spawnSome(ServerLevel level, Vec3 c, String name, int count, boolean baby, List<Entity> parents) {
        List<Entity> out = new ArrayList<>();
        Identifier id = Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, name);
        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
            return out;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(id);
        for (int i = 0; i < count; i++) {
            Entity e = type.create(level, EntitySpawnReason.COMMAND);
            if (e == null) {
                continue;
            }
            double a = level.getRandom().nextDouble() * Math.PI * 2, r = 2 + level.getRandom().nextDouble() * 6;
            double x = c.x + Math.cos(a) * r, z = c.z + Math.sin(a) * r;
            e.snapTo(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z)), z,
                    level.getRandom().nextFloat() * 360, 0);
            e.addTag(EcoGoal.TAG);
            if (baby && e instanceof Mob mob) {
                mob.setBaby(true);
                if (parents != null && !parents.isEmpty()) {
                    Entity parent = parents.get(i % parents.size());
                    e.addTag(EcoGoal.PARENT_PREFIX + parent.getUUID());
                    e.snapTo(parent.getX() + 1, parent.getY(), parent.getZ(), e.getYRot(), 0);
                }
            }
            level.addFreshEntity(e);
            if ((name.equals("felis") || name.equals("ratel") || name.equals("crocodile")) && e instanceof PathfinderMob pm) {
                pendingHunger(pm, 0.7);
            }
            out.add(e);
        }
        return out;
    }

    /** EcoGoal は最初の tick で動き出すので、空腹は Goal が見つかってから決める */
    private static void pendingHunger(PathfinderMob mob, double hunger) {
        mob.goalSelector.getAvailableGoals().stream()
                .filter(w -> w.getGoal() instanceof EcoGoal)
                .findFirst()
                .ifPresent(w -> ((EcoGoal) w.getGoal()).needs().setHunger(hunger));
    }

    private static List<PathfinderMob> around(CommandContext<CommandSourceStack> ctx) {
        ServerLevel level = ctx.getSource().getLevel();
        Vec3 c = ctx.getSource().getPosition();
        return level.getEntitiesOfClass(PathfinderMob.class, new AABB(c, c).inflate(RADIUS),
                m -> EcoSpecies.get(EcoGoal.idOf(m)) != null);
    }

    private static int show(CommandContext<CommandSourceStack> ctx) {
        EcoGoal.showState = !EcoGoal.showState;
        if (!EcoGoal.showState) {
            for (PathfinderMob m : around(ctx)) {
                if (m.entityTags().contains(EcoGoal.TAG)) {
                    m.setCustomName(null);
                    m.setCustomNameVisible(false);
                }
            }
        }
        ctx.getSource().sendSuccess(() -> Component.literal("頭の上の状態表示: " + (EcoGoal.showState ? "オン" : "オフ")), true);
        return 1;
    }

    private static int hunger(CommandContext<CommandSourceStack> ctx, int percent) {
        int n = 0;
        for (PathfinderMob m : around(ctx)) {
            EcoGoal g = EcoGoal.of(m);
            if (g != null) {
                g.needs().setHunger(percent / 100.0);
                n++;
            }
        }
        int count = n;
        ctx.getSource().sendSuccess(() -> Component.literal("空腹を " + percent + "% にしました: " + count + " 匹"), true);
        return n;
    }

    /** 子を作りたい気持ちを最大に、空腹を 10% にする（試すため。数の上限はそのまま） */
    /** 近くのビーバーのダムの場所と進み具合 */
    private static int dam(CommandContext<CommandSourceStack> ctx) {
        ServerLevel level = ctx.getSource().getLevel();
        DamPlan plan = BeaverDams.of(level).near(BlockPos.containing(ctx.getSource().getPosition()));
        if (plan == null) {
            ctx.getSource().sendFailure(Component.literal("48 ブロック以内に、ビーバーのダムはありません"));
            return 0;
        }
        BlockPos c = BeaverDams.center(plan);
        int[] pond = BeaverDams.of(level).pond(plan);
        int left = BeaverDams.missing(level, plan).size(), all = plan.size();
        ctx.getSource().sendSuccess(() -> Component.literal("ダム " + c.getX() + " " + c.getY() + " " + c.getZ() + "：幅 " + plan.width()
                + "、" + (all - left) + " / " + all + " ブロック" + (left == 0 ? "（できあがり）" : "")
                + (pond[2] > 0 ? "、池 " + pond[0] + " / " + pond[1] + " 行（広さ " + pond[2] + "）" : "、池なし")), false);
        return all - left;
    }

    private static int breed(CommandContext<CommandSourceStack> ctx) {
        int n = 0;
        for (PathfinderMob m : around(ctx)) {
            EcoGoal g = EcoGoal.of(m);
            if (g != null && !m.isBaby()) {
                g.needs().set(Motive.MATING, 1);
                g.needs().setHunger(0.1);
                n++;
            }
        }
        int count = n;
        ctx.getSource().sendSuccess(() -> Component.literal("子を作りたい気持ちを最大にしました: 大人 " + count + " 匹"), true);
        return n;
    }

    /** 子を大人にする（試すため） */
    private static int grow(CommandContext<CommandSourceStack> ctx) {
        int n = 0;
        for (PathfinderMob m : around(ctx)) {
            if (EcoGoal.of(m) != null && m.isBaby()) {
                m.setBaby(false);
                n++;
            }
        }
        int count = n;
        ctx.getSource().sendSuccess(() -> Component.literal("大人にしました: " + count + " 匹"), true);
        return n;
    }

    /** 今いる土地の豊かさと、近くの数を見る */
    private static int land(CommandContext<CommandSourceStack> ctx) {
        ServerLevel level = ctx.getSource().getLevel();
        Vec3 c = ctx.getSource().getPosition();
        Habitat h = EcoLand.of(level).at(level, c);
        if (h == null) {
            ctx.getSource().sendFailure(Component.literal("この土地には、まだ生態系の AI の動物の記録がありません"));
            return 0;
        }
        StringBuilder sb = new StringBuilder("この土地の豊かさ（近くの数）:");
        h.richness().forEach((id, v) -> sb.append('\n').append(id).append(' ').append(pct(v)).append("%（")
                .append(EcoLand.count(level, c, id)).append(" 匹）"));
        String text = sb.toString();
        ctx.getSource().sendSuccess(() -> Component.literal(text), false);
        return h.richness().size();
    }

    /** 外から来る動物を、確率を待たずに今決める（数の条件はそのまま） */
    private static int arrive(CommandContext<CommandSourceStack> ctx) {
        ServerLevel level = ctx.getSource().getLevel();
        int n = EcoLand.of(level).arrive(level, ctx.getSource().getPosition(), true);
        ctx.getSource().sendSuccess(() -> Component.literal(n > 0 ? "外から " + n + " 匹来ました" : "今は来る動物がいません"), true);
        return n;
    }

    /** 今いる土地の豊かさだけを、days 日分進める（試すため。動物や時刻は進まない） */
    private static int days(CommandContext<CommandSourceStack> ctx, int days) {
        ServerLevel level = ctx.getSource().getLevel();
        EcoLand land = EcoLand.of(level);
        Habitat h = land.at(level, ctx.getSource().getPosition());
        if (h != null) {
            land.skip(h, days);
        }
        return land(ctx);
    }

    private static int status(CommandContext<CommandSourceStack> ctx) {
        Map<String, Map<Action, Integer>> table = new java.util.TreeMap<>();
        StringBuilder sb = new StringBuilder();
        for (PathfinderMob m : around(ctx)) {
            EcoGoal g = EcoGoal.of(m);
            if (g != null) {
                table.computeIfAbsent(EcoGoal.idOf(m), k -> new EnumMap<>(Action.class)).merge(g.action(), 1, Integer::sum);
            }
        }
        table.forEach((id, m) -> sb.append(id).append(": ").append(m).append('\n'));
        String text = sb.isEmpty() ? "近くに生態系の AI で動く動物はいません" : sb.toString().trim();
        ctx.getSource().sendSuccess(() -> Component.literal(text), false);
        return table.size();
    }

    /** 一番近い 1 匹の頭の中（性格・順位・欲求・点の高い広告）を見る */
    private static int inspect(CommandContext<CommandSourceStack> ctx) {
        Vec3 c = ctx.getSource().getPosition();
        PathfinderMob mob = around(ctx).stream()
                .filter(m -> EcoGoal.of(m) != null)
                .min(Comparator.comparingDouble(m -> m.distanceToSqr(c)))
                .orElse(null);
        if (mob == null) {
            ctx.getSource().sendFailure(Component.literal("近くに生態系の AI で動く動物はいません"));
            return 0;
        }
        Mind mind = EcoGoal.of(mob).mind();
        Personality p = mind.personality();
        StringBuilder sb = new StringBuilder();
        sb.append(mob.getType().getDescription().getString()).append(mind.baby() ? "（子）" : "")
                .append(" 順位").append(Math.round(mind.rank() * 100)).append('\n');
        sb.append(String.format("性格: 大胆%d 社交%d 親の愛情%d 攻撃%d%n",
                pct(p.boldness()), pct(p.sociability()), pct(p.parental()), pct(p.aggression())));
        sb.append("欲求:");
        for (Motive m : Motive.values()) {
            sb.append(' ').append(m.label()).append(pct(mind.needs().get(m)));
        }
        for (String id : EcoSpecies.all().stream().map(Species::id).toList()) {
            if (mind.dread(id) > 0) {
                sb.append("\n嫌いな相手: ").append(id).append(' ').append(pct(mind.dread(id)));
            }
        }
        sb.append("\n広告（点の高い順）:");
        for (Advert a : mind.lastAdverts()) {
            sb.append(' ').append(a.action().label()).append(String.format("%.2f", a.score()));
        }
        if (mob instanceof EcoPerchFavor f && f.favoredSpot() != null) {
            BlockPos spot = f.favoredSpot();
            sb.append("\nとまりたい場所: ").append(spot.getX()).append(' ').append(spot.getY()).append(' ').append(spot.getZ());
        }
        String text = sb.toString();
        ctx.getSource().sendSuccess(() -> Component.literal(text), false);
        return 1;
    }

    private static int pct(double v) {
        return (int) Math.round(v * 100);
    }
}
