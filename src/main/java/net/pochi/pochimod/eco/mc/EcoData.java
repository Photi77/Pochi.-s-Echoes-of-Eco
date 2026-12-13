package net.pochi.pochimod.eco.mc;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.pochi.pochimod.eco.core.Mind;
import net.pochi.pochimod.eco.core.MindState;
import net.pochi.pochimod.eco.core.Personality;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * 動物に付けて保存する、生態系の AI の頭の中身（attachment "eco_mind"）。
 * 動いている間は {@link Mind} を指していて、保存するときにその時点の中身を書く。
 */
public class EcoData implements ValueIOSerializable {
    private static final Codec<Map<String, Double>> DREAD = Codec.unboundedMap(Codec.STRING, Codec.DOUBLE);

    @Nullable private Mind live;
    @Nullable private MindState loaded;

    /** 読み込んだ中身（保存されていなければ null） */
    @Nullable
    MindState loaded() {
        return this.loaded;
    }

    /** 生まれる子に、両親から受け継いだ中身を持たせる（ワールドに入る前に呼ぶ） */
    void preset(MindState state) {
        this.loaded = state;
    }

    void track(Mind mind) {
        this.live = mind;
    }

    @Override
    public void serialize(ValueOutput output) {
        MindState s = this.live != null ? this.live.save() : this.loaded;
        if (s == null) {
            return;
        }
        Personality p = s.personality();
        output.putDouble("boldness", p.boldness());
        output.putDouble("sociability", p.sociability());
        output.putDouble("parental", p.parental());
        output.putDouble("aggression", p.aggression());
        output.putDouble("rank", s.rank());
        output.putDouble("hunger", s.hunger());
        output.putDouble("energy", s.energy());
        output.putDouble("social", s.social());
        output.putDouble("curiosity", s.curiosity());
        output.putDouble("status", s.status());
        output.putDouble("mating", s.mating());
        if (!s.dread().isEmpty()) {
            output.store("dread", DREAD, s.dread());
        }
    }

    @Override
    public void deserialize(ValueInput input) {
        double boldness = input.getDoubleOr("boldness", -1);
        if (boldness < 0) {
            return; // 中身が無い
        }
        Personality p = new Personality(boldness, input.getDoubleOr("sociability", 0.5),
                input.getDoubleOr("parental", 0.5), input.getDoubleOr("aggression", 0.5));
        this.loaded = new MindState(p, input.getDoubleOr("rank", 0.5), input.getDoubleOr("hunger", 0.3),
                input.getDoubleOr("energy", 0), input.getDoubleOr("social", 0),
                input.getDoubleOr("curiosity", 0), input.getDoubleOr("status", 0),
                input.getDoubleOr("mating", 0),
                input.read("dread", DREAD).orElse(Map.of()));
    }
}
