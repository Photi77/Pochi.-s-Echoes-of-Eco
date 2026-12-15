package net.pochi.pochimod.eco.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.random.RandomGenerator;

/**
 * 1 匹の頭の中。Minecraft に依存しない。
 *
 * <p>考え方（欲求と広告）：
 * <ol>
 *   <li>欲求（{@link Motive}）が時間でたまる。どれが一番切実かは、そのときどきで変わる</li>
 *   <li>周りのもの（草・獲物・天敵・仲間・襲われている子）と自分自身が「広告」を出す。
 *       広告の点は「その行動で満たせる欲求の切実さ × 満たせる量 × 性格 ÷ 距離」</li>
 *   <li>一番高い広告だけでなく、一番に近い広告の中から確率で選ぶ。同じ場面でも個体ごと・回ごとに動きが変わる</li>
 * </ol>
 * 群れは決まりではなく結果：社交性の高い個体が仲間の近くにいたがるのでまとまり、低い個体ははぐれる。
 * 順位（{@link #rank()}）は仲間の中での上下で、上位が先に食べ、下位は待つか挑む。
 * 子が襲われたときに守るか逃げるかは、親の愛情・血縁・大胆さと、怖さの比べ合いで個体ごとに決まる。
 */
public final class Mind {
    /** 今の行動を続けたい気持ち（ころころ変わらないように足す点） */
    /** 水に潜んでいる天敵は、この倍だけ遠くにいるように感じる */
    private static final double HIDDEN = 2.2;
    private static final double STICKINESS = 0.15;
    /** 一番の点のこの割合以上の広告から選ぶ */
    private static final double NEAR_BEST = 0.8;
    /** 子を守っている仲間 1 匹につき、加勢したい気持ちが上がる割合 */
    private static final double RALLY = 0.6;

    /** 水面で息を吸いきるまで（tick） */
    private static final double BREATHE_TICKS = 60;
    /** 息苦しさがこれを超えると、水面へ戻りたくなる */
    private static final double SHORT_OF_BREATH = 0.6;

    /** 羽の疲れがこれを超えると、とまりたくなる。これより減るまで、次は飛び立たない */
    private static final double TIRED_WINGS = 0.6, RESTED_WINGS = 0.3;

    private final Species species;
    private Personality personality;
    private final Needs needs = new Needs();
    private final RandomGenerator random;
    private boolean baby;
    private double rank;
    private Advert current;
    /** 最後に怖かった相手の id（見えなくなっても、怖さが残っている間は覚えている） */
    private int lastThreat = -1;
    /** 見張りの飽き。見ていると増え、飽きるとふだんの行動へ戻る */
    private double bored;
    /** 追いかける息。狩りで減り、切れるとあきらめて、戻るまで狩りに出ない */
    private double wind = 1;
    private boolean winded;
    /** 怖さが残っているだけで、今は危なくない */
    private boolean escaped;
    /** プレイヤーにエサをもらった（腹具合や数の上限に関係なく、相手を探す） */
    private boolean fed;
    /** この土地を見切りたい気持ち。獲物が足りず空腹だとたまり、1 になると旅立つ */
    private double restless;
    private boolean leaving;
    /** 痛い目を見た種と、その嫌さ（0〜1）。嫌な相手は狩らなくなる。10 日ほどで忘れる */
    private final Map<String, Double> dread = new TreeMap<>();
    private boolean inWater;
    /** 頭まで水の中にいるか */
    private boolean submerged;
    /** 足が地面に着いていないか（飛ぶ種だけ） */
    private boolean airborne;
    /** 獲物の足りなさ（0〜1）。最後に周りを見たときの値 */
    private double scarcity;
    private List<Advert> lastAdverts = List.of();

    public Mind(Species species, boolean baby, RandomGenerator random) {
        this.species = species;
        this.baby = baby;
        this.random = random;
        this.personality = species.temper().vary(random);
        this.rank = baby ? 0.05 * random.nextDouble() : 0.2 + 0.4 * random.nextDouble() + 0.3 * this.personality.aggression();
        this.needs.set(Motive.HUNGER, 0); // 生まれたとき（自然スポーンも）は満腹から（ユーザーの決定）
        this.needs.set(Motive.ENERGY, 0.3 * random.nextDouble());
        this.needs.set(Motive.SOCIAL, 0.2 * random.nextDouble());
        this.needs.set(Motive.CURIOSITY, 0.3 * random.nextDouble());
        this.needs.set(Motive.STATUS, 0.3 * random.nextDouble() * this.personality.aggression());
        this.needs.set(Motive.MATING, baby ? 0 : 0.5 * random.nextDouble());
        this.needs.set(Motive.FAMILY, this.personality.parental());
        this.current = new Advert(Action.WANDER, -1, 0);
    }

    /** 保存する中身を取り出す */
    public MindState save() {
        return new MindState(this.personality, this.rank, this.needs.hunger(), this.needs.get(Motive.ENERGY),
                this.needs.get(Motive.SOCIAL), this.needs.get(Motive.CURIOSITY), this.needs.get(Motive.STATUS),
                this.needs.get(Motive.MATING), new TreeMap<>(this.dread));
    }

    /** 保存してあった中身に戻す（読み込み直しても同じ個体のまま） */
    public void restore(MindState s) {
        this.personality = s.personality();
        this.rank = s.rank();
        this.needs.set(Motive.HUNGER, s.hunger());
        this.needs.set(Motive.ENERGY, s.energy());
        this.needs.set(Motive.SOCIAL, s.social());
        this.needs.set(Motive.CURIOSITY, s.curiosity());
        this.needs.set(Motive.STATUS, s.status());
        this.needs.set(Motive.MATING, s.mating());
        this.dread.clear();
        this.dread.putAll(s.dread());
        this.needs.set(Motive.FAMILY, this.personality.parental());
    }

    public Species species() { return this.species; }
    public Personality personality() { return this.personality; }
    public Needs needs() { return this.needs; }
    public double rank() { return this.rank; }
    public boolean baby() { return this.baby; }
    public Advert current() { return this.current; }
    public List<Advert> lastAdverts() { return this.lastAdverts; }

    public void setBaby(boolean baby) {
        if (this.baby && !baby) {
            this.rank = 0.2 + 0.3 * this.random.nextDouble(); // 大人になったら下のほうから
        }
        this.baby = baby;
    }

    public void setFed(boolean fed) {
        this.fed = fed && !this.baby;
        if (this.fed) {
            this.needs.set(Motive.MATING, 1);
        }
    }

    /** この土地を見切って旅に出ているか */
    public boolean leaving() { return this.leaving; }

    /** 子を作れる状態か：大人で、気持ちがたまり、腹が満ちていて、怖いものがない */
    public boolean readyToMate() {
        return !this.baby && this.needs.get(Motive.SAFETY) < 0.1
                && (this.fed || (this.needs.get(Motive.MATING) > 0.5 && this.needs.hunger() < 0.5));
    }

    /** 子が生まれた（または、混みすぎてあきらめた）。気持ちは最初からたまり直す */
    public void mated() {
        this.needs.set(Motive.MATING, 0);
        this.finish();
    }

    /** 今の強さ（体力の割合と、子かどうかで変わる） */
    public double strength(double healthFrac) {
        return this.species.strength() * Math.max(0.1, healthFrac) * (this.baby ? 0.3 : 1.0);
    }

    /** 今の行動を終わったことにする（次に考えるときに選び直す） */
    public void finish() {
        this.current = new Advert(Action.WANDER, -1, 0);
    }

    // ---- 欲求の変化 ----

    /**
     * ticks の間の欲求の変化。
     * @param nearMate 仲間が近くにいるか
     */
    public void update(int ticks, boolean day, boolean nearMate) {
        Action doing = this.current.action();
        Personality p = this.personality;
        this.needs.add(Motive.HUNGER, this.species.hungerPerTick() * ticks);
        double energy = doing == Action.REST ? -1.0 / 1200 : (this.species.isAwake(day) ? 1.0 / 5000 : 1.0 / 2500);
        this.needs.add(Motive.ENERGY, energy * ticks);
        // 仲間から離れると早くさみしくなる。近くにいるだけでは満たされず、一緒に過ごすと満たされる
        double social = doing == Action.GROOM && nearMate ? -1.0 / 200 : p.sociability() / (nearMate ? 3000 : 600);
        this.needs.add(Motive.SOCIAL, social * ticks);
        double curiosity = doing == Action.WANDER || doing == Action.DIVE || doing == Action.FLY ? -1.0 / 400 : 1.0 / 1500;
        this.needs.add(Motive.CURIOSITY, curiosity * ticks);
        if (!this.baby) {
            this.needs.add(Motive.STATUS, p.aggression() / 3000 * ticks);
            this.needs.add(Motive.MATING, this.species.breedPerTick() * ticks);
        }
        if (this.species.traits().bathes()) {
            this.needs.add(Motive.BATHING, (this.inWater ? -1.0 / 900 : 1.0 / 6000) * ticks);
        }
        if (this.species.traits().dives()) {
            this.needs.add(Motive.BREATH, (this.submerged ? 1.0 / (this.species.traits().breath() * 20) : -1.0 / BREATHE_TICKS) * ticks);
        }
        if (this.species.traits().flies()) {
            double full = this.species.traits().wings() * 20;
            this.needs.add(Motive.WINGS, (this.airborne ? 1.0 / full : -1.0 / Math.min(full, 600)) * ticks);
        }
        if (!this.dread.isEmpty()) {
            this.dread.replaceAll((id, v) -> v - ticks / 240000.0);
            this.dread.values().removeIf(v -> v <= 0);
        }
        // 怖さは、相手が見えなくなってもしばらく残る（8 秒ほど）
        this.needs.add(Motive.SAFETY, -ticks / 160.0);
        // 獲物の取り合いでは、順位の低いものから先に出ていく
        boolean uneasy = !this.baby && this.scarcity > 0 && this.needs.hunger() > 0.3;
        this.restless = clamp(this.restless + (uneasy ? this.scarcity * (1.4 - this.rank) / 2400 : -1.0 / 1200) * ticks, 0, 1);
        if (this.restless >= 1) {
            this.leaving = true;
        } else if (this.restless < 0.3) {
            this.leaving = false; // 獲物の多い土地に着いた
        }
        this.bored = clamp(this.bored + (doing == Action.WATCH ? 1.0 / 200 : -1.0 / 1200) * ticks, 0, 1);
        this.wind = clamp(this.wind + (doing == Action.HUNT || (doing == Action.FIGHT && this.species.traits().ambushes()) ? -1.0 / 240 : 1.0 / 600) * ticks, 0, 1);
        if (this.wind <= 0) {
            this.winded = true;
        } else if (this.wind > 0.7) {
            this.winded = false;
        }
    }

    // ---- 行動を選ぶ ----

    /** 広告を集めて点を付け、行動を選ぶ */
    public Advert think(Perception p) {
        boolean hunting = this.current.action() == Action.HUNT || this.current.action() == Action.FIGHT;
        Advert next = this.choose(p);
        if (hunting && next.action() == Action.FLEE && this.species.isHunter()) {
            this.repelled();
        }
        return next;
    }

    private Advert choose(Perception p) {
        List<Advert> ads = this.adverts(p);
        List<Advert> scored = new ArrayList<>(ads.size());
        for (Advert a : ads) {
            // 怖い相手から離れたあとは、逃げ続けずに立ち止まって見る方へ移れるようにする
            boolean sticky = a.sameAs(this.current) && !(a.action() == Action.FLEE && this.escaped);
            scored.add(sticky ? new Advert(a.action(), a.target(), a.score() + STICKINESS) : a);
        }
        scored.sort(Comparator.comparingDouble(Advert::score).reversed());
        this.lastAdverts = scored.size() > 4 ? List.copyOf(scored.subList(0, 4)) : List.copyOf(scored);
        if (scored.isEmpty() || scored.get(0).score() <= 0) {
            return this.current = new Advert(Action.WANDER, -1, 0);
        }
        // 一番に近いもの（3 つまで）から、点の 3 乗に比例した確率で選ぶ
        double best = scored.get(0).score();
        // 今の行動が候補に残っていれば続ける（考えるたびに迷わないように）
        int n = 0;
        double total = 0;
        for (Advert a : scored) {
            if (n >= 3 || a.score() < best * NEAR_BEST) {
                break;
            }
            if (a.sameAs(this.current)) {
                return this.current = a;
            }
            total += Math.pow(a.score(), 3);
            n++;
        }
        double pick = this.random.nextDouble() * total;
        for (int i = 0; i < n; i++) {
            pick -= Math.pow(scored.get(i).score(), 3);
            if (pick <= 0) {
                return this.current = scored.get(i);
            }
        }
        return this.current = scored.get(0);
    }

    /** 針で痛い目を見た。しばらく狩りをやめ、その種を嫌いになる（皮が厚いほど、こりない） */
    public void pain(String species) {
        double skin = this.species.traits().skin();
        this.dread.merge(species, 0.7 * skin, (a, b) -> Math.min(1, a + b));
        if (skin > 0.5) {
            this.repelled();
            this.finish();
        }
    }

    public double dread(String species) {
        return this.dread.getOrDefault(species, 0.0);
    }

    public void setInWater(boolean inWater) {
        this.inWater = inWater;
    }

    public void setSubmerged(boolean submerged) {
        this.submerged = submerged;
    }

    public void setAirborne(boolean airborne) {
        this.airborne = airborne;
    }

    /** 狩りの途中で追い払われた。気持ちが戻るまで（20 秒ほど）狩りに出ない */
    private void repelled() {
        this.wind = 0;
        this.winded = true;
    }

    /** 欲求の切実さ。たまる欲求は 2 乗（少し足りないくらいでは急がない） */
    private double urgency(Motive m) {
        double v = this.needs.get(m);
        return switch (m) {
            case SAFETY, FAMILY -> v;
            default -> v * v;
        };
    }

    /** 食べに行きたい強さ。空腹 15% から上がり始め、65% で最大（2 乗の切実さだと、腹八分目では狩りに出ない） */
    private double hungerDrive() {
        return clamp((this.needs.hunger() - 0.15) / 0.5, 0, 1);
    }

    /** 待ち伏せる種は、すぐ近くに来た相手だけを襲う（遠くまで追わない） */
    private double reach(double dist) {
        if (!this.species.traits().ambushes()) {
            return 1;
        }
        return dist <= (this.inWater ? 8 : 4) ? 1.3 : 0.1;
    }

    private static double near(double dist) {
        return 1.0 / (1.0 + dist / 16.0);
    }

    private static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    /** 周りのものと自分が出す広告を集める */
    List<Advert> adverts(Perception p) {
        Personality me = this.personality;
        double myStrength = this.strength(p.healthFrac());
        List<Advert> ads = new ArrayList<>();

        // 怖さ（そのときの周りから決まる）
        double safety = 0, attackSum = 0, meddlers = 0, alarm = 0;
        int threat = -1, attacker = -1, watched = -1;
        for (Seen s : p.seen()) {
            double danger = 0;
            switch (s.kind()) {
                case PREDATOR -> {
                    // 狩りをしていない天敵（休んでいる・満腹）は、半分の距離に来るまで気にしない
                    double d = (s.hunting() ? s.dist() : s.dist() * 2.0) * (s.hidden() ? HIDDEN : 1);
                    Species ps = EcoSpecies.get(s.species());
                    if (ps != null && s.hunting() && this.needs.get(Motive.SAFETY) < 0.1) {
                        d *= 1 + ps.stealth(); // まだ気づいていないうちは、忍び寄られる
                    }
                    danger = clamp(1 - d / this.species.fleeRadius(), 0, 1) * clamp(s.strength() / myStrength, 0.3, 1.5);
                    if (s.doing() == Action.HUNT && s.doingTarget() != p.self()) {
                        danger *= 0.55; // ねらわれているのは自分ではない
                    }
                    if (ps != null && !ps.eats(this.species.id(), this.baby)) {
                        danger *= 0.85; // 子しかねらわない相手
                    }
                }
                case PLAYER -> {
                    if (this.species.fearsPlayer()) {
                        danger = clamp(1 - s.dist() / this.species.fleeRadius(), 0, 1);
                    }
                }
                case MATE -> {
                    // おびえは近くの仲間にうつる（元より弱くなるので、いつまでも回り続けない）
                    if (s.doing() == Action.FLEE && s.doingTarget() >= 0 && s.dist() < 8) {
                        double felt = s.fear() * 0.6;
                        if (felt > safety) {
                            safety = felt;
                            threat = s.doingTarget();
                        }
                    }
                }
                case ATTACKER -> {
                    attackSum += s.strength() / myStrength;
                    // ねらった獲物の抵抗は覚悟のうえ。ほかの動物が割って入るのは割に合わない
                    if (!(this.current.action() == Action.HUNT && s.id() == this.current.target())) {
                        meddlers += s.strength() / myStrength;
                    }
                    if (attacker < 0) {
                        attacker = s.id();
                    }
                }
                default -> { }
            }
            if (danger > safety) {
                safety = danger;
                threat = s.id();
            }
            // 逃げるほど近くないが、見えている怖い相手（遠いほど弱い）
            boolean scary = s.kind() == Seen.Kind.PREDATOR || (s.kind() == Seen.Kind.PLAYER && this.species.fearsPlayer());
            double seenDanger = scary ? clamp(1.2 - s.dist() * (s.hidden() ? HIDDEN : 1) / this.species.senseRadius(), 0, 1) : 0;
            if (seenDanger > alarm) {
                alarm = seenDanger;
                watched = s.id();
            }
        }
        // 攻撃してくる相手が多い・強い・自分の体力が減っているほど怖い（狩りの途中で群れに反撃されると逃げる）
        // 狩る側はけがを嫌うので、割って入られるととてもこわい（守る親がいれば追い払えることがある）
        boolean hunter = this.species.isHunter()
                && (this.current.action() == Action.HUNT || this.current.action() == Action.FIGHT);
        double attackDanger = clamp((hunter ? 4 * meddlers : attackSum) * (1.6 - p.healthFrac()), 0, 1);
        if (attackDanger > safety) {
            safety = attackDanger;
            threat = attacker;
        }
        safety = clamp(safety * (1.3 - 0.6 * me.boldness()), 0, 1);
        double lingering = this.needs.get(Motive.SAFETY);
        double danger = safety;
        if (safety >= lingering) {
            this.lastThreat = threat;
        } else if (this.lastThreat >= 0) {
            safety = lingering; // 前の怖さがまだ残っている
            threat = this.lastThreat;
        }
        this.needs.set(Motive.SAFETY, safety);
        this.escaped = danger < 0.1;
        if (watched < 0 && safety > 0.05) {
            watched = threat;
        }
        alarm = Math.max(alarm, safety);
        this.needs.set(Motive.FAMILY, me.parental());

        double need = this.species.preyNeed() * Math.max(1, p.rivalsAround());
        this.scarcity = need > 0 ? clamp(1 - p.preyAround() / need, 0, 1) : 0;
        int crowd = 1;
        for (Seen s : p.seen()) {
            if (s.kind() == Seen.Kind.MATE) {
                crowd++;
            }
        }
        boolean mayMate = this.readyToMate() && (this.fed || (crowd < this.species.crowd() && this.scarcity <= 0));

        boolean seesFood = false;
        Seen leader = null, nearestMate = null;
        for (Seen s : p.seen()) {
            switch (s.kind()) {
                case PLANT -> {
                    if (this.species.grazer()) {
                        seesFood = true;
                        double contested = s.contested() ? 0.35 : 1.0; // 上位が近くで食べていると下位は待つ
                        ads.add(new Advert(Action.GRAZE, s.id(), 1.2 * this.hungerDrive() * near(s.dist()) * contested));
                    }
                }
                case WATER -> {
                    if (this.species.traits().ambushes() && safety < 0.2) {
                        ads.add(new Advert(Action.LURK, s.id(), (0.35 + 0.35 * this.hungerDrive()) * near(s.dist())));
                    }
                    if (this.species.traits().bathes() && safety < 0.2) {
                        double bath = 1.1 * this.urgency(Motive.BATHING);
                        if (this.species.traits().dives() && !this.inWater) {
                            bath = Math.max(bath, 0.7 * this.hungerDrive()); // 魚は水の中にしかいない
                        }
                        ads.add(new Advert(Action.BATHE, s.id(), bath * near(s.dist())));
                    }
                }
                case SKILL -> {
                    // 怖いときと腹ぺこのときはしない。始めたら、なるべく最後までやる
                    if (safety < 0.2 && this.needs.hunger() < 0.8) {
                        ads.add(new Advert(Action.SKILL, s.id(), (this.current.action() == Action.SKILL ? 0.85 : 0.65)));
                    }
                }
                case TEMPTER -> {
                    // 好物を持ったプレイヤー。怖い相手がいなければ、満腹でも少しはつられる
                    if (safety < 0.2) {
                        ads.add(new Advert(Action.TEMPTED, s.id(), (0.6 + 0.6 * this.hungerDrive()) * near(s.dist())));
                    }
                }
                case MEAL_SKILL -> {
                    // 食事の代わり。草より好きで、始めたら食べ終わるまで続ける
                    seesFood = true;
                    if (safety < 0.2) {
                        double hunger = 0.15 + 1.5 * this.hungerDrive();
                        ads.add(new Advert(Action.SKILL, s.id(), this.current.action() == Action.SKILL ? Math.max(1.2, hunger) : hunger));
                    }
                }
                case FOE -> {
                    if (!this.baby && !this.winded) {
                        ads.add(new Advert(Action.FIGHT, s.id(), 0.9 * (0.3 + 0.7 * me.aggression()) * near(s.dist()) * this.reach(s.dist())));
                    }
                }
                case PREY -> {
                    if (this.baby) {
                        break;
                    }
                    seesFood = true;
                    if (this.winded || this.leaving) {
                        break; // 息が切れている間は追わない。旅立つと決めたら、残り少ない獲物は見逃す
                    }
                    Species ps = EcoSpecies.get(s.species());
                    // 子や群れから離れた獲物ほどねらいやすい
                    double gain = (0.6 + 0.6 * (ps != null ? ps.mealValue() : 0.3)) * (s.baby() ? 1.3 : 1.0) * (s.isolated() ? 1.2 : 1.0);
                    double risk = clamp(myStrength / Math.max(0.05, s.strength()), 0.3, 1.2);
                    int packMates = 0;
                    for (Seen m : p.seen()) {
                        if (m.kind() == Seen.Kind.MATE && m.doing() == Action.HUNT && m.doingTarget() == s.id()) {
                            packMates++;
                        }
                    }
                    boolean pack = this.species.group() == Species.GroupStyle.PACK;
                    // 攻撃性が高いほど狩りに積極的。満腹なら狩らない。立ち向かわれていると、やりにくい
                    double score = this.hungerDrive() * (1.3 + 0.4 * me.aggression()) / (1 + 4 * meddlers)
                            * gain * risk * (1 - 0.95 * this.dread(s.species()) * (s.baby() ? 0.5 : 1)) * (pack ? 1 + 0.5 * packMates : 1) * near(s.dist()) * this.reach(s.dist());
                    if (pack && packMates > 0 && this.needs.hunger() > 0.15) {
                        score += 0.3 * me.sociability(); // 仲間の狩りに加わる
                    }
                    ads.add(new Advert(Action.HUNT, s.id(), score));
                }
                case MATE -> {
                    // 子は親に（いなければ一番近い大人に）、大人は自分より上で一番上の仲間について行く
                    if (!s.baby() && (this.baby || s.rank() > this.rank)) {
                        boolean better = leader == null || (this.baby
                                ? (s.kin() != leader.kin() ? s.kin() : s.dist() < leader.dist())
                                : s.rank() > leader.rank());
                        if (better) {
                            leader = s;
                        }
                    }
                    if (!s.baby() && (nearestMate == null || s.dist() < nearestMate.dist())) {
                        nearestMate = s;
                    }
                    // 子を作る（親子どうしは除く）
                    if (mayMate && s.ready() && !s.kin()) {
                        ads.add(new Advert(Action.COURT, s.id(), 1.1 * this.urgency(Motive.MATING) * near(s.dist())));
                    }
                    // 少し上の仲間に挑む
                    if (!this.baby && !s.baby() && s.rank() > this.rank && s.rank() - this.rank < 0.35
                            && s.dist() < 10 && safety < 0.15) {
                        ads.add(new Advert(Action.CHALLENGE, s.id(),
                                this.urgency(Motive.STATUS) * (0.5 + me.aggression()) * near(s.dist())));
                    }
                    // 襲われている子を守る：親の愛情 × 血縁 × 大胆さ（逃げる点と比べられる）
                    if (!this.baby && s.baby() && s.attackedBy() >= 0
                            && (s.kin() || this.species.group() != Species.GroupStyle.SOLITARY)) {
                        double kin = s.kin() ? 1.0 : 0.35;
                        // 仲間がもう立ち向かっていると、加勢しやすい（1 匹ごとに RALLY 倍ずつ、3 匹まで）
                        int defenders = 0;
                        for (Seen m : p.seen()) {
                            if (m.kind() == Seen.Kind.MATE && m.doing() == Action.DEFEND && m.doingTarget() == s.attackedBy()) {
                                defenders++;
                            }
                        }
                        double rally = 1 + RALLY * Math.min(3, defenders);
                        ads.add(new Advert(Action.DEFEND, s.attackedBy(),
                                this.urgency(Motive.FAMILY) * kin * (0.4 + 1.2 * me.boldness()) * rally));
                    }
                }
                case ATTACKER -> {
                    // 相手が合わせて自分の半分より強いと、やり返しにくくなる
                    double odds = clamp(0.5 / Math.max(0.05, attackSum), 0, 1);
                    double will = (0.6 * me.aggression() + 0.4 * me.boldness()) * odds * 0.9 * (p.healthFrac() > 0.3 ? 1 : 0.3);
                    ads.add(new Advert(Action.FIGHT, s.id(), will));
                }
                default -> { }
            }
        }

        // 針のある大人は、逃げるより背を向けて身構える
        boolean spiny = this.species.traits().spines() > 0 && !this.baby;
        if (spiny && safety > 0.15 && threat != -1) {
            ads.add(new Advert(Action.BRACE, threat, safety * 1.6));
        }
        // 逃げる
        if (safety > 0.05 && threat != -1) {
            ads.add(new Advert(Action.FLEE, threat, (spiny ? 0.5 : 1) * Math.max(danger, 0.4 * safety) * (1.5 - 0.6 * me.boldness())));
        }
        // 見張る（怖いものが見えている、または逃げた直後。見飽きるとやめる）
        if (watched >= 0) {
            ads.add(new Advert(Action.WATCH, watched, 0.7 * alarm * (1.3 - 0.6 * me.boldness()) * (1 - this.bored)));
        }
        if (this.leaving) {
            ads.add(new Advert(Action.MIGRATE, -1, 0.75));
        }
        // 散歩（退屈。空腹なのに食べ物が見えないときは探しに歩く）
        double wander = 0.04 + 0.7 * this.urgency(Motive.CURIOSITY);
        if (!seesFood && this.needs.hunger() > 0.3 && !this.species.traits().flies()) {
            wander += (this.species.traits().ambushes() ? 0.3 : 0.8) * this.urgency(Motive.HUNGER);
        }
        if (this.species.traits().flies()) {
            wander *= 0.6; // 飛ぶ動物は、歩き回るより飛び回る方が好き
        }
        if (!this.species.traits().flies() || this.species.traits().walkRange() > 0) { // 歩かない虫は「飛び回る」だけ
            ads.add(new Advert(Action.WANDER, -1, wander));
        }
        if (this.species.traits().dives()) {
            double breath = this.needs.get(Motive.BREATH);
            boolean breathing = this.current.action() == Action.BREATHE;
            if (breath > SHORT_OF_BREATH || (breathing && breath > 0.08)) {
                // 始めたら、吸いきるまで続ける。4 分の 3 を使ったら、狩りも逃げるのもやめて上がる
                double air = breath > 0.75 ? 4 : 8 * (breath - SHORT_OF_BREATH);
                ads.add(new Advert(Action.BREATHE, -1, breathing ? Math.max(3, air) : air));
            }
            if (this.inWater && safety < 0.2 && (this.current.action() == Action.DIVE || breath < 0.3)) {
                double dive = 0.06 + 0.75 * this.urgency(Motive.CURIOSITY);
                if (!seesFood && this.needs.hunger() > 0.3) {
                    dive += this.urgency(Motive.HUNGER);
                }
                ads.add(new Advert(Action.DIVE, -1, dive));
            }
        }
        if (this.species.traits().flies()) {
            double tired = this.needs.get(Motive.WINGS);
            boolean landing = this.current.action() == Action.PERCH;
            if (this.airborne && (tired > TIRED_WINGS || landing || this.inWater)) {
                // とまると決めたら、とまるまで続ける。疲れきったら、狩りもあきらめる
                double perch = tired > 0.95 ? 3 : 4 * (tired - TIRED_WINGS);
                ads.add(new Advert(Action.PERCH, -1, landing || this.inWater ? Math.max(0.9, perch) : perch));
            }
            if (safety < 0.2 && (this.current.action() == Action.FLY || tired < RESTED_WINGS)) {
                double fly = 0.05 + 0.75 * this.urgency(Motive.CURIOSITY);
                if (!seesFood && this.needs.hunger() > 0.3) {
                    fly += 1.2 * this.urgency(Motive.HUNGER);
                }
                ads.add(new Advert(Action.FLY, -1, fly));
            }
        }
        // 休む（眠気。怖いときは休まない）
        double rest = 0.9 * this.urgency(Motive.ENERGY) + (this.species.isAwake(p.day()) ? 0 : 0.25) + (this.baby ? 0.05 : 0);
        ads.add(new Advert(Action.REST, -1, safety > 0.2 ? rest * 0.2 : rest));
        // ついて行く・群れへ戻る・仲間と過ごす（さみしさ × 社交性）
        double want = this.species.groupRadius() > 0 ? this.species.groupRadius() : 4;
        double social = this.urgency(Motive.SOCIAL) * me.sociability();
        if (leader != null) {
            double far = leader.dist() > want ? Math.min(1, (leader.dist() - want) / want) : 0;
            double follow = social * 1.2 * (0.3 + 0.7 * far) + (this.baby ? 0.1 + 0.6 * far : 0);
            ads.add(new Advert(Action.FOLLOW, leader.id(), follow));
        } else if (p.groupDist() > want * 1.5 && p.groupDist() != Perception.NONE) {
            ads.add(new Advert(Action.FOLLOW, Advert.CENTER, social * 0.8));
        }
        if (nearestMate != null && nearestMate.dist() < 8) {
            ads.add(new Advert(Action.GROOM, nearestMate.id(), social * near(nearestMate.dist()) + 0.03 * me.sociability()));
        }
        return ads;
    }

    // ---- 順位争い ----

    /**
     * challenger が holder に挑んだ結果。順位・攻撃性・強さで勝ちやすさが決まり、勝てば順位が入れ替わる。
     * @return challenger が勝ったか
     */
    public static boolean challenge(Mind challenger, double challengerHp, Mind holder, double holderHp, RandomGenerator random) {
        double p = clamp(0.5 + (challenger.rank - holder.rank)
                + 0.3 * (challenger.personality.aggression() - holder.personality.aggression())
                + 0.1 * (challenger.strength(challengerHp) - holder.strength(holderHp)), 0.1, 0.9);
        boolean won = random.nextDouble() < p;
        if (won) {
            double r = challenger.rank;
            challenger.rank = holder.rank;
            holder.rank = r;
            challenger.needs.add(Motive.STATUS, -0.7);
            holder.needs.add(Motive.STATUS, -0.2);
        } else {
            challenger.rank = Math.max(0, challenger.rank - 0.03);
            challenger.needs.add(Motive.STATUS, -0.4);
        }
        challenger.finish();
        return won;
    }
}
