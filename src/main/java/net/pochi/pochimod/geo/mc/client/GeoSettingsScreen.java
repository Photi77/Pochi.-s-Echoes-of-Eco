package net.pochi.pochimod.geo.mc.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.pochi.pochimod.geo.config.Frequency;
import net.pochi.pochimod.geo.config.GeoConfig;
import net.pochi.pochimod.geo.config.GeoPresets;
import net.pochi.pochimod.geo.mc.GeoConfigStore;
import net.pochi.pochimod.geo.mc.GeoWorldSize;
import net.pochi.pochimod.geo.world.GeoPreview;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalLong;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * The terrain settings of a new world (task S2): presets, sliders for the main numbers, how often each landform
 * appears, and a small map of the plates that follows the changes. Opened by "Customize" on the default world
 * type. "Done" leaves the choice in GeoConfigStore as pending; the world written next takes it into its geo.json.
 */
public class GeoSettingsScreen extends Screen {
    private static final Identifier PREVIEW = Identifier.fromNamespaceAndPath("pochimod", "geo_preview");
    private static final int PREVIEW_PIXELS = 200;
    private static final double PREVIEW_SCALE = 160;          // blocks a pixel: 32000 blocks across
    private static final int ROW = 22;

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "PochiMod terrain preview");
        t.setDaemon(true);
        return t;
    });

    private final CreateWorldScreen parent;
    private final Map<String, Double> values = new LinkedHashMap<>();
    private final Map<String, Frequency> landforms = new HashMap<>();
    private int preset;                                        // index in PRESETS, -1 once a slider moved
    private int page;                                          // 0 numbers, 1 landforms
    private GeoWorldSize size;                                 // the size of the world (its height and scale)

    private DynamicTexture texture;
    private Future<?> job;
    private int generation;
    private boolean previewReady;
    private String previewNote = "";

    public GeoSettingsScreen(CreateWorldScreen parent) {
        super(Component.literal("地形の設定"));
        this.parent = parent;
        this.size = GeoWorldSize.of(parent.getUiState().getSettings().selectedDimensions());
        GeoConfigStore.Pending p = GeoConfigStore.pending();
        if (p != null) {
            values.putAll(GeoPresets.values(GeoPresets.PRESETS.get(0)));
            values.putAll(p.values());
            landforms.putAll(p.landforms());
            preset = -1;
        } else {
            values.putAll(GeoPresets.values(GeoPresets.PRESETS.get(0)));
            landforms.putAll(GeoConfig.defaults().landforms());
        }
    }

    // ------------------------------------------------------------------ layout

    private int previewSize() { return Math.max(64, Math.min(PREVIEW_PIXELS, Math.min(height - 90, width / 2 - 20))); }

    private int leftWidth() { return width - previewSize() - 30; }

    @Override
    protected void init() {
        int left = 10, top = 32;
        addRenderableWidget(Button.builder(Component.literal("基本の数値"), b -> { page = 0; rebuildWidgets(); })
                .bounds(left, top - 4, 100, 20).build()).active = page != 0;
        addRenderableWidget(Button.builder(Component.literal("ランドフォーム"), b -> { page = 1; rebuildWidgets(); })
                .bounds(left + 104, top - 4, 100, 20).build()).active = page != 1;
        int y0 = top + ROW, bottom = height - 30;
        int rows = Math.max(1, (bottom - y0) / ROW);
        if (page == 0) numbers(left, y0, rows);
        else landformButtons(left, y0, rows);

        int bw = 98, by = height - 26, bx = width / 2 - (3 * bw + 8) / 2;
        addRenderableWidget(Button.builder(Component.literal("標準に戻す"), b -> {
            values.clear();
            values.putAll(GeoPresets.values(GeoPresets.PRESETS.get(0)));
            landforms.clear();
            landforms.putAll(GeoConfig.defaults().landforms());
            preset = 0;
            rebuildWidgets();
            refreshPreview();
        }).bounds(bx, by, bw, 20).build());
        addRenderableWidget(Button.builder(Component.literal("完了"), b -> done()).bounds(bx + bw + 4, by, bw, 20).build());
        addRenderableWidget(Button.builder(Component.literal("キャンセル"), b -> onClose()).bounds(bx + 2 * (bw + 4), by, bw, 20).build());
        if (texture == null) refreshPreview();
    }

    private void numbers(int left, int y0, int rows) {
        int items = 2 + GeoPresets.SLIDERS.size();
        int cols = (items + rows - 1) / rows, w = (leftWidth() - 4 * (cols - 1)) / cols;
        int k = 0;
        // the size of the world: its top, with the terrain scaled to it across as much as up
        CycleButton<GeoWorldSize> sizes = CycleButton.<GeoWorldSize>builder(s -> Component.literal(switch (s) {
                    case STANDARD -> "標準（上限 Y640）";
                    case LARGE -> "大（上限 Y1024）";
                    case HUGE -> "特大（上限 Y2032）";
                }), () -> GeoWorldSize.STANDARD)
                .withValues(GeoWorldSize.values())
                .create(x(left, k, rows, w), y(y0, k, rows), w, 20, Component.literal("ワールドの大きさ"), (b, s) -> size = s);
        sizes.setValue(size);
        addRenderableWidget(sizes);
        k++;
        List<String> names = GeoPresets.PRESETS.stream().map(GeoPresets.Preset::name).toList();
        CycleButton<Integer> presets = CycleButton.<Integer>builder(i -> Component.literal(i < 0 ? "カスタム" : names.get(i)), () -> 0)
                .withValues(java.util.stream.IntStream.range(-1, names.size()).boxed().toList())
                .create(x(left, k, rows, w), y(y0, k, rows), w, 20, Component.literal("プリセット"),
                        (b, i) -> {
                            if (i < 0) return;                 // "custom" keeps the numbers as they are
                            values.clear();
                            values.putAll(GeoPresets.values(GeoPresets.PRESETS.get(i)));
                            preset = i;
                            rebuildWidgets();
                            refreshPreview();
                        });
        presets.setValue(preset);
        addRenderableWidget(presets);
        k++;
        for (GeoPresets.Slider s : GeoPresets.SLIDERS) {
            addRenderableWidget(new ParamSlider(x(left, k, rows, w), y(y0, k, rows), w, s));
            k++;
        }
    }

    private void landformButtons(int left, int y0, int rows) {
        List<GeoPresets.Entry> entries = GeoPresets.LANDFORMS;
        int cols = (entries.size() + rows - 1) / rows, w = (leftWidth() - 4 * (cols - 1)) / cols;
        for (int k = 0; k < entries.size(); k++) {
            GeoPresets.Entry e = entries.get(k);
            Frequency now = landforms.getOrDefault(e.id(), Frequency.NONE);
            CycleButton<Frequency> b;
            if (e.kind() == GeoPresets.Kind.FREQUENCY) {
                b = CycleButton.<Frequency>builder(GeoSettingsScreen::frequencyName, () -> Frequency.NORMAL)
                        .withValues(Frequency.NONE, Frequency.RARE, Frequency.NORMAL, Frequency.COMMON)
                        .create(x(left, k, rows, w), y(y0, k, rows), w, 20, Component.literal(e.label()), (btn, f) -> set(e.id(), f));
            } else {
                b = CycleButton.<Frequency>builder(f -> Component.literal(f == Frequency.NONE ? "オフ" : "オン"), () -> Frequency.NORMAL)
                        .withValues(Frequency.NONE, Frequency.NORMAL)
                        .create(x(left, k, rows, w), y(y0, k, rows), w, 20, Component.literal(e.label()), (btn, f) -> set(e.id(), f));
                if (now != Frequency.NONE) now = Frequency.NORMAL;
            }
            b.setValue(now);
            addRenderableWidget(b);
        }
    }

    private void set(String id, Frequency f) {
        if (f == Frequency.NONE) landforms.remove(id);
        else landforms.put(id, f);
    }

    private static Component frequencyName(Frequency f) {
        return Component.literal(switch (f) {
            case NONE -> "なし";
            case RARE -> "まれ";
            case NORMAL -> "ふつう";
            case COMMON -> "多い";
        });
    }

    private static int x(int left, int k, int rows, int w) { return left + (k / rows) * (w + 4); }

    private static int y(int y0, int k, int rows) { return y0 + (k % rows) * ROW; }

    // ------------------------------------------------------------------ done / cancel

    private void done() {
        GeoConfigStore.setPending(new GeoConfigStore.Pending(values, landforms));
        GeoWorldSize chosen = size;
        parent.getUiState().updateDimensions((access, dims) -> chosen.apply(access, dims));
        minecraft.gui.setScreen(parent);
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(parent); }

    @Override
    public void removed() {
        if (job != null) job.cancel(true);
        if (texture != null) {
            minecraft.getTextureManager().release(PREVIEW);
            texture = null;
        }
        super.removed();
    }

    // ------------------------------------------------------------------ preview

    private void refreshPreview() {
        if (job != null) job.cancel(true);
        int gen = ++generation;
        String seedText = parent.getUiState().getSeed();
        OptionalLong parsed = WorldOptions.parseSeed(seedText);
        long seed = parsed.orElse(0L);
        previewNote = parsed.isPresent() ? "シード " + seedText : "シードが空欄：作るときに決まるので、ここでは仮のシード 0";
        GeoConfig config = GeoConfig.of(values, landforms);
        job = WORKER.submit(() -> {
            int[] px = GeoPreview.render(seed, config, PREVIEW_PIXELS, PREVIEW_SCALE);
            if (px == null) return;
            minecraft.execute(() -> show(gen, px));
        });
    }

    private void show(int gen, int[] px) {
        if (gen != generation || minecraft.gui.screen() != this) return;
        if (texture == null) {
            texture = new DynamicTexture(() -> "pochimod geo preview", new NativeImage(PREVIEW_PIXELS, PREVIEW_PIXELS, false));
            minecraft.getTextureManager().register(PREVIEW, texture);
        }
        NativeImage img = texture.getPixels();
        for (int j = 0; j < PREVIEW_PIXELS; j++)
            for (int i = 0; i < PREVIEW_PIXELS; i++) img.setPixel(i, j, px[j * PREVIEW_PIXELS + i]);
        texture.upload();
        previewReady = true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        super.extractRenderState(g, mouseX, mouseY, partial);
        g.centeredText(font, title, width / 2, 10, 0xFFFFFFFF);
        int size = previewSize(), px = width - size - 10, py = 32;
        g.fill(px - 1, py - 1, px + size + 1, py + size + 1, 0xFF000000);
        if (previewReady) g.blit(RenderPipelines.GUI_TEXTURED, PREVIEW, px, py, 0f, 0f, size, size, size, size);
        else g.centeredText(font, "計算中…", px + size / 2, py + size / 2 - 4, 0xFFAAAAAA);
        g.text(font, String.format(Locale.ROOT, "%.0f ブロック四方（川とランドフォームは無し）", PREVIEW_PIXELS * PREVIEW_SCALE),
                px, py + size + 4, 0xFFAAAAAA);
        g.text(font, previewNote, px, py + size + 14, 0xFFAAAAAA);
    }

    // ------------------------------------------------------------------ slider

    private final class ParamSlider extends AbstractSliderButton {
        private final GeoPresets.Slider slider;
        private final GeoConfig.Param param;

        ParamSlider(int x, int y, int w, GeoPresets.Slider slider) {
            super(x, y, w, 20, Component.empty(), 0);
            this.slider = slider;
            this.param = GeoPresets.param(slider.name());
            double v = (values.get(slider.name()) - param.min()) / (param.max() - param.min());
            this.value = slider.inverted() ? 1 - v : v;
            updateMessage();
        }

        private double number() {
            double v = slider.inverted() ? 1 - value : value;
            double raw = param.min() + v * (param.max() - param.min());
            double step = step(param.max() - param.min());
            double n = Math.round(Math.round(raw / step) * step * 1e6) / 1e6;     // no 0.15000000000000002 in geo.json
            return Math.max(param.min(), Math.min(param.max(), n));
        }

        /** About a hundredth of the range, rounded to 1, 2 or 5 times a power of ten. */
        private static double step(double range) {
            double s = range / 100, p = Math.pow(10, Math.floor(Math.log10(s)));
            double m = s / p;
            return (m < 1.5 ? 1 : m < 3.5 ? 2 : m < 7.5 ? 5 : 10) * p;
        }

        @Override
        protected void updateMessage() {
            double n = number();
            String shown = Math.abs(n) >= 100 || n == Math.rint(n) ? String.format(Locale.ROOT, "%.0f", n)
                    : String.format(Locale.ROOT, "%.3f", n).replaceAll("0+$", "");
            setMessage(Component.literal(slider.label() + "：" + shown));
        }

        @Override
        protected void applyValue() {
            values.put(slider.name(), number());
            preset = -1;
            refreshPreview();
        }
    }
}
