package net.pochi.pochimod.nutrition;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * バイタルチェック画面
 * 水分と栄養素をカラーバーで視覚的に表示
 */

public class VitalCheckScreen extends Screen {

    // 画面サイズ
    private static final int WINDOW_WIDTH = 256;

    // カラーバーの設定
    private static final int BAR_WIDTH = 200;
    private static final int BAR_HEIGHT = 10;
    private static final int BAR_SPACING = 24;
    private static final int BAR_START_Y = 40;

    // 水分と全栄養素のバーの下に、閉じるボタンが入る高さ
    private static final int WINDOW_HEIGHT = BAR_START_Y + BAR_SPACING * (NutritionType.getTypeCount() + 1) + 20;

    // 色定義
    private static final int BACKGROUND_COLOR = 0xC0101010; // 半透明黒
    private static final int BORDER_COLOR = 0xFF8B8B8B;
    private static final int BAR_BACKGROUND_COLOR = 0xFF3A3A3A;
    private static final int HYDRATION_COLOR = 0xFF55AAFF; // 水色
    // 文字色は ARGB。1.21.6 以降、アルファが 0 の文字は描かれない
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    private final PlayerVitalData vitalData;
    private int leftPos;
    private int topPos;
    private boolean loggedFirstRender;

    public VitalCheckScreen(PlayerVitalData vitalData) {
        super(Component.translatable("gui.pochimod.vital_check.title"));
        this.vitalData = vitalData;
    }

    @Override
    protected void init() {
        super.init();

        // 画面中央に配置
        this.leftPos = (this.width - WINDOW_WIDTH) / 2;
        this.topPos = (this.height - WINDOW_HEIGHT) / 2;
        NutritionDebug.log("[GUI 4/5] VitalCheckScreen#init size={}x{} pos=({}, {})",
                this.width, this.height, leftPos, topPos);
        this.loggedFirstRender = false;

        // 閉じるボタンを追加
        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.pochimod.vital_check.close"),
                button -> this.onClose()
        ).bounds(leftPos + WINDOW_WIDTH / 2 - 50, topPos + WINDOW_HEIGHT - 30, 100, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
        int mouseX = guiGraphics.mouseX(), mouseY = guiGraphics.mouseY();   // 26.4: マウスの位置は GuiGraphicsExtractor が持つ
        // 背景（暗くする・ぼかす）は 1.21.6 以降 Screen#renderWithTooltipAndSubtitles が
        // render の前に描く。ここで renderBackground を呼ぶとぼかしが二重になり、
        // "Can only blur once per frame" で落ちる。
        if (!loggedFirstRender) {
            loggedFirstRender = true;
            NutritionDebug.log("[GUI 4/5] VitalCheckScreen#render 1フレーム目 {}", vitalData);
        }

        // ウィンドウ背景
        renderWindow(guiGraphics);

        // タイトル
        renderTitle(guiGraphics);

        // 水分ゲージ
        renderHydrationBar(guiGraphics);

        // 栄養素バー
        renderNutritionBars(guiGraphics);

        // ボタンなどのウィジェット
        super.extractRenderState(guiGraphics);

        // ホバーテキスト（ツールチップ）
        renderTooltips(guiGraphics, mouseX, mouseY);
    }

    /**
     * ウィンドウ背景を描画
     */
    private void renderWindow(GuiGraphicsExtractor guiGraphics) {
        // 背景
        guiGraphics.fill(leftPos, topPos, leftPos + WINDOW_WIDTH, topPos + WINDOW_HEIGHT, BACKGROUND_COLOR);

        // 枠線
        guiGraphics.fill(leftPos, topPos, leftPos + WINDOW_WIDTH, topPos + 2, BORDER_COLOR); // 上
        guiGraphics.fill(leftPos, topPos + WINDOW_HEIGHT - 2, leftPos + WINDOW_WIDTH, topPos + WINDOW_HEIGHT, BORDER_COLOR); // 下
        guiGraphics.fill(leftPos, topPos, leftPos + 2, topPos + WINDOW_HEIGHT, BORDER_COLOR); // 左
        guiGraphics.fill(leftPos + WINDOW_WIDTH - 2, topPos, leftPos + WINDOW_WIDTH, topPos + WINDOW_HEIGHT, BORDER_COLOR); // 右
    }

    /**
     * タイトルを描画
     */
    private void renderTitle(GuiGraphicsExtractor guiGraphics) {
        Component title = Component.translatable("gui.pochimod.vital_check.title");
        int titleWidth = this.font.width(title);
        int titleX = leftPos + (WINDOW_WIDTH - titleWidth) / 2;
        int titleY = topPos + 15;

        guiGraphics.text(this.font, title, titleX, titleY, TEXT_COLOR, true);
    }

    /**
     * 水分ゲージを描画
     */
    private void renderHydrationBar(GuiGraphicsExtractor guiGraphics) {
        int barX = leftPos + (WINDOW_WIDTH - BAR_WIDTH) / 2;
        int barY = topPos + BAR_START_Y;

        // ラベル
        Component label = Component.translatable("gui.pochimod.vital_check.hydration");
        guiGraphics.text(this.font, label, barX, barY - 12, TEXT_COLOR, false);

        // バー背景
        guiGraphics.fill(barX, barY, barX + BAR_WIDTH, barY + BAR_HEIGHT, BAR_BACKGROUND_COLOR);

        // バー（水分値に応じた長さ）
        int hydration = vitalData.getHydration();
        int filledWidth = (int) ((hydration / (double) PlayerVitalData.MAX_HYDRATION) * BAR_WIDTH);
        guiGraphics.fill(barX, barY, barX + filledWidth, barY + BAR_HEIGHT, HYDRATION_COLOR);

        // 数値表示
        String valueText = hydration + " / " + PlayerVitalData.MAX_HYDRATION;
        int textWidth = this.font.width(valueText);
        int textX = barX + (BAR_WIDTH - textWidth) / 2;
        int textY = barY + (BAR_HEIGHT - 8) / 2;
        guiGraphics.text(this.font, valueText, textX, textY, TEXT_COLOR, true);
    }

    /**
     * 栄養素バーを描画
     */
    private void renderNutritionBars(GuiGraphicsExtractor guiGraphics) {
        int barX = leftPos + (WINDOW_WIDTH - BAR_WIDTH) / 2;
        int startY = topPos + BAR_START_Y + BAR_SPACING;

        NutritionType[] types = NutritionType.getAllTypes();
        for (int i = 0; i < types.length; i++) {
            NutritionType type = types[i];
            int barY = startY + (i * BAR_SPACING);

            renderNutritionBar(guiGraphics, type, barX, barY);
        }
    }

    /**
     * 個別の栄養素バーを描画
     */
    private void renderNutritionBar(GuiGraphicsExtractor guiGraphics, NutritionType type, int x, int y) {
        // ラベル（栄養素名）
        Component label = type.getDisplayName();
        guiGraphics.text(this.font, label, x, y - 12, TEXT_COLOR, false);

        // バー背景
        guiGraphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, BAR_BACKGROUND_COLOR);

        // バー（栄養値に応じた長さ）
        int nutritionValue = vitalData.getNutrition(type);
        int filledWidth = (int) ((nutritionValue / (float) NutritionType.MAX_VALUE) * BAR_WIDTH);
        int barColor = 0xFF000000 | type.getColor();   // 色は RGB なので、不透明にする
        guiGraphics.fill(x, y, x + Math.min(filledWidth, BAR_WIDTH), y + BAR_HEIGHT, barColor);

        // 数値表示
        String valueText = nutritionValue + " / " + NutritionType.MAX_VALUE;
        int textWidth = this.font.width(valueText);
        int textX = x + (BAR_WIDTH - textWidth) / 2;
        int textY = y + (BAR_HEIGHT - 8) / 2;
        guiGraphics.text(this.font, valueText, textX, textY, TEXT_COLOR, true);
    }

    /**
     * ホバー時のツールチップを描画
     */
    private void renderTooltips(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        int barX = leftPos + (WINDOW_WIDTH - BAR_WIDTH) / 2;

        // 水分ゲージのツールチップ
        int hydrationBarY = topPos + BAR_START_Y;
        if (isMouseOver(mouseX, mouseY, barX, hydrationBarY, BAR_WIDTH, BAR_HEIGHT)) {
            guiGraphics.setTooltipForNextFrame(this.font,
                    Component.translatable("gui.pochimod.vital_check.hydration.tooltip"),
                    mouseX, mouseY);
        }

        // 栄養素バーのツールチップ
        int startY = topPos + BAR_START_Y + BAR_SPACING;
        NutritionType[] types = NutritionType.getAllTypes();
        for (int i = 0; i < types.length; i++) {
            NutritionType type = types[i];
            int barY = startY + (i * BAR_SPACING);

            if (isMouseOver(mouseX, mouseY, barX, barY, BAR_WIDTH, BAR_HEIGHT)) {
                String tooltipKey = "gui.pochimod.vital_check.nutrition." + type.getName() + ".tooltip";
                guiGraphics.setTooltipForNextFrame(this.font,
                        Component.translatable(tooltipKey),
                        mouseX, mouseY);
            }
        }
    }

    /**
     * マウスが指定領域上にあるか判定
     */
    private boolean isMouseOver(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    @Override
    public boolean isPauseScreen() {
        // この画面を開いてもゲームを一時停止しない
        return false;
    }
}