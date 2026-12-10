package net.pochi.pochimod.geo.config;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What the world creation screen offers: ready-made sets of numbers, the numbers it shows as sliders, and the
 * landforms it lets the player switch. Plain data, so that the prototype tools can draw the presets too.
 */
public final class GeoPresets {
    private GeoPresets() {}

    /** A named set of numbers; those it does not list keep their default. */
    public record Preset(String name, Map<String, Double> values) {}

    public static final List<Preset> PRESETS = List.of(
            new Preset("標準", Map.of()),
            new Preset("現実寄り", Map.of("plateSize", 8000.0, "continentalFraction", 0.35, "coastNoise", 1.0,
                    "mountainHeight", 1.0, "riverStartKm2", 0.3, "breach", 6.0)),
            new Preset("マイクラ寄り", Map.of("plateSize", 4000.0, "continentalFraction", 0.5, "mountainHeight", 0.7,
                    "hillAmount", 0.06, "riverStartKm2", 0.3)),
            new Preset("大陸大きめ", Map.of("plateSize", 9000.0, "continentalFraction", 0.55)),
            new Preset("群島", Map.of("plateSize", 3500.0, "continentalFraction", 0.2, "coastNoise", 1.3)),
            new Preset("山岳", Map.of("continentalFraction", 0.5, "mountainHeight", 1.0, "beltWidth", 1100.0, "hillAmount", 0.08)),
            new Preset("平原多め", Map.of("mountainHeight", 0.5, "beltWidth", 450.0, "hillAmount", 0.015, "lowlandRise", 0.04)));

    /**
     * A number shown as a slider, between the bounds of its GeoConfig.PARAMS entry.
     *
     * @param inverted the slider runs the other way (more lakes = a smaller breach)
     */
    public record Slider(String name, String label, boolean inverted) {}

    public static final List<Slider> SLIDERS = List.of(
            new Slider("plateSize", "大陸の大きさ", false),
            new Slider("continentalFraction", "陸の割合", false),
            new Slider("mountainHeight", "山の高さ", false),
            new Slider("beltWidth", "山脈の幅", false),
            new Slider("hillAmount", "丘の起伏", false),
            new Slider("coastNoise", "海岸のギザギザ", false),
            new Slider("riverStartKm2", "川の始まる集水面積（小さいほど川が多い）", false),
            new Slider("maxWidth", "川の最大幅", false),
            new Slider("breach", "湖の多さ", true));

    /** How a landform entry can be set: four frequencies, or on and off. */
    public enum Kind { FREQUENCY, ON_OFF }

    public record Entry(String id, String label, Kind kind) {}

    /** In the order shown. Entries of GeoConfig.defaults() not listed here (no_zhangjia) keep their default. */
    public static final List<Entry> LANDFORMS = List.of(
            new Entry("stratovolcano", "成層火山", Kind.FREQUENCY),
            new Entry("caldera", "カルデラ（火山の一部）", Kind.FREQUENCY),
            new Entry("hotspot", "ホットスポットの火山島", Kind.FREQUENCY),
            new Entry("atoll", "サンゴ礁・環礁", Kind.ON_OFF),
            new Entry(GeoConfig.REEF_SEA, "サンゴ礁のまわりを暖かい海に", Kind.ON_OFF),
            new Entry(GeoConfig.PIT_LAVA, "若い火山島の火口に溶岩", Kind.ON_OFF),
            new Entry("yellowstone", "イエローストーン", Kind.FREQUENCY),
            new Entry("trench", "海溝", Kind.ON_OFF),
            new Entry("fault", "断層", Kind.ON_OFF),
            new Entry("plate_age", "海の底の深さ（プレートの年齢）", Kind.ON_OFF),
            new Entry("craton", "大陸の内部（安定陸塊）", Kind.ON_OFF),
            new Entry("horst_graben", "地塁・地溝（大地の裂け目）", Kind.ON_OFF),
            new Entry(net.pochi.pochimod.geo.shape.HorstGraben.LAKES, "地溝湖（裂け目の細長い湖）", Kind.ON_OFF),
            new Entry("canyon", "峡谷（グランドキャニオン）", Kind.FREQUENCY),
            new Entry("ria", "リアス式海岸", Kind.FREQUENCY),
            new Entry("fjord", "フィヨルド", Kind.FREQUENCY),
            new Entry("glacial_valleys", "氷河の谷（カール・ホルン・U字谷）", Kind.FREQUENCY),
            new Entry("delta", "三角州", Kind.FREQUENCY),
            new Entry("alluvial_fan", "扇状地", Kind.FREQUENCY),
            new Entry("sand_bar", "砂州・沿岸州", Kind.FREQUENCY),
            new Entry("shield_volcano", "楯状火山（陸の上）", Kind.FREQUENCY),
            new Entry("sea_cliff", "海食崖・海食柱", Kind.FREQUENCY),
            new Entry("intermontane_basin", "山間盆地", Kind.FREQUENCY),
            new Entry("fold_mountains", "褶曲山地（山脈を平行な尾根に）", Kind.ON_OFF),
            new Entry("doline", "ドリーネ（カルスト台地）", Kind.ON_OFF),
            new Entry("wulingyuan", "武陵源", Kind.FREQUENCY),
            new Entry("tower_karst", "タワーカルスト", Kind.FREQUENCY),
            new Entry(net.pochi.pochimod.geo.landform.TowerKarst.PADDIES, "タワーカルストの水田", Kind.ON_OFF),
            new Entry("tepui", "テプイ", Kind.FREQUENCY),
            new Entry("cappadocia", "カッパドキア", Kind.FREQUENCY),
            new Entry("basalt_coast", "柱状節理の海岸", Kind.FREQUENCY),
            new Entry("pamukkale", "パムッカレ", Kind.FREQUENCY),
            new Entry("mesa", "メサ", Kind.FREQUENCY),
            new Entry("inselberg", "インゼルベルク", Kind.FREQUENCY),
            new Entry("rainbow_forest", "レインボーフォレスト", Kind.FREQUENCY),
            new Entry("salt_flat", "塩原", Kind.FREQUENCY),
            new Entry("crystal_cave", "水晶洞窟", Kind.FREQUENCY),
            new Entry(GeoConfig.CLIMATE_BIOMES, "気候でバイオームを選ぶ", Kind.ON_OFF));

    /** The numbers of a preset with the defaults filled in, as GeoConfig.of takes them (marginCells follows plateSize). */
    public static Map<String, Double> values(Preset p) {
        Map<String, Double> v = new LinkedHashMap<>();
        for (Slider s : SLIDERS) v.put(s.name(), GeoConfig.defaults().values().get(s.name()));
        v.putAll(p.values());
        return v;
    }

    public static GeoConfig.Param param(String name) {
        for (GeoConfig.Param p : GeoConfig.PARAMS) if (p.name().equals(name)) return p;
        throw new IllegalArgumentException(name);
    }
}
