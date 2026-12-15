package net.pochi.pochimod.eco.mc;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.pochi.pochimod.entity.custom.base.TongueHunter;
import net.pochi.pochimod.entity.Individuality;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.attachment.ModAttachments;
import net.pochi.pochimod.eco.core.Action;
import net.pochi.pochimod.eco.core.Advert;
import net.pochi.pochimod.eco.core.EcoSpecies;
import net.pochi.pochimod.eco.core.Forage;
import net.pochi.pochimod.eco.core.Mind;
import net.pochi.pochimod.eco.core.MindState;
import net.pochi.pochimod.eco.core.Motive;
import net.pochi.pochimod.eco.core.Needs;
import net.pochi.pochimod.eco.core.Perception;
import net.pochi.pochimod.eco.core.Seen;
import net.pochi.pochimod.eco.core.Species;
import net.pochi.pochimod.entity.ai.AttackPose;
import net.pochi.pochimod.entity.ai.BankClimb;
import net.pochi.pochimod.entity.ai.EcoDriven;
import net.pochi.pochimod.entity.ai.EcoFlyControl;
import net.pochi.pochimod.entity.ai.EcoSkill;
import net.pochi.pochimod.entity.ai.EcoSwimmer;

import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

/**
 * 生態系の AI と Minecraft をつなぐ薄い層。判断は {@link Mind}（Minecraft に依存しない）に任せ、
 * ここでは周りを調べて {@link Seen} の一覧を作ることと、選ばれた行動をバニラの移動で動かすことだけをする。
 *
 * <p>タグ {@link #TAG}（"eco"）が付いた個体で動く。表にある動物の元の Goal（散歩・繁殖・親について行くなど）は消してあり、
 * {@link EcoSkill} の付いた特技の Goal だけが「特技」という行動として残る。水に浮く FloatGoal も残す。
 * 元の標的選び（targetSelector の NearestAttackableTargetGoal）は残していて、襲う相手として受け取る。
 * 性格・順位・欲求は {@link EcoData} で保存する。親子のつながりはタグ {@link #PARENT_PREFIX}＋親の UUID で保存される。
 */
public class EcoGoal extends Goal {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String TAG = "eco";
    /** 子に付けるタグ（後ろに親の UUID）。親子のつながりはこれで覚える */
    public static final String PARENT_PREFIX = "eco_parent_";
    /** 周りを調べて行動を決め直す間隔（tick） */
    private static final int THINK_INTERVAL = 10;
    /** 攻撃されてからこの tick の間は「攻撃してきた相手」として覚えている */
    private static final int ATTACK_MEMORY = 100;
    /** 走る速さの倍率。子は大人より遅い（ねらわれやすい） */
    private static final double FLEE_SPEED = 1.5, BABY_FLEE_SPEED = 1.25, HUNT_SPEED = 1.4;
    /** 好物を持ったプレイヤーに気づく距離（バニラの TemptGoal と同じ 10 ブロック） */
    private static final double TEMPT_RANGE = 10;
    /** 舌で捕まえる動物が、獲物の近くで忍び寄る速さ */
    private static final double STALK_SPEED = 0.5;
    /** 子を作るときに、同じ種の数を数える範囲 */
    private static final double CROWD_RADIUS = 32;
    /** 旅立ちで、元の場所からこれだけ離れ、プレイヤーがこの距離にいなければ、いなくなる */
    private static final double LEAVE_DISTANCE = 40, UNSEEN_DISTANCE = 32;
    /** 食事でもある特技を始める空腹 */
    private static final double MEAL_HUNGER = 0.2;
    /** 子が生まれたあと、次の繁殖まで休む tick（バニラと同じ） */
    private static final int PARENT_REST = 6000;
    private static final Identifier WEAK_ID = Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "eco_weak");
    /** 動いている EcoGoal（仲間・天敵の様子を見るため） */
    private static final Map<PathfinderMob, EcoGoal> ACTIVE = new WeakHashMap<>();
    /** 頭の上に状態を出すか（/eco show） */
    static boolean showState = false;

    private final PathfinderMob mob;
    private final Species species;
    private final Mind mind;
    private final Random random;
    /** 飛ぶ動物の体の動かし方（飛ばない動物は null） */
    @Nullable private final EcoFlight flight;
    /** 小さな魚の、元の移動（動いている間だけ、泳ぎの移動に差し替える） */
    @Nullable private PathNavigation oldNavigation;
    @Nullable private MoveControl<?> oldControl;
    private final Map<Integer, LivingEntity> seenEntities = new HashMap<>();
    private int thinkTimer;
    private int attackCooldown;
    private boolean nearMate;
    /** 求愛で寄り添っている時間（tick） */
    private int courtTicks;
    private int nextSurvey, preyAround, rivalsAround = 1;
    /** 旅立ちを始めた場所 */
    @Nullable private Vec3 leftFrom;
    @Nullable private BlockPos food;
    @Nullable private BlockPos water;
    private int nextWaterSearch, nextFoodSearch;
    /** その動物ならではの特技（元の Goal をそのまま使う） */
    private final List<Goal> skills = new ArrayList<>();
    /** 今できる（または今している）特技 */
    @Nullable private Goal skill;
    private boolean skillRunning;
    private int skillSince, nextSkill, nextMealSearch;
    private int leapCooldown;
    private int spookCooldown, nextShore;
    /** 最後に息ができた場所（氷の下や洞窟から戻るため） */
    @Nullable private Vec3 lastAir;
    @Nullable private Vec3 groupCenter;
    @Nullable private Vec3 fleeTo;
    /** 怖い相手を最後に見た場所（見えなくなっても、そこから逃げる・そこを見る） */
    @Nullable private Vec3 threatPos;

    public EcoGoal(PathfinderMob mob, Species species) {
        this.mob = mob;
        this.species = species;
        this.random = new Random(mob.getRandom().nextLong());
        this.mind = new Mind(species, mob.isBaby(), this.random);
        if (mob.hasData(ModAttachments.ECO_MIND)) {
            MindState saved = mob.getData(ModAttachments.ECO_MIND).loaded();
            if (saved != null) {
                this.mind.restore(saved);
            }
        }
        this.thinkTimer = mob.getId() % THINK_INTERVAL; // 全員が同じ tick に調べないようにずらす
        // 泳ぐ動物は自分で浮くので、元の FloatGoal（JUMP）も止める
        this.flight = species.traits().flies() ? new EcoFlight(mob, species.traits(), this.random) : null;
        this.setFlags(mob instanceof EcoSwimmer || this.flight != null ? EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP)
                : EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    /** このワールドで動いている個体を、今いる土地に記録する */
    static void noteAll(ServerLevel level) {
        EcoLand land = EcoLand.of(level);
        for (PathfinderMob m : ACTIVE.keySet()) {
            if (m.level() == level && m.isAlive() && !m.isRemoved()) {
                land.note(level, m);
            }
        }
    }

    @Nullable
    static EcoGoal of(PathfinderMob mob) {
        return ACTIVE.get(mob);
    }

    static String idOf(Entity e) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
    }

    /** child のタグに parent が親として書かれているか */
    static boolean isParent(Entity parent, Entity child) {
        return child.entityTags().contains(PARENT_PREFIX + parent.getUUID());
    }

    public Mind mind() {
        return this.mind;
    }

    public Needs needs() {
        return this.mind.needs();
    }

    public Action action() {
        return this.mind.current().action();
    }

    @Override
    public boolean canUse() {
        return this.mob.entityTags().contains(TAG) && this.mob.isAlive() && !this.mob.isVehicle() // 人が乗っている間は任せる
                && !(this.mob instanceof TamableAnimal t && t.isTame()) // 飼い主のいるものも
                && !(this.mob instanceof EcoDriven d && d.busyWithPlayer());
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        ACTIVE.put(this.mob, this);
        if (this.mob instanceof EcoSwimmer swimmer) {
            swimmer.setEcoSwimming(true);
        }
        if (this.mob instanceof EcoDriven driven) {
            driven.setEcoDriven(true);
        }
        if (this.flight != null) {
            this.flight.start();
        } else if (this.species.traits().aquatic() && this.species.traits().airSpeed() > 0) {
            this.mob.getNavigation().stop();
            this.oldNavigation = this.mob.navigation;
            this.oldControl = this.mob.moveControl;
            this.mob.navigation = new WaterBoundPathNavigation(this.mob, this.mob.level());
            this.mob.moveControl = EcoFlyControl.swimming(this.mob, this.species.traits().airSpeed() * Individuality.speedFactor(this.mob));
        }
        this.skills.clear();
        this.mob.goalSelector.getAvailableGoals().stream()
                .filter(w -> w.getGoal() instanceof EcoSkill)
                .sorted(Comparator.comparingInt(WrappedGoal::getPriority))
                .forEach(w -> this.skills.add(w.getGoal()));
        // 新しい AI で動き出した個体だけ、頭の中身を保存する
        this.mob.getData(ModAttachments.ECO_MIND).track(this.mind);
    }

    @Override
    public void stop() {
        ACTIVE.remove(this.mob);
        this.endSkill(20);
        this.pose(false);
        this.mob.getNavigation().stop();
        if (this.mob instanceof EcoSwimmer swimmer) {
            swimmer.setEcoSwimming(false);
        }
        if (this.mob instanceof EcoDriven driven) {
            driven.setEcoDriven(false);
        }
        if (this.flight != null) {
            this.flight.stop();
        }
        if (this.oldNavigation != null) {
            this.mob.navigation = this.oldNavigation;
            this.mob.moveControl = this.oldControl;
            this.mob.setNoGravity(false);
            this.oldNavigation = null;
        }
        this.setWeak(false);
    }

    @Override
    public void tick() {
        boolean day = this.mob.level().isBrightOutside();
        this.mind.setBaby(this.mob.isBaby());
        this.mind.setFed(this.mob instanceof Animal a && a.isInLove());
        this.mind.setInWater(this.mob.isInWater());
        this.mind.setSubmerged(this.mob.isEyeInFluid(FluidTags.WATER));
        if (this.flight != null) {
            this.mind.setAirborne(this.flight.airborne());
        }
        this.mind.update(1, day, this.nearMate);
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.leapCooldown > 0) {
            this.leapCooldown--;
        }
        if (this.spookCooldown > 0) {
            this.spookCooldown--;
        }
        this.pollSkill();
        if (--this.thinkTimer <= 0) {
            this.thinkTimer = THINK_INTERVAL;
            Advert before = this.mind.current();
            Advert next = this.mind.think(this.perceive(day));
            if (!next.sameAs(before)) {
                this.endSkill(20);
                this.pose(false);
                this.mob.getNavigation().stop();
                this.fleeTo = null;
                this.courtTicks = 0;
            }
            boolean weak = this.mind.needs().isWeak();
            this.setWeak(weak);
            if (this.flight != null) {
                this.flight.setPower(weak ? 0.7 : 1);
            }
            if (weak && this.mob instanceof Animal animal && animal.isInLove()) {
                animal.resetLove(); // 弱っているあいだは繁殖しない
            }
            if (showState) {
                this.mob.setCustomName(Component.literal(String.format("%s 空腹%d%% 順位%d%s%s",
                        next.action().label(), Math.round(this.mind.needs().hunger() * 100), Math.round(this.mind.rank() * 100),
                        this.mind.baby() ? " 子" : "", weak ? " 弱" : "")));
                this.mob.setCustomNameVisible(true);
            }
        }
        this.act();
        if (this.flight != null) {
            this.flight.tick(this.action() == Action.HUNT && this.species.traits().plunges());
        }
        if (this.species.traits().dives() && this.mob.isInWater()) {
            this.swim();
            if (this.mob.tickCount % 5 == 0 && !this.mob.isEyeInFluid(FluidTags.WATER)) {
                BlockPos top = this.mob.blockPosition();
                top = this.isWater(top) ? top : top.below();
                if (this.surfaceAbove(top) != null) {
                    this.lastAir = Vec3.atBottomCenterOf(top);
                }
            }
        }
    }

    // ---- 特技 ----

    /** 特技の Goal が使えるかを、バニラと同じ 2 tick ごとに聞く（中の待ち時間がこの間隔で数えられている） */
    private void pollSkill() {
        if (this.skills.isEmpty() || this.skillRunning || this.mob.tickCount % 2 != 0) {
            return;
        }
        if (this.skill != null) {
            if (this.mob.tickCount - this.skillSince > 100) {
                this.skill = null; // 選ばれないまま時間がたったので、調べ直す
            }
            return;
        }
        if (this.mob.tickCount < this.nextSkill) {
            return;
        }
        for (Goal g : this.skills) {
            if (((EcoSkill) g).isMeal()) {
                // 食事の特技は、お腹がすいたときだけ、2 秒ごとに探す
                if (this.mind.needs().hunger() < MEAL_HUNGER || this.mob.tickCount < this.nextMealSearch) {
                    continue;
                }
                this.nextMealSearch = this.mob.tickCount + 40;
                ((EcoSkill) g).searchNow();
            }
            if (g.canUse()) {
                this.skill = g;
                this.skillSince = this.mob.tickCount;
                return;
            }
        }
    }

    private void runSkill() {
        if (this.skill == null) {
            this.mind.finish();
            return;
        }
        if (!this.skillRunning) {
            this.skillRunning = true;
            this.skillSince = this.mob.tickCount;
            this.skill.start();
        }
        boolean even = this.mob.tickCount % 2 == 0;
        boolean tooLong = this.mob.tickCount - this.skillSince > ((EcoSkill) this.skill).maxSkillTicks();
        if (tooLong || (even && !this.skill.canContinueToUse())) {
            // 長い特技（シカが木の皮を剥ぐなど）のあとは、同じくらい休む（木の前から動かなくならないように）
            this.endSkill(Math.clamp(this.mob.tickCount - this.skillSince, 100, 2400));
            this.mind.finish();
        } else if (even || this.skill.requiresUpdateEveryTick()) {
            int done = ((EcoSkill) this.skill).timesDone();
            this.skill.tick();
            if (((EcoSkill) this.skill).isMeal() && ((EcoSkill) this.skill).timesDone() > done) {
                this.mind.needs().eat(EcoSpecies.SKILL_MEAL); // 1 回で食べ終わり
                this.endSkill(100);
                this.mind.finish();
            }
        }
    }

    /** 特技をやめる（していなければ何もしない） */
    private void endSkill(int rest) {
        if (this.skillRunning) {
            this.skill.stop();
            this.skillRunning = false;
            this.skill = null;
            this.nextSkill = this.mob.tickCount + rest;
        }
    }

    private void pose(boolean attacking) {
        if (this.mob instanceof AttackPose p) {
            p.setAttacking(attacking);
        }
    }

    // ---- 周りを調べる ----

    private double healthFrac(LivingEntity e) {
        return e.getMaxHealth() > 0 ? e.getHealth() / e.getMaxHealth() : 1;
    }

    /** 相手の今の強さ（同じ物差しで比べる） */
    private double strengthOf(LivingEntity e) {
        if (e instanceof PathfinderMob pm && ACTIVE.get(pm) != null) {
            return ACTIVE.get(pm).mind.strength(this.healthFrac(e));
        }
        if (e instanceof Player) {
            return 3.0 * this.healthFrac(e);
        }
        Species s = EcoSpecies.get(idOf(e));
        double base = s != null ? s.strength() : 1.0;
        return base * this.healthFrac(e) * (e.isBaby() ? 0.3 : 1.0);
    }

    private boolean recentlyHurtBy(LivingEntity victim, @Nullable LivingEntity attacker) {
        return attacker != null && attacker.isAlive() && victim.getLastHurtByMobTimestamp() + ATTACK_MEMORY > victim.tickCount;
    }

    /** 仲間の子を襲っている天敵の id（いなければ -1） */
    private int babyAttacker(LivingEntity baby, List<LivingEntity> around) {
        LivingEntity a = baby.getLastHurtByMob();
        if (this.recentlyHurtBy(baby, a) && !EcoSpecies.sameKind(idOf(a), this.species.id())) {
            return a.getId();
        }
        for (LivingEntity e : around) {
            if (e instanceof PathfinderMob pm) {
                EcoGoal g = ACTIVE.get(pm);
                if (g != null && g.action() == Action.HUNT && g.mind.current().target() == baby.getId() && e.distanceTo(baby) < 10) {
                    return e.getId();
                }
            }
        }
        return -1;
    }

    /** 獲物と競争相手を広く数える（重いので 5 秒に 1 回。草食は数えない） */
    private void survey(ServerLevel level) {
        if (!this.species.isHunter() || this.mob.tickCount < this.nextSurvey) {
            return;
        }
        this.nextSurvey = this.mob.tickCount + 100;
        this.preyAround = 0;
        this.rivalsAround = 1;
        for (PathfinderMob e : level.getEntitiesOfClass(PathfinderMob.class, this.mob.getBoundingBox().inflate(CROWD_RADIUS),
                e -> e != this.mob && e.isAlive())) {
            String id = idOf(e);
            if (this.species.eats(id, e.isBaby())) {
                this.preyAround++;
            } else if (id.equals(this.species.id()) && !e.isBaby()) {
                this.rivalsAround++;
            }
        }
    }

    private Perception perceive(boolean day) {
        ServerLevel level = (ServerLevel) this.mob.level();
        this.survey(level);
        String me = this.species.id();
        double r = this.species.senseRadius();
        boolean diver = this.species.traits().dives() || this.species.traits().aquatic();
        // 潜る動物は、水の底の方まで、飛ぶ動物は、上も下も遠くまで見る
        AABB box = this.mob.getBoundingBox().inflate(r, (diver && this.mob.isInWater()) || this.flight != null ? r : 4, r);
        List<LivingEntity> around = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != this.mob && e.isAlive());
        List<Seen> seen = new ArrayList<>();
        this.seenEntities.clear();
        double myRank = this.mind.rank();
        double want = this.species.groupRadius() > 0 ? this.species.groupRadius() : 4;

        int mates = 0;
        boolean near = false, contested = false;
        double cx = 0, cy = 0, cz = 0;
        for (LivingEntity e : around) {
            double d = this.mob.distanceTo(e);
            if (d > r) {
                continue;
            }
            int id = e.getId();
            if (e instanceof Player player) {
                if (!player.isSpectator() && d <= TEMPT_RANGE && this.mob instanceof Animal animal
                        && (animal.isFood(player.getMainHandItem()) || animal.isFood(player.getOffhandItem()))) {
                    seen.add(Seen.tempter(id, d)); // 好物を持っている人は怖くない
                    this.seenEntities.put(id, e);
                    continue;
                }
                if (!(this.mob instanceof AbstractHorse h && h.isTamed()) && !player.isSpectator() && !player.isCreative() && !player.isShiftKeyDown()) {
                    seen.add(new Seen(id, Seen.Kind.PLAYER, "", d, false, 0, this.strengthOf(e), false, -1, false, null, -1, 0, false));
                    this.seenEntities.put(id, e);
                }
                continue;
            }
            String other = idOf(e);
            Species otherSpecies = EcoSpecies.get(other);
            boolean otherFlies = otherSpecies != null && otherSpecies.traits().flies();
            EcoGoal g = e instanceof PathfinderMob pm ? ACTIVE.get(pm) : null;
            Action doing = g != null ? g.action() : null;
            int doingTarget = g != null ? g.mind.current().target() : -1;
            if (EcoSpecies.sameKind(other, me)) {
                mates++;
                cx += e.getX();
                cy += e.getY();
                cz += e.getZ();
                if (d < want) {
                    near = true;
                }
                double rank = g != null ? g.mind.rank() : 0.5;
                boolean kin = isParent(this.mob, e) || isParent(e, this.mob);
                if (kin && this.mind.baby() && !e.isBaby() && d < 3 && g != null) {
                    this.feedFrom(g);
                }
                int attackedBy = e.isBaby() ? this.babyAttacker(e, around) : -1;
                if (attackedBy >= 0) {
                    this.seenEntities.put(attackedBy, (LivingEntity) level.getEntity(attackedBy));
                }
                double fear = g != null ? g.mind.needs().get(Motive.SAFETY) : 0;
                if (doing == Action.FLEE && doingTarget >= 0 && level.getEntity(doingTarget) instanceof LivingEntity scary) {
                    this.seenEntities.putIfAbsent(doingTarget, scary); // 仲間が逃げている相手（自分にはまだ見えていなくても）
                }
                if (g != null && g.action() == Action.GRAZE && rank > myRank && d < 4) {
                    contested = true; // 上位の仲間がすぐ近くで食べている
                }
                seen.add(new Seen(id, Seen.Kind.MATE, other, d, e.isBaby(), rank, this.strengthOf(e), kin, attackedBy,
                        false, doing, doingTarget, fear, false, g != null && g.mind.readyToMate() && EcoSpecies.canPair(me, other)));
            } else if (EcoSpecies.isPredatorOf(other, me)) {
                if (this.flight != null && !otherFlies && EcoFlight.outOfReach(this.mob, e)) {
                    continue; // 枝の上や空にいれば、地面の天敵は怖くない
                }
                seen.add(new Seen(id, Seen.Kind.PREDATOR, other, d, e.isBaby(), 0, this.strengthOf(e), false, -1, false, doing, doingTarget, 0, false, false,
                        g != null && g.species.traits().ambushes() && e.isInWater()));
            } else if (this.species.eats(other, e.isBaby())) {
                if (diver && (!e.isInWater() || !this.mob.hasLineOfSight(e))) {
                    continue; // 岩や岸の向こうの魚は見えない
                }
                if (this.flight == null && otherFlies && EcoFlight.outOfReach(e, this.mob)) {
                    continue; // 飛んでいる獲物には届かない
                }
                if (this.flight != null && ((e.isInWater() && !this.flight.canPlunge()) || !this.mob.hasLineOfSight(e))) {
                    continue;
                }
                boolean isolated = true;
                for (LivingEntity o : around) {
                    if (o != e && EcoSpecies.sameKind(idOf(o), other) && o.distanceTo(e) < 6) {
                        isolated = false;
                        break;
                    }
                }
                seen.add(new Seen(id, Seen.Kind.PREY, other, d, e.isBaby(), 0, this.strengthOf(e), false, -1, isolated, doing, doingTarget, 0, false));
            } else {
                continue;
            }
            this.seenEntities.put(id, e);
        }
        // 攻撃してきた相手：最後に攻撃してきた相手と、今こちらに立ち向かっている相手
        LivingEntity last = this.mob.getLastHurtByMob();
        if (this.recentlyHurtBy(this.mob, last) && !EcoSpecies.sameKind(idOf(last), me)) {
            this.addAttacker(seen, last);
        }
        for (LivingEntity e : around) {
            if (e instanceof PathfinderMob pm && e != last) {
                EcoGoal g = ACTIVE.get(pm);
                if (g != null && (g.action() == Action.DEFEND || g.action() == Action.FIGHT)
                        && g.mind.current().target() == this.mob.getId() && e.distanceTo(this.mob) < 5) {
                    this.addAttacker(seen, e);
                }
            }
        }
        this.nearMate = near;
        // 元の標的選び（ヤマアラシ→クリーパー、ワニ→ゾンビ・プレイヤーなど）が決めた、食べないが襲う相手
        LivingEntity foe = this.mob.getTarget();
        if (foe != null && foe.isAlive() && foe != last && !EcoSpecies.sameKind(idOf(foe), me)
                && (foe instanceof Player || (EcoSpecies.get(idOf(foe)) == null && !this.species.eats(idOf(foe), foe.isBaby())))) {
            seen.add(new Seen(foe.getId(), Seen.Kind.FOE, idOf(foe), this.mob.distanceTo(foe), foe.isBaby(), 0, this.strengthOf(foe),
                    false, -1, false, null, -1, 0, false));
            this.seenEntities.put(foe.getId(), foe);
        }
        if (this.skill != null) {
            seen.add(Seen.skill(((EcoSkill) this.skill).isMeal()));
        }

        double groupD = Perception.NONE;
        this.groupCenter = null;
        if (mates > 0) {
            this.groupCenter = new Vec3(cx / mates, cy / mates, cz / mates);
            groupD = this.mob.position().distanceTo(this.groupCenter);
        }
        if (this.species.grazer()) {
            if (this.food == null || !this.isFood(level, this.food)) {
                this.food = null;
                if (this.mob.tickCount >= this.nextFoodSearch) {
                    this.food = this.findFood(level);
                    this.nextFoodSearch = this.mob.tickCount + (this.food == null && this.species.traits().forage() != Forage.GRASS ? 60 : 0);
                }
            }
            if (this.food != null) {
                seen.add(Seen.plant(Math.sqrt(this.food.distToCenterSqr(this.mob.position())), contested));
            }
        }
        if (this.species.traits().bathes() || this.species.traits().ambushes()) {
            if (this.water != null && !isBath(level, this.water)) {
                this.water = null;
            }
            if (this.water == null && this.mob.tickCount >= this.nextWaterSearch) {
                this.nextWaterSearch = this.mob.tickCount + 100;
                this.water = this.findWater(level);
            }
            if (this.water != null) {
                double d = Math.sqrt(this.water.distToCenterSqr(this.mob.position()));
                if (d < 32) {
                    seen.add(Seen.water(d));
                } else {
                    this.water = null; // 遠くへ来たので、近くで探し直す
                }
            }
        }
        return new Perception(this.mob.getId(), seen, day, groupD, this.healthFrac(this.mob), this.preyAround, this.rivalsAround);
    }

    private void addAttacker(List<Seen> seen, LivingEntity e) {
        seen.add(new Seen(e.getId(), Seen.Kind.ATTACKER, idOf(e), this.mob.distanceTo(e), e.isBaby(), 0, this.strengthOf(e),
                false, -1, false, null, -1, 0, false));
        this.seenEntities.put(e.getId(), e);
    }

    private static boolean isGrass(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS);
    }

    /** この種の食べ物か（草なら草、蜜なら花 など） */
    private boolean isFood(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return switch (this.species.traits().forage()) {
            case GRASS -> isGrass(state);
            case GROUND -> isSoil(level, pos, state);
            case NECTAR -> state.is(BlockTags.FLOWERS);
            case LEAVES -> state.getBlock() instanceof LeavesBlock || isSoil(level, pos, state);
            case BARK -> state.is(BlockTags.LOGS) || isSoil(level, pos, state);
            case WATER -> level.getFluidState(pos).is(FluidTags.WATER);
        };
    }

    /** 種や虫をついばめる地面 */
    private static boolean isSoil(ServerLevel level, BlockPos pos, BlockState state) {
        return (state.is(BlockTags.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(BlockTags.SAND))
                && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty() && level.getFluidState(pos.above()).isEmpty();
    }

    @Nullable
    private BlockPos findFood(ServerLevel level) {
        Forage forage = this.species.traits().forage();
        BlockPos base = this.mob.blockPosition();
        switch (forage) {
            case GRASS -> {
                return this.findGrass(level);
            }
            case WATER -> {
                // 近すぎない所を選んで、食べながら泳ぎ回る
                for (int i = 0; i < 24 && this.mob.isInWater(); i++) {
                    BlockPos pos = base.offset(this.random.nextInt(13) - 6, this.random.nextInt(7) - 4, this.random.nextInt(13) - 6);
                    if (this.isWater(pos) && this.isWater(pos.above()) && pos.distSqr(base) > 6) {
                        return pos;
                    }
                }
                return null;
            }
            case NECTAR, LEAVES, BARK -> {
                // 地面の動物は、口の届く高さの葉だけ
                double reach = this.flight != null ? 64 : this.mob.getBbHeight() + 1.5;
                BlockPos found = EcoFlight.closest(base, 9, this.flight != null ? 7 : (int) Math.ceil(reach), p -> {
                    BlockState s = level.getBlockState(p);
                    boolean ok = switch (forage) {
                        case NECTAR -> s.is(BlockTags.FLOWERS);
                        case LEAVES -> s.getBlock() instanceof LeavesBlock;
                        default -> s.is(BlockTags.LOGS);
                    };
                    return ok && p.getY() - this.mob.getY() < reach && this.random.nextInt(4) == 0 && isOpen(level, p);
                });
                if (found != null || forage == Forage.NECTAR || (this.flight != null && this.flight.flutters())) {
                    return found;
                }
            }
            default -> { }
        }
        // 地面をつつく
        BlockPos best = null;
        for (int i = 0; i < 12; i++) {
            BlockPos pos = base.offset(this.random.nextInt(17) - 8, 0, this.random.nextInt(17) - 8);
            pos = this.flight != null ? level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos).below()
                    : pos.above(this.random.nextInt(4) - 2);
            if (level.isLoaded(pos) && Math.abs(pos.getY() - base.getY()) < 16 && isSoil(level, pos, level.getBlockState(pos))
                    && (best == null || pos.distSqr(base) < best.distSqr(base)) && pos.distSqr(base) > 3) {
                best = pos;
            }
        }
        return best;
    }

    /** まわりのどこかが空いていて、口が届くか */
    private static boolean isOpen(ServerLevel level, BlockPos pos) {
        for (Direction d : Direction.values()) {
            if (level.getBlockState(pos.relative(d)).isAir()) {
                return true;
            }
        }
        return false;
    }

    /** 近くの草を、ランダムに 24 か所見て探す（全部は調べない） */
    @Nullable
    private BlockPos findGrass(ServerLevel level) {
        BlockPos base = this.mob.blockPosition();
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < 24; i++) {
            BlockPos pos = base.offset(this.random.nextInt(17) - 8, this.random.nextInt(4) - 2, this.random.nextInt(17) - 8);
            BlockState state = level.getBlockState(pos);
            boolean ok = state.is(Blocks.GRASS_BLOCK) ? level.getBlockState(pos.above()).isAir() : (state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS));
            if (ok) {
                double d = pos.distSqr(base);
                if (d < bestD) {
                    bestD = d;
                    best = pos.immutable();
                }
            }
        }
        return best;
    }

    private static boolean isBath(ServerLevel level, BlockPos pos) {
        return level.getFluidState(pos).is(FluidTags.WATER) && level.getBlockState(pos.above()).isAir();
    }

    /** 近くの水面を、ランダムに 48 か所見て探す */
    @Nullable
    private BlockPos findWater(ServerLevel level) {
        BlockPos base = this.mob.blockPosition();
        BlockPos best = null;
        for (int i = 0; i < 48; i++) {
            int x = base.getX() + this.random.nextInt(33) - 16, z = base.getZ() + this.random.nextInt(33) - 16;
            for (int y = base.getY() + 1; y >= base.getY() - 4; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (level.isLoaded(pos) && isBath(level, pos)) {
                    if (best == null || pos.distSqr(base) < best.distSqr(base)) {
                        best = pos;
                    }
                    break;
                }
            }
        }
        return best;
    }

    // ---- 行動を動かす ----

    @Nullable
    private LivingEntity target() {
        LivingEntity t = this.seenEntities.get(this.mind.current().target());
        return t != null && t.isAlive() ? t : null;
    }

    private void moveNear(Entity e, double speed) {
        if (this.mob.getNavigation().isDone() || this.mob.tickCount % 10 == 0) {
            this.mob.getNavigation().moveTo(e, speed);
        }
    }

    private void act() {
        Action action = this.mind.current().action();
        LivingEntity t = this.target();
        if (!this.mind.leaving()) {
            this.leftFrom = null;
        }
        if (action != Action.REST && action != Action.GRAZE && this.mob instanceof AbstractHorse horse && horse.isEating()) {
            horse.setEating(false); // 馬の仲間は、草を食べるしぐさの間は動けない
        }
        boolean aquatic = this.species.traits().aquatic();
        if (this.flight != null && this.flight.airborne() && (action == Action.WATCH || action == Action.BRACE
                || (action == Action.WANDER && !this.flight.flutters()))) {
            this.flight.perch(); // 空では立ち止まれないので、とまってから
            return;
        }
        switch (action) {
            case REST -> this.rest();
            case FLY -> this.flight.fly(this.flyingMate());
            case PERCH -> this.flight.perch();
            case WANDER -> {
                if (this.flight != null && this.flight.flutters()) {
                    this.flight.fly(null);
                } else if (this.flight != null) {
                    if (this.mob.getNavigation().isDone() && this.random.nextInt(40) == 0) {
                        Vec3 v = DefaultRandomPos.getPos(this.mob, (int) Math.min(8, this.species.traits().walkRange() + 1), 2);
                        if (v != null) {
                            this.mob.getNavigation().moveTo(v.x, v.y, v.z, 1.0);
                        }
                    }
                } else if (aquatic) {
                    if (this.mob.getNavigation().isDone() && this.random.nextInt(15) == 0) {
                        Vec3 v = this.toBottom(BehaviorUtils.getRandomSwimmablePos(this.mob, 10, 5));
                        if (v != null) {
                            this.mob.getNavigation().moveTo(v.x, v.y, v.z, 1.0);
                        }
                    }
                } else if (this.mob.getNavigation().isDone() && this.random.nextInt(40) == 0) {
                    Vec3 v = this.species.traits().dives() && this.mob.isInWater() && this.random.nextInt(5) != 0
                            ? this.findAir(10) : this.mob instanceof EcoSwimmer && this.mob.isInWater() && this.random.nextInt(4) != 0
                            ? BehaviorUtils.getRandomSwimmablePos(this.mob, 10, 2) : DefaultRandomPos.getPos(this.mob, 10, 4);
                    if (v != null) {
                        this.mob.getNavigation().moveTo(v.x, v.y, v.z, 1.0);
                    }
                }
            }
            case FLEE -> {
                if (t != null) {
                    this.threatPos = t.position();
                }
                if (this.threatPos == null) {
                    return;
                }
                if (this.flight != null) {
                    this.flight.flee(this.threatPos, this.mind.baby() ? BABY_FLEE_SPEED : FLEE_SPEED);
                    return;
                }
                // 着いたら、または 1 秒ごとに、相手の今の場所から離れる先を選び直す
                if (this.fleeTo == null || this.mob.getNavigation().isDone() || this.mob.tickCount % 20 == 0) {
                    this.fleeTo = aquatic ? this.swimAway(this.threatPos) : DefaultRandomPos.getPosAway(this.mob, 16, 6, this.threatPos);
                    if (this.fleeTo != null) {
                        this.mob.getNavigation().moveTo(this.fleeTo.x, this.fleeTo.y, this.fleeTo.z, this.mind.baby() ? BABY_FLEE_SPEED : FLEE_SPEED);
                    }
                }
            }
            case WATCH -> {
                if (t != null) {
                    this.threatPos = t.position();
                }
                this.mob.getNavigation().stop();
                if (this.threatPos != null) {
                    this.mob.getLookControl().setLookAt(this.threatPos.x, this.threatPos.y + 0.5, this.threatPos.z);
                }
            }
            case FOLLOW -> {
                if (this.mind.current().target() == Advert.CENTER) {
                    if (this.groupCenter != null && (this.mob.getNavigation().isDone() || this.mob.tickCount % 20 == 0)) {
                        this.mob.getNavigation().moveTo(this.groupCenter.x, this.groupCenter.y, this.groupCenter.z, 1.1);
                    }
                } else if (t != null) {
                    if (this.mob.distanceTo(t) > 2.5) {
                        this.moveNear(t, this.mind.baby() ? 1.2 : 1.05);
                    } else {
                        this.mob.getNavigation().stop();
                    }
                }
            }
            case GROOM -> {
                if (t == null) {
                    return;
                }
                if (this.mob.distanceTo(t) > 2.0) {
                    this.moveNear(t, 0.9);
                } else {
                    this.mob.getNavigation().stop();
                    this.mob.getLookControl().setLookAt(t, 30.0F, 30.0F);
                }
            }
            case TEMPTED -> {
                if (t == null) {
                    return;
                }
                this.mob.getLookControl().setLookAt(t, 30.0F, 30.0F);
                if (this.mob.distanceTo(t) > 2.5) {
                    this.moveNear(t, 1.1);
                } else {
                    this.mob.getNavigation().stop();
                }
            }
            case GRAZE -> this.graze();
            case HUNT -> this.hunt(t);
            case COURT -> this.court(t);
            case SKILL -> this.runSkill();
            case DIVE -> this.dive();
            case BREATHE -> this.breathe();
            case BATHE, LURK -> {
                if (this.water == null || this.mob.isInWater()) {
                    this.mob.getNavigation().stop();
                } else if (this.mob.getNavigation().isDone() || this.mob.tickCount % 40 == 0) {
                    this.mob.getNavigation().moveTo(this.water.getX() + 0.5, this.water.getY(), this.water.getZ() + 0.5, 1.0);
                }
            }
            case BRACE -> {
                this.mob.getNavigation().stop();
                if (t != null) {
                    this.threatPos = t.position();
                }
                if (this.threatPos != null) {
                    // 針のある背中を相手に向ける
                    Vec3 away = this.mob.position().subtract(this.threatPos);
                    float yaw = (float) (Math.atan2(away.z, away.x) * 180 / Math.PI) - 90;
                    this.mob.setYRot(yaw);
                    this.mob.setYBodyRot(yaw);
                    this.mob.setYHeadRot(yaw);
                }
            }
            case MIGRATE -> this.migrate();
            case CHALLENGE -> this.challenge(t);
            case DEFEND, FIGHT -> this.fight(t);
        }
    }

    /** 近くで飛び回っている仲間（いっしょに飛ぶ） */
    @Nullable
    private PathfinderMob flyingMate() {
        if (this.species.group() == Species.GroupStyle.SOLITARY) {
            return null;
        }
        for (LivingEntity e : this.seenEntities.values()) {
            EcoGoal g = e instanceof PathfinderMob pm ? ACTIVE.get(pm) : null;
            if (g != null && g.action() == Action.FLY && EcoSpecies.sameKind(g.species.id(), this.species.id())) {
                return g.mob;
            }
        }
        return null;
    }

    /** 魚が、怖い相手から離れる先 */
    @Nullable
    private Vec3 swimAway(Vec3 from) {
        Vec3 best = null;
        BlockPos base = this.mob.blockPosition();
        for (int i = 0; i < 16; i++) {
            BlockPos pos = base.offset(this.random.nextInt(21) - 10, this.random.nextInt(9) - 4, this.random.nextInt(21) - 10);
            Vec3 v = Vec3.atBottomCenterOf(pos);
            if (this.isWater(pos) && (best == null || v.distanceToSqr(from) > best.distanceToSqr(from))) {
                best = v;
            }
        }
        return best;
    }

    // ---- 潜る ----

    /** 水の中の、深い所をめざして泳ぐ。着いたら次の場所へ */
    private void dive() {
        if (!this.mob.getNavigation().isDone()) {
            return;
        }
        BlockPos base = this.mob.blockPosition();
        BlockPos best = null;
        int bestY = Integer.MAX_VALUE;
        for (int i = 0; i < 16; i++) {
            BlockPos pos = base.offset(this.random.nextInt(21) - 10, this.random.nextInt(14) - 11, this.random.nextInt(21) - 10);
            int y = pos.getY() + this.random.nextInt(5); // いつも一番深い所にならないように
            if (this.lastAir != null && pos.distToCenterSqr(this.lastAir.x, pos.getY() + 0.5, this.lastAir.z) > 12 * 12 && this.surfaceAbove(pos) == null) {
                continue; // 上がふさがった所では、息のできる場所から離れすぎない
            }
            if (y < bestY && this.isWater(pos) && this.isWater(pos.above()) && this.isWater(pos.above(2))) {
                best = pos;
                bestY = y;
            }
        }
        if (best == null || !this.mob.getNavigation().moveTo(best.getX() + 0.5, best.getY(), best.getZ() + 0.5, 1.1)) {
            if (this.random.nextInt(20) == 0) {
                this.mind.finish(); // 潜れるほど深くない
                this.mind.needs().add(Motive.CURIOSITY, -0.3);
            }
        }
    }

    /** 休む。潜る動物は、岸が近ければ上がって休み、無ければ水面に浮いて休む */
    private void rest() {
        if (this.flight != null) {
            this.flight.roost();
            return;
        }
        if (!this.species.traits().dives() || !this.mob.isInWater()) {
            this.mob.getNavigation().stop();
            return;
        }
        if (!this.mob.getNavigation().isDone() || this.mob.tickCount < this.nextShore) {
            return;
        }
        this.nextShore = this.mob.tickCount + 40;
        BlockPos base = this.mob.blockPosition();
        for (int i = 0; i < 32; i++) {
            BlockPos pos = base.offset(this.random.nextInt(25) - 12, this.random.nextInt(4) - 1, this.random.nextInt(25) - 12);
            if (this.mob.level().isLoaded(pos) && this.mob.level().getBlockState(pos).isAir()
                    && this.mob.level().getBlockState(pos.below()).isFaceSturdy(this.mob.level(), pos.below(), Direction.UP)) {
                this.mob.getNavigation().moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 1.0);
                return;
            }
        }
    }

    /** 海底を歩く動物（地上の道探しを使う水の動物）なら、行き先を真下の水の底に下ろす */
    @Nullable
    private Vec3 toBottom(@Nullable Vec3 v) {
        if (v == null || !(this.mob.getNavigation() instanceof GroundPathNavigation)) {
            return v;
        }
        BlockPos pos = BlockPos.containing(v);
        for (int i = 0; i < 24 && this.isWater(pos.below()); i++) {
            pos = pos.below();
        }
        return Vec3.atBottomCenterOf(pos);
    }

    private boolean isWater(BlockPos pos) {
        return this.mob.level().isLoaded(pos) && this.mob.level().getFluidState(pos).is(FluidTags.WATER);
    }

    /** まっすぐ上が空いていれば浮き上がり、ふさがっていれば（洞窟・氷の下）、空気のある水面まで泳ぐ */
    private void breathe() {
        if (!this.mob.isEyeInFluid(FluidTags.WATER)) {
            this.mob.getNavigation().stop();
            return;
        }
        if (this.surfaceAbove(this.mob.blockPosition()) != null) {
            this.mob.getNavigation().stop();
            Vec3 v = this.mob.getDeltaMovement();
            // 穴の縁に体が引っかからないように、上の空いた列の真ん中へ寄せる
            Vec3 mid = Vec3.atBottomCenterOf(this.mob.blockPosition()).subtract(this.mob.position());
            this.mob.setDeltaMovement(v.x * 0.5 + mid.x * 0.15, Math.min(0.35, v.y + 0.05), v.z * 0.5 + mid.z * 0.15);
        } else if (this.mob.getNavigation().isDone() || this.mob.tickCount % 40 == 0) {
            Vec3 air = this.findAir(16);
            if (this.lastAir != null && (air == null || this.mob.position().distanceToSqr(this.lastAir) < this.mob.position().distanceToSqr(air))) {
                air = this.lastAir;
            }
            if (air != null) {
                // 道を探せるのは 16 ブロックくらいまでなので、遠ければ 8 ブロックずつ近づく
                Vec3 way = air.subtract(this.mob.position());
                if (way.length() > 10 || !this.mob.getNavigation().moveTo(air.x, air.y, air.z, 1.4)) {
                    Vec3 step = this.mob.position().add(way.normalize().scale(Math.min(8, way.length())));
                    this.mob.getNavigation().moveTo(step.x, Math.min(step.y, this.mob.getY()), step.z, 1.4);
                }
            }
        }
    }

    /** 真上の水面（一番上の水のブロック）。途中がふさがっていれば null */
    @Nullable
    private BlockPos surfaceAbove(BlockPos from) {
        return BankClimb.surfaceAbove(this.mob.level(), from);
    }

    /** 今いる高さの水の、真上が空いている所を探して、その水面を返す */
    @Nullable
    private Vec3 findAir(int range) {
        BlockPos base = this.mob.blockPosition();
        for (int i = 0; i < 24; i++) {
            BlockPos top = this.surfaceAbove(base.offset(this.random.nextInt(2 * range + 1) - range, 0, this.random.nextInt(2 * range + 1) - range));
            if (top != null) {
                return Vec3.atBottomCenterOf(top);
            }
        }
        return null;
    }

    /** 潜る・狩りのとき以外は、顔を出して水面に浮く。泳いでいる間は、進む方を向く（見た目の体の傾きになる） */
    private void swim() {
        Action a = this.mind.current().action();
        Vec3 v = this.mob.getDeltaMovement();
        if (a != Action.DIVE && a != Action.HUNT && a != Action.FIGHT && a != Action.BREATHE) {
            if (this.mob.isEyeInFluid(FluidTags.WATER)) {
                v = v.add(0, 0.015, 0);
            } else if (this.mob.getFluidHeight(FluidTags.WATER) < this.mob.getEyeHeight() - 0.08) {
                v = v.add(0, -0.012, 0);
            } else {
                v = v.multiply(1, 0.6, 1);
            }
            this.mob.setDeltaMovement(v);
        }
        if (a != Action.HUNT && a != Action.FIGHT && this.mob.isEyeInFluid(FluidTags.WATER) && v.lengthSqr() > 0.0025) {
            Vec3 to = this.mob.getEyePosition().add(v.normalize().scale(6));
            this.mob.getLookControl().setLookAt(to.x, to.y, to.z);
        }
    }

    /** 追いつかれそうになった魚の群れは、ぱっと散る */
    private void spook(LivingEntity target) {
        if (this.spookCooldown > 0 || !target.isInWater() || this.mob.distanceTo(target) > 3) {
            return;
        }
        this.spookCooldown = 25 + this.random.nextInt(20);
        for (LivingEntity fish : this.mob.level().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(3),
                e -> e.isInWater() && this.species.eats(idOf(e), e.isBaby()))) {
            Vec3 away = fish.position().subtract(this.mob.position());
            if (away.lengthSqr() > 1.0E-4) {
                away = away.normalize().add(this.random.nextDouble() - 0.5, (this.random.nextDouble() - 0.5) * 0.8, this.random.nextDouble() - 0.5).normalize();
                fish.setDeltaMovement(fish.getDeltaMovement().add(away.scale(0.35 + 0.15 * this.random.nextDouble())));
                fish.needsSync = true;
            }
        }
    }

    private void graze() {
        if (this.food == null) {
            return;
        }
        ServerLevel level = (ServerLevel) this.mob.level();
        double up = Math.max(0, this.food.getY() - this.mob.getY());
        // 葉は、首をのばした高さまで届く
        double d2 = this.species.traits().forage() == Forage.LEAVES && up <= this.mob.getBbHeight() + 1.5
                ? this.food.distToCenterSqr(this.mob.getX(), this.food.getY() + 0.5, this.mob.getZ()) : this.food.distToCenterSqr(this.mob.position());
        double reach = 2.5 + Math.max(0, this.mob.getBbWidth() - 1);
        if (this.flight != null) {
            if (!this.flight.reachFood(this.food)) {
                return;
            }
        } else if (d2 > reach * reach) {
            if (this.mob.getNavigation().isDone() || this.mob.tickCount % 20 == 0) {
                double y = this.species.traits().aquatic() ? this.toBottom(Vec3.atBottomCenterOf(this.food)).y : up > 1 ? this.mob.getY() : this.food.getY() + 1;
                if (!this.mob.getNavigation().moveTo(this.food.getX() + 0.5, y, this.food.getZ() + 0.5, 1.0) && this.random.nextInt(3) == 0) {
                    this.food = null; // 行けない所だった
                }
            }
            return;
        }
        this.mob.getNavigation().stop();
        this.mob.getLookControl().setLookAt(this.food.getX() + 0.5, this.food.getY() + 0.5, this.food.getZ() + 0.5);
        if (this.mob.tickCount % 20 != 0) {
            return; // 1 秒に 1 口
        }
        BlockState state = level.getBlockState(this.food);
        if (!this.isFood(level, this.food)) {
            this.food = null;
            return;
        }
        if (this.species.traits().forage() != Forage.GRASS) {
            if (this.species.traits().forage() != Forage.WATER) {
                level.levelEvent(2001, this.food, Block.getId(state)); // ついばむしぐさ。ブロックは変わらない
            }
        } else if (NeoForge.EVENT_BUS.post(new EntityMobGriefingEvent(level, this.mob)).canGrief()) {
            level.levelEvent(2001, this.food, Block.getId(state));
            level.setBlock(this.food, state.is(Blocks.GRASS_BLOCK) ? Blocks.DIRT.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
        }
        this.mind.needs().eat(EcoSpecies.GRAZE_MEAL);
        this.food = null;
    }

    /** 近づいて 1 秒に 1 回たたく。攻撃力の無い動物は体当たり（押すだけ）。相手が倒れたら true */
    private boolean strike(LivingEntity target, double speed) {
        if (this.mob instanceof TongueHunter tongue && this.species.eats(idOf(target), target.isBaby())) {
            return this.tongueStrike(tongue, target, speed);
        }
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        this.pose(this.mob.distanceTo(target) < 3);
        if (this.flight != null && this.attackCooldown > 6 && !target.isInWater()) {
            this.flight.chase(target, speed, this.attackCooldown);
            return false;
        }
        if (!this.canReach(target)) {
            this.leap(target);
            if (this.flight == null) {
                this.moveNear(target, speed);
            } else if (target.isInWater() && this.species.traits().plunges()) {
                if (!this.flight.plunge(target)) {
                    this.flight.endPlunge();
                    this.mind.finish();
                }
            } else {
                this.flight.chase(target, speed, 0);
            }
            return false;
        }
        if (this.attackCooldown > 0) {
            return false;
        }
        this.attackCooldown = 20;
        if (this.mob.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            float before = target.getHealth();
            this.mob.doHurtTarget((ServerLevel) this.mob.level(), target);
            if (target.isAlive() && target.getHealth() >= before && this.species.eats(idOf(target), target.isBaby())) {
                // もとの攻撃の相手が限られている鳥（ミズナギドリはモンスターだけ）でも、獲物はとれる
                target.hurtServer((ServerLevel) this.mob.level(), this.mob.damageSources().mobAttack(this.mob), (float) this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE));
            }
        } else if (this.species.eats(idOf(target), target.isBaby())) {
            target.hurtServer((ServerLevel) this.mob.level(), this.mob.damageSources().mobAttack(this.mob), 1.0F); // 攻撃力の無い動物（カメレオン）
        } else {
            this.shove(target, 0.4);
        }
        this.prick(target);
        return !target.isAlive() || target.isDeadOrDying();
    }

    /**
     * 舌で捕まえる（カメレオン）。近くまでは普通に寄り、6 ブロックより近ければゆっくり忍び寄る。
     * 舌の届く距離で、見通しがあれば、止まって舌を伸ばし、獲物を捕まえる（一度で捕まる）。捕まえたら true
     */
    private boolean tongueStrike(TongueHunter tongue, LivingEntity target, double speed) {
        this.mob.getLookControl().setLookAt(target, 10.0F, 10.0F); // 首はゆっくり向ける
        double dist = this.mob.getEyePosition().distanceTo(target.getBoundingBox().getCenter());
        if (dist > tongue.tongueReach() || !this.mob.hasLineOfSight(target)) {
            this.moveNear(target, dist < 6 ? STALK_SPEED : speed);
            return false;
        }
        this.mob.getNavigation().stop();
        if (this.attackCooldown > 0) {
            return false;
        }
        this.attackCooldown = 20;
        tongue.shootTongue(dist);
        target.hurtServer((ServerLevel) this.mob.level(), this.mob.damageSources().mobAttack(this.mob), target.getHealth() + 1);
        return !target.isAlive() || target.isDeadOrDying();
    }

    /** たたける距離か。体の大きい動物は、移動が少し手前で終わるので、その分だけ口が届く */
    private boolean canReach(LivingEntity target) {
        return this.mob.isWithinMeleeAttackRange(target) || (this.mob.getBbWidth() > 1
                && this.mob.getBoundingBox().inflate(1.3, 0.6, 1.3).intersects(target.getBoundingBox()) && this.mob.hasLineOfSight(target));
    }

    /** 水の中から、近くの獲物へ飛びかかる */
    private void leap(LivingEntity target) {
        double d = this.mob.distanceTo(target);
        if (!this.species.traits().ambushes() || !this.mob.isInWater() || this.leapCooldown > 0 || d > 5 || !this.mob.hasLineOfSight(target)) {
            return;
        }
        this.leapCooldown = 60;
        Vec3 dir = target.position().subtract(this.mob.position()).multiply(1, 0, 1);
        if (dir.lengthSqr() > 1.0E-4) {
            dir = dir.normalize().scale(0.1 + 0.12 * d);
            this.mob.setDeltaMovement(dir.x, 0.4, dir.z);
            ((ServerLevel) this.mob.level()).sendParticles(ParticleTypes.SPLASH, this.mob.getX(), this.mob.getY() + 0.5, this.mob.getZ(), 30, 0.6, 0.2, 0.6, 0.1);
            this.mob.playSound(SoundEvents.GENERIC_SPLASH, 0.8F, 0.8F);
        }
    }

    /** 針のある動物をたたくと、たたいた方が痛い目を見て、その種を避けるようになる */
    private void prick(LivingEntity target) {
        Species s = EcoSpecies.get(idOf(target));
        if (s == null || s.traits().spines() <= 0 || target.isBaby() || !(target instanceof PathfinderMob pm) || ACTIVE.get(pm) == null) {
            return;
        }
        float damage = (float) (s.traits().spines() * this.species.traits().skin());
        this.mob.hurtServer((ServerLevel) this.mob.level(), this.mob.damageSources().thorns(target), damage);
        this.mind.pain(s.id());
    }

    private void shove(LivingEntity target, double power) {
        Vec3 dir = target.position().subtract(this.mob.position()).multiply(1, 0, 1);
        if (dir.lengthSqr() > 1.0E-4) {
            dir = dir.normalize().scale(power);
            target.push(dir.x, 0.2, dir.z);
        }
    }

    private void hunt(@Nullable LivingEntity target) {
        if (target == null) {
            this.mind.finish();
            return;
        }
        if (this.species.traits().dives() || this.species.traits().aquatic()) {
            this.spook(target);
        }
        if (this.strike(target, HUNT_SPEED)) {
            Species s = EcoSpecies.get(idOf(target));
            double meal = (s != null ? s.mealValue() : 0.3) * (target.isBaby() ? EcoSpecies.BABY_MEAL : 1.0);
            meal *= Math.max(1, 0.5 / this.species.mealValue()); // 体の小さい動物は、小さな獲物でも満たされる
            this.mind.needs().eat(meal);
            if (this.flight != null && this.species.traits().plunges()) {
                this.flight.endPlunge();
            }
            if (this.species.group() == Species.GroupStyle.PACK) {
                this.shareMeal(target, meal);
            }
            this.mind.finish();
        }
    }

    /** 立ち向かう・やり返す。相手が倒れるか見えなくなったら終わり */
    private void fight(@Nullable LivingEntity target) {
        if (target == null || this.strike(target, 1.4)) {
            this.mind.finish();
        }
    }

    /** 子は、そばにいる親から食べ物をもらう（親はその分だけ腹が減る。親が弱っていればもらえない） */
    private void feedFrom(EcoGoal parent) {
        if (this.mind.needs().hunger() > 0.3 && !parent.mind.needs().isWeak()) {
            this.mind.needs().eat(0.02);
            parent.mind.needs().add(Motive.HUNGER, 0.006);
        }
    }

    /** 今の土地から離れていく。十分離れて、近くにプレイヤーがいなければ、遠くの土地へ行ったことにする */
    private void migrate() {
        if (this.leftFrom == null) {
            this.leftFrom = this.mob.position();
        }
        if (this.flight != null) {
            this.flight.leave(this.leftFrom); // 飛ぶ動物は飛んで行く（歩く行き先では動けない）
        } else if (this.mob.getNavigation().isDone() || this.mob.tickCount % 100 == 0) {
            Vec3 to = this.species.traits().aquatic() ? this.toBottom(this.swimAway(this.leftFrom)) : DefaultRandomPos.getPosAway(this.mob, 16, 6, this.leftFrom);
            if (to != null) {
                this.mob.getNavigation().moveTo(to.x, to.y, to.z, 1.1);
            }
        }
        if (this.mob.tickCount % 20 != 0 || this.mob.position().distanceTo(this.leftFrom) < LEAVE_DISTANCE
                || this.mob.isLeashed() || this.mob.isPassenger() || this.mob.isVehicle()) {
            return;
        }
        ServerLevel level = (ServerLevel) this.mob.level();
        if (level.getNearestPlayer(this.mob, UNSEEN_DISTANCE) != null) {
            return;
        }
        // 近くにいる自分の子も連れて行く
        for (PathfinderMob child : level.getEntitiesOfClass(PathfinderMob.class, this.mob.getBoundingBox().inflate(24),
                c -> c.isBaby() && isParent(this.mob, c))) {
            child.discard();
        }
        EcoLand.of(level).left(level, this.mob, this.leftFrom);
        LOGGER.debug("{} が {} から旅立った", this.species.id(), this.leftFrom);
        this.mob.discard();
    }

    /** 相手のそばで 3 秒寄り添うと、子が生まれる */
    private void court(@Nullable LivingEntity target) {
        EcoGoal other = target instanceof PathfinderMob pm ? ACTIVE.get(pm) : null;
        if (other == null || !other.mind.readyToMate()) {
            this.mind.finish();
            return;
        }
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (this.mob.distanceTo(target) > 2.5) {
            this.moveNear(target, 1.0);
            return;
        }
        this.mob.getNavigation().stop();
        ServerLevel level = (ServerLevel) this.mob.level();
        if (this.courtTicks++ % 15 == 0) {
            level.sendParticles(ParticleTypes.HEART, this.mob.getX(), this.mob.getY() + this.mob.getBbHeight() + 0.2, this.mob.getZ(), 1, 0.2, 0.1, 0.2, 0.0);
        }
        if (this.courtTicks >= 60) {
            this.courtTicks = 0;
            this.giveBirth(level, other);
            this.mind.mated();
            other.mind.mated();
        }
    }

    private void giveBirth(ServerLevel level, EcoGoal other) {
        if (!(this.mob instanceof Animal me) || !(other.mob instanceof Animal partner)) {
            // 子の姿が無い動物（サカバンバスピス・ベタ・カメレオン）は、同じ姿のまま 1 匹増える
            int here = level.getEntitiesOfClass(PathfinderMob.class, this.mob.getBoundingBox().inflate(CROWD_RADIUS),
                    m -> m.isAlive() && EcoSpecies.sameKind(idOf(m), this.species.id())).size();
            if (here < this.species.crowd() && this.mob.getType().create(level, EntitySpawnReason.BREEDING) instanceof PathfinderMob young) {
                young.snapTo(this.mob.getX(), this.mob.getY(), this.mob.getZ(), this.mob.getYRot(), 0.0F);
                young.addTag(TAG);
                young.addTag(PARENT_PREFIX + this.mob.getUUID());
                young.addTag(PARENT_PREFIX + other.mob.getUUID());
                level.addFreshEntity(young);
                EcoLand.of(level).born(level, young);
            }
            return;
        }
        if (me.isInLove() || partner.isInLove()) {
            me.spawnChildFromBreeding(level, partner); // エサをもらったときは、ふつうの繁殖（経験値・実績つき）
            return;
        }
        // 見える範囲の外も含めて数え、混んでいれば増えない
        int crowd = level.getEntitiesOfClass(PathfinderMob.class, me.getBoundingBox().inflate(CROWD_RADIUS),
                m -> m.isAlive() && EcoSpecies.sameKind(idOf(m), this.species.id())).size();
        if (crowd >= this.species.crowd()) {
            return;
        }
        AgeableMob child = me.getBreedOffspring(level, partner);
        if (child == null && me.getType().create(level, EntitySpawnReason.BREEDING) instanceof AgeableMob made) {
            child = made; // ヘビのように、エサでは増えない種
        }
        BabyEntitySpawnEvent event = new BabyEntitySpawnEvent(me, partner, child);
        me.setAge(PARENT_REST);
        partner.setAge(PARENT_REST);
        if (NeoForge.EVENT_BUS.post(event).isCanceled() || event.getChild() == null) {
            return;
        }
        child = event.getChild();
        child.setBaby(true);
        child.snapTo(me.getX(), me.getY(), me.getZ(), 0.0F, 0.0F);
        level.addFreshEntityWithPassengers(child);
        EcoLand.of(level).born(level, child);
    }

    /** 少し上の仲間に挑む。そばまで行ったら勝ち負けを決め、負けた方を押しのける */
    private void challenge(@Nullable LivingEntity target) {
        if (!(target instanceof PathfinderMob rival) || ACTIVE.get(rival) == null) {
            this.mind.finish();
            return;
        }
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (this.mob.distanceTo(target) > 2.0) {
            this.moveNear(target, 1.1);
            return;
        }
        EcoGoal other = ACTIVE.get(rival);
        boolean won = Mind.challenge(this.mind, this.healthFrac(this.mob), other.mind, this.healthFrac(rival), this.random);
        ServerLevel level = (ServerLevel) this.mob.level();
        Vec3 mid = this.mob.position().add(rival.position()).scale(0.5);
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER, mid.x, mid.y + 0.6, mid.z, 4, 0.4, 0.2, 0.4, 0.0);
        if (won) {
            other.shoveFrom(this.mob);
        } else {
            this.shoveFrom(rival);
        }
    }

    private void shoveFrom(LivingEntity winner) {
        Vec3 dir = this.mob.position().subtract(winner.position()).multiply(1, 0, 1);
        if (dir.lengthSqr() > 1.0E-4) {
            dir = dir.normalize().scale(0.5);
            this.mob.push(dir.x, 0.25, dir.z);
        }
        this.mind.finish();
    }

    /** 群れで狩った獲物を、同じ獲物を狩っていた近くの仲間も食べる（それぞれ 6 割）。近くの子にも分ける（ミーアキャットは群れで子に餌を運ぶ） */
    private void shareMeal(LivingEntity target, double meal) {
        for (Map.Entry<PathfinderMob, EcoGoal> e : ACTIVE.entrySet()) {
            EcoGoal g = e.getValue();
            if (g == this || g.species != this.species || e.getKey().distanceTo(this.mob) >= 12) {
                continue;
            }
            if (g.mind.baby()) {
                g.mind.needs().eat(meal * 0.6);
            } else if (g.action() == Action.HUNT && g.mind.current().target() == target.getId()) {
                g.mind.needs().eat(meal * 0.6);
                g.mind.finish();
            }
        }
    }

    /** 弱っているあいだは足を 3 割遅くする */
    private void setWeak(boolean weak) {
        AttributeInstance speed = this.mob.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        boolean has = speed.hasModifier(WEAK_ID);
        if (weak && !has) {
            speed.addTransientModifier(new AttributeModifier(WEAK_ID, -0.3, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else if (!weak && has) {
            speed.removeModifier(WEAK_ID);
        }
    }
}
