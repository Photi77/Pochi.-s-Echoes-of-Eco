package net.pochi.pochimod.eco.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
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
    private static final double STICKINESS = 0.15;
    /** 一番の点のこの割合以上の広告から選ぶ */
    private static final double NEAR_BEST = 0.8;

    private final Species species;
    private final Personality personality;
    private final Needs needs = new Needs();
    private final RandomGenerator random;
    private boolean baby;
    private double rank;
    private Advert current;
    private List<Advert> lastAdverts = List.of();

    public Mind(Species species, boolean baby, RandomGenerator random) {
        this.species = species;
        this.baby = baby;
        this.random = random;
        this.personality = species.temper().vary(random);
        this.rank = baby ? 0.05 * random.nextDouble() : 0.2 + 0.4 * random.nextDouble() + 0.3 * this.personality.aggression();
        this.needs.set(Motive.HUNGER, 0.2 + 0.3 * random.nextDouble());
        this.needs.set(Motive.ENERGY, 0.3 * random.nextDouble());
        this.needs.set(Motive.SOCIAL, 0.2 * random.nextDouble());
        this.needs.set(Motive.CURIOSITY, 0.3 * random.nextDouble());
        this.needs.set(Motive.STATUS, 0.3 * random.nextDouble() * this.personality.aggression());
        this.needs.set(Motive.FAMILY, this.personality.parental());
        this.current = new Advert(Action.WANDER, -1, 0);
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
        double energy = doing == Action.REST ? -1.0 / 1500 : (this.species.isAwake(day) ? 1.0 / 16000 : 1.0 / 5000);
        this.needs.add(Motive.ENERGY, energy * ticks);
        double social = nearMate ? (doing == Action.GROOM ? -1.0 / 150 : -1.0 / 400) : p.sociability() / 4000;
        this.needs.add(Motive.SOCIAL, social * ticks);
        double curiosity = doing == Action.WANDER ? -1.0 / 500 : (doing == Action.REST ? 1.0 / 6000 : 1.0 / 3000);
        this.needs.add(Motive.CURIOSITY, curiosity * ticks);
        if (!this.baby) {
            this.needs.add(Motive.STATUS, p.aggression() / 10000 * ticks);
        }
    }

    // ---- 行動を選ぶ ----

    /** 広告を集めて点を付け、行動を選ぶ */
    public Advert think(Perception p) {
        List<Advert> ads = this.adverts(p);
        List<Advert> scored = new ArrayList<>(ads.size());
        for (Advert a : ads) {
            scored.add(a.sameAs(this.current) ? new Advert(a.action(), a.target(), a.score() + STICKINESS) : a);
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
        double safety = 0, attackSum = 0;
        int threat = -1, attacker = -1;
        for (Seen s : p.seen()) {
            double danger = 0;
            switch (s.kind()) {
                case PREDATOR -> {
                    // 狩りをしていない天敵（休んでいる・満腹）は、半分の距離に来るまで気にしない
                    double d = s.hunting() ? s.dist() : s.dist() * 2.0;
                    danger = clamp(1 - d / this.species.fleeRadius(), 0, 1) * clamp(s.strength() / myStrength, 0.3, 1.5);
                }
                case PLAYER -> {
                    if (this.species.fearsPlayer()) {
                        danger = clamp(1 - s.dist() / this.species.fleeRadius(), 0, 1);
                    }
                }
                case ATTACKER -> {
                    attackSum += s.strength() / myStrength;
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
        }
        // 攻撃してくる相手が多い・強い・自分の体力が減っているほど怖い（狩りの途中で群れに反撃されると逃げる）
        double attackDanger = clamp(attackSum * (1.2 - p.healthFrac()) * 0.8, 0, 1);
        if (attackDanger > safety) {
            safety = attackDanger;
            threat = attacker;
        }
        safety = clamp(safety * (1.3 - 0.6 * me.boldness()), 0, 1);
        this.needs.set(Motive.SAFETY, safety);
        this.needs.set(Motive.FAMILY, me.parental());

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
                case PREY -> {
                    if (this.baby) {
                        break;
                    }
                    seesFood = true;
                    Species ps = EcoSpecies.get(s.species());
                    // 子や群れから離れた獲物ほどねらいやすい
                    double gain = (0.6 + 0.6 * (ps != null ? ps.mealValue() : 0.3)) * (s.baby() ? 1.3 : 1.0) * (s.isolated() ? 1.2 : 1.0);
                    double risk = clamp(myStrength / Math.max(0.05, s.strength()), 0.3, 1.2);
                    int packMates = 0;
                    for (Seen m : p.seen()) {
                        if (m.kind() == Seen.Kind.MATE && m.hunting() && m.huntTarget() == s.id()) {
                            packMates++;
                        }
                    }
                    boolean pack = this.species.group() == Species.GroupStyle.PACK;
                    double score = (1.5 * this.hungerDrive() + 0.1 * me.aggression())
                            * gain * risk * (pack ? 1 + 0.5 * packMates : 1) * near(s.dist());
                    if (pack && packMates > 0 && this.needs.hunger() > 0.15) {
                        score += 0.3 * me.sociability(); // 仲間の狩りに加わる
                    }
                    ads.add(new Advert(Action.HUNT, s.id(), score));
                }
                case MATE -> {
                    if (this.baby ? s.kin() && !s.baby() : (!s.baby() && s.rank() > this.rank)) {
                        // 子は親に、大人は自分より上で一番上の仲間について行く
                        if (leader == null || (this.baby ? false : s.rank() > leader.rank())) {
                            leader = s;
                        }
                    }
                    if (!s.baby() && (nearestMate == null || s.dist() < nearestMate.dist())) {
                        nearestMate = s;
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
                        ads.add(new Advert(Action.DEFEND, s.attackedBy(), this.urgency(Motive.FAMILY) * kin * (0.3 + me.boldness())));
                    }
                }
                case ATTACKER -> {
                    double ratio = clamp(myStrength / Math.max(0.05, s.strength()), 0, 1.5);
                    double will = (0.6 * me.aggression() + 0.4 * me.boldness()) * ratio * 0.9 * (p.healthFrac() > 0.3 ? 1 : 0.3);
                    ads.add(new Advert(Action.FIGHT, s.id(), will));
                }
                default -> { }
            }
        }

        // 逃げる
        if (safety > 0.05 && threat != -1) {
            ads.add(new Advert(Action.FLEE, threat, safety * (1.5 - 0.6 * me.boldness())));
        }
        // 散歩（退屈。空腹なのに食べ物が見えないときは探しに歩く）
        double wander = 0.04 + 0.7 * this.urgency(Motive.CURIOSITY);
        if (!seesFood && this.needs.hunger() > 0.3) {
            wander += 0.8 * this.urgency(Motive.HUNGER);
        }
        ads.add(new Advert(Action.WANDER, -1, wander));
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
            challenger.rank = holder.rank + 0.02;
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
