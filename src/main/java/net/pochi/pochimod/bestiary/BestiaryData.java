package net.pochi.pochimod.bestiary;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * プレイヤーが図鑑に登録した動物（エンティティ ID の文字列）。
 * <p>
 * 見つけた順に並ぶ。死んでも消えない（ModAttachments で copyOnDeath）。
 * 持ち主のクライアントにだけ同期する。
 */
public class BestiaryData implements ValueIOSerializable {

    private static final String KEY_DISCOVERED = "Discovered";
    private static final Codec<List<String>> LIST_CODEC = Codec.STRING.listOf();

    public static final StreamCodec<ByteBuf, BestiaryData> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list())
                    .map(BestiaryData::of, data -> new ArrayList<>(data.discovered));

    private final Set<String> discovered = new LinkedHashSet<>();

    public BestiaryData() {}

    private static BestiaryData of(List<String> ids) {
        BestiaryData data = new BestiaryData();
        data.discovered.addAll(ids);
        return data;
    }

    public boolean isDiscovered(Identifier id) {
        return discovered.contains(id.toString());
    }

    /** 新しく登録できたら true */
    public boolean discover(Identifier id) {
        return discovered.add(id.toString());
    }

    /** 登録をすべて消す（デバッグ用） */
    public void clear() {
        discovered.clear();
    }

    /** 図鑑に今も載っている動物のうち、登録した数 */
    public int count() {
        int n = 0;
        for (BestiaryEntry entry : BestiaryRegistry.entries()) {
            if (isDiscovered(entry.id())) n++;
        }
        return n;
    }

    /** 分類ごとの登録数 */
    public Map<BestiaryCategory, Integer> countsByCategory() {
        Map<BestiaryCategory, Integer> counts = new EnumMap<>(BestiaryCategory.class);
        for (BestiaryCategory category : BestiaryCategory.values()) counts.put(category, 0);
        for (BestiaryEntry entry : BestiaryRegistry.entries()) {
            if (isDiscovered(entry.id())) counts.merge(entry.category(), 1, Integer::sum);
        }
        return counts;
    }

    public Set<String> discoveredIds() {
        return Collections.unmodifiableSet(discovered);
    }

    @Override
    public void serialize(ValueOutput output) {
        output.store(KEY_DISCOVERED, LIST_CODEC, new ArrayList<>(discovered));
    }

    @Override
    public void deserialize(ValueInput input) {
        discovered.clear();
        input.read(KEY_DISCOVERED, LIST_CODEC).ifPresent(discovered::addAll);
    }
}
