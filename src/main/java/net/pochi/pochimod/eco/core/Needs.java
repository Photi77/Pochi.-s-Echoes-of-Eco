package net.pochi.pochimod.eco.core;

import java.util.EnumMap;
import java.util.Map;

/**
 * 1 匹の欲求（{@link Motive}）。Minecraft に依存しない。どれも 0（満ちている）〜 1（足りない）。
 * 飢えても死なず、{@link #isWeak()} で弱るだけ（ユーザーの決定）。
 */
public final class Needs {
    /** 空腹がこれ以上で弱る（足が遅くなり、繁殖しない） */
    public static final double WEAK = 0.8;

    private final Map<Motive, Double> values = new EnumMap<>(Motive.class);

    public Needs() {
        for (Motive m : Motive.values()) {
            this.values.put(m, 0.0);
        }
    }

    public double get(Motive m) {
        return this.values.get(m);
    }

    public void set(Motive m, double v) {
        this.values.put(m, clamp(v));
    }

    public void add(Motive m, double dv) {
        this.set(m, this.get(m) + dv);
    }

    public double hunger() {
        return this.get(Motive.HUNGER);
    }

    public void setHunger(double value) {
        this.set(Motive.HUNGER, value);
    }

    /** 食べる。amount だけ空腹が減る */
    public void eat(double amount) {
        this.add(Motive.HUNGER, -amount);
    }

    public boolean isWeak() {
        return this.hunger() >= WEAK;
    }

    static double clamp(double v) {
        return v < 0 ? 0 : (v > 1 ? 1 : v);
    }
}
