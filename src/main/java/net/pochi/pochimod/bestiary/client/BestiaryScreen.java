package net.pochi.pochimod.bestiary.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.attachment.ModAttachments;
import net.pochi.pochimod.bestiary.BestiaryCategory;
import net.pochi.pochimod.bestiary.BestiaryData;
import net.pochi.pochimod.bestiary.BestiaryEntry;
import net.pochi.pochimod.bestiary.BestiaryRegistry;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 動物図鑑の画面（見開き）。
 * <ul>
 *   <li>0 ページ目：目次（登録数と分類ごとの進み具合。分類を押すとその最初のページへ）</li>
 *   <li>1 ページ目から：左に動物の姿、右に説明・能力・落とすもの</li>
 * </ul>
 * まだ見つけていない動物は「？？？」で、姿と説明を隠す。
 * テクスチャは使わず、四角形を塗って本の形を描く。
 */
public class BestiaryScreen extends Screen {

    private static final int BOOK_WIDTH = 312;
    private static final int BOOK_HEIGHT = 196;
    private static final int PAGE_WIDTH = BOOK_WIDTH / 2;
    /** ページの内側の余白 */
    private static final int PAD = 12;

    private static final int COLOR_COVER = 0xFF5B3A1E;
    private static final int COLOR_COVER_EDGE = 0xFF3E2712;
    private static final int COLOR_PAGE = 0xFFF3E9D2;
    private static final int COLOR_PAGE_SHADE = 0xFFE2D4B5;
    private static final int COLOR_TEXT = 0xFF3B2A1A;
    private static final int COLOR_HEADING = 0xFF7A4A1E;
    private static final int COLOR_MUTED = 0xFF8C7A62;
    private static final int COLOR_FRAME = 0xFFE9DCC0;
    private static final int COLOR_FRAME_EDGE = 0xFFB9A57F;

    private final List<BestiaryEntry> entries = BestiaryRegistry.entries();
    private int page;
    private int left;
    private int top;

    private PageButton backButton;
    private PageButton forwardButton;

    /** 今のページに描く動物（作れなかったら null） */
    private LivingEntity displayEntity;
    private int displayEntityPage = -1;

    /** 目次で、分類の行がある範囲（クリック判定用） */
    private final List<CategoryRow> categoryRows = new ArrayList<>();

    private record CategoryRow(BestiaryCategory category, int x1, int y1, int x2, int y2) {}

    public BestiaryScreen(int page) {
        super(Component.translatable("gui.pochimod.bestiary.title"));
        this.page = page;
    }

    private int pageCount() {
        return entries.size() + 1;
    }

    @Override
    protected void init() {
        super.init();
        this.left = (this.width - BOOK_WIDTH) / 2;
        this.top = (this.height - BOOK_HEIGHT) / 2;
        this.page = Math.clamp(page, 0, pageCount() - 1);

        this.backButton = this.addRenderableWidget(new PageButton(left + 10, top + BOOK_HEIGHT - 20,
                false, button -> turnPage(-1), true));
        this.forwardButton = this.addRenderableWidget(new PageButton(left + BOOK_WIDTH - 33, top + BOOK_HEIGHT - 20,
                true, button -> turnPage(1), true));
        updateButtons();
    }

    private void turnPage(int delta) {
        setPage(page + delta);
    }

    private void setPage(int newPage) {
        this.page = Math.clamp(newPage, 0, pageCount() - 1);
        BestiaryClient.lastPage = this.page;
        updateButtons();
    }

    private void updateButtons() {
        if (backButton != null) backButton.setVisible(page > 0);
        if (forwardButton != null) forwardButton.setVisible(page < pageCount() - 1);
    }

    private BestiaryData data() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null ? mc.player.getData(ModAttachments.BESTIARY) : new BestiaryData();
    }

    // ---- 操作 ----

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (super.keyPressed(event)) return true;
        switch (event.key()) {
            case InputConstants.KEY_LEFT, InputConstants.KEY_PAGEUP, InputConstants.KEY_A -> {
                turnPage(-1);
                return true;
            }
            case InputConstants.KEY_RIGHT, InputConstants.KEY_PAGEDOWN, InputConstants.KEY_D -> {
                turnPage(1);
                return true;
            }
            case InputConstants.KEY_HOME -> {
                setPage(0);
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0) {
            turnPage(scrollY > 0 ? -1 : 1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (page == 0 && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            for (CategoryRow row : categoryRows) {
                if (event.x() >= row.x1 && event.x() < row.x2 && event.y() >= row.y1 && event.y() < row.y2) {
                    jumpToCategory(row.category);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void jumpToCategory(BestiaryCategory category) {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).category() == category) {
                setPage(i + 1);
                return;
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ---- 描画 ----

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int mouseX = g.mouseX(), mouseY = g.mouseY();   // 26.4: マウスの位置は GuiGraphicsExtractor が持つ
        // 背景のぼかしは render の前に描かれる（VitalCheckScreen と同じ。ここで renderBackground を呼ばない）
        renderBook(g);

        BestiaryData data = data();
        if (page == 0) {
            renderContents(g, data, mouseX, mouseY);
        } else {
            BestiaryEntry entry = entries.get(page - 1);
            boolean discovered = data.isDiscovered(entry.id());
            renderEntryLeft(g, entry, discovered, mouseX, mouseY);
            renderEntryRight(g, entry, discovered, mouseX, mouseY);
        }

        // ページ番号
        String pageText = (page + 1) + " / " + pageCount();
        g.text(this.font, pageText, left + BOOK_WIDTH / 2 - this.font.width(pageText) / 2,
                top + BOOK_HEIGHT - 14, COLOR_MUTED, false);

        super.extractRenderState(g);
    }

    private void renderBook(GuiGraphicsExtractor g) {
        // 表紙
        g.fill(left - 7, top - 7, left + BOOK_WIDTH + 7, top + BOOK_HEIGHT + 7, COLOR_COVER_EDGE);
        g.fill(left - 5, top - 5, left + BOOK_WIDTH + 5, top + BOOK_HEIGHT + 5, COLOR_COVER);
        // 紙
        g.fill(left, top, left + PAGE_WIDTH - 1, top + BOOK_HEIGHT, COLOR_PAGE);
        g.fill(left + PAGE_WIDTH + 1, top, left + BOOK_WIDTH, top + BOOK_HEIGHT, COLOR_PAGE);
        // のど（中央の影）
        int mid = left + PAGE_WIDTH;
        g.fill(mid - 6, top, mid - 1, top + BOOK_HEIGHT, COLOR_PAGE_SHADE);
        g.fill(mid + 1, top, mid + 6, top + BOOK_HEIGHT, COLOR_PAGE_SHADE);
        g.fill(mid - 1, top, mid + 1, top + BOOK_HEIGHT, COLOR_COVER_EDGE);
    }

    // ---- 目次 ----

    private void renderContents(GuiGraphicsExtractor g, BestiaryData data, int mouseX, int mouseY) {
        categoryRows.clear();
        int x = left + PAD;
        int width = PAGE_WIDTH - PAD * 2;
        int y = top + PAD;

        drawCentered(g, this.title, left + PAGE_WIDTH / 2, y, COLOR_HEADING);
        y += 16;

        int have = data.count();
        int total = BestiaryRegistry.size();
        Component progress = Component.translatable("gui.pochimod.bestiary.progress", have, total);
        drawCentered(g, progress, left + PAGE_WIDTH / 2, y, COLOR_TEXT);
        y += 12;
        drawBar(g, x, y, width, 5, total == 0 ? 0 : (float) have / total, 0xFF8B5A2B);
        y += 14;

        Map<BestiaryCategory, Integer> haveByCategory = data.countsByCategory();
        Map<BestiaryCategory, Integer> totalByCategory = BestiaryRegistry.countsByCategory();
        for (BestiaryCategory category : BestiaryCategory.values()) {
            int catHave = haveByCategory.get(category);
            int catTotal = totalByCategory.get(category);
            int rowTop = y - 2;
            int rowBottom = y + 18;
            boolean hovered = mouseX >= x && mouseX < x + width && mouseY >= rowTop && mouseY < rowBottom;
            if (hovered) g.fill(x - 3, rowTop, x + width + 3, rowBottom, COLOR_PAGE_SHADE);

            g.text(this.font, category.displayName(), x, y, category.color(), false);
            String count = catHave + " / " + catTotal;
            g.text(this.font, count, x + width - this.font.width(count), y, COLOR_TEXT, false);
            drawBar(g, x, y + 11, width, 3, catTotal == 0 ? 0 : (float) catHave / catTotal, category.color());

            categoryRows.add(new CategoryRow(category, x - 3, rowTop, x + width + 3, rowBottom));
            y += 22;
        }

        // 右ページ：使い方
        int rx = left + PAGE_WIDTH + PAD;
        int ry = top + PAD;
        drawCentered(g, Component.translatable("gui.pochimod.bestiary.howto.title"),
                left + PAGE_WIDTH + PAGE_WIDTH / 2, ry, COLOR_HEADING);
        ry += 16;
        drawWrapped(g, Component.translatable("gui.pochimod.bestiary.howto"), rx, ry, width,
                top + BOOK_HEIGHT - 24 - ry, COLOR_TEXT);
    }

    private void drawBar(GuiGraphicsExtractor g, int x, int y, int width, int height, float ratio, int color) {
        g.fill(x, y, x + width, y + height, COLOR_FRAME_EDGE);
        int filled = Math.round((width - 2) * Math.clamp(ratio, 0f, 1f));
        if (filled > 0) g.fill(x + 1, y + 1, x + 1 + filled, y + height - 1, color);
    }

    // ---- 動物のページ ----

    private void renderEntryLeft(GuiGraphicsExtractor g, BestiaryEntry entry, boolean discovered, int mouseX, int mouseY) {
        int x = left + PAD;
        int width = PAGE_WIDTH - PAD * 2;
        int y = top + PAD;

        // 番号と分類
        g.text(this.font, String.format("No.%03d", page), x, y, COLOR_MUTED, false);
        Component category = entry.category().displayName();
        g.text(this.font, category, x + width - this.font.width(category), y, entry.category().color(), false);
        y += 14;

        // 名前
        Component name = discovered ? entry.type().get().getDescription()
                : Component.translatable("gui.pochimod.bestiary.unknown");
        drawCentered(g, name, left + PAGE_WIDTH / 2, y, COLOR_TEXT);
        y += 14;

        // 姿の枠
        int boxX1 = x;
        int boxY1 = y;
        int boxX2 = x + width;
        int boxY2 = top + BOOK_HEIGHT - 26;
        g.fill(boxX1, boxY1, boxX2, boxY2, COLOR_FRAME_EDGE);
        g.fill(boxX1 + 1, boxY1 + 1, boxX2 - 1, boxY2 - 1, COLOR_FRAME);

        if (!discovered) {
            int cy = (boxY1 + boxY2) / 2;
            drawCentered(g, Component.literal("?"), (boxX1 + boxX2) / 2, cy - 12, COLOR_MUTED);
            drawCentered(g, Component.translatable("gui.pochimod.bestiary.not_found"), (boxX1 + boxX2) / 2, cy + 2, COLOR_MUTED);
            return;
        }

        LivingEntity living = entityFor(entry);
        if (living == null) {
            drawCentered(g, Component.translatable("gui.pochimod.bestiary.no_preview"),
                    (boxX1 + boxX2) / 2, (boxY1 + boxY2) / 2, COLOR_MUTED);
            return;
        }

        int innerW = boxX2 - boxX1 - 8;
        int innerH = boxY2 - boxY1 - 8;
        float w = Math.max(living.getBbWidth(), 0.3F);
        float h = Math.max(living.getBbHeight(), 0.3F);
        int scale = (int) Math.min(innerH * 0.8F / h, innerW * 0.8F / w);
        scale = Math.clamp(scale, 6, 70);
        try {
            // 26.4: マウスの位置は g から取られる
            EntityPortraitWidget.extractEntityInInventoryFollowsMouse(g, boxX1 + 4, boxY1 + 4, boxX2 - 4, boxY2 - 4,
                    scale, 0.0625F, living);
        } catch (RuntimeException e) {
            // 描けない動物があっても、図鑑は閉じずに文字で知らせる
            PochiMod.LOGGER.warn("図鑑で {} を描けませんでした", entry.id(), e);
            displayEntity = null;
        }
    }

    private void renderEntryRight(GuiGraphicsExtractor g, BestiaryEntry entry, boolean discovered, int mouseX, int mouseY) {
        int x = left + PAGE_WIDTH + PAD;
        int width = PAGE_WIDTH - PAD * 2;
        int y = top + PAD;
        int bottom = top + BOOK_HEIGHT - 22;

        if (!discovered) {
            g.text(this.font, Component.translatable("gui.pochimod.bestiary.description"), x, y, COLOR_HEADING, false);
            y += 12;
            drawWrapped(g, Component.translatable("gui.pochimod.bestiary.locked"), x, y, width, bottom - y, COLOR_MUTED);
            return;
        }

        List<ItemStack> drops = entry.dropStacks();
        // 落とすものの欄（見出し + アイコン1列）を下に取っておく
        int dropsHeight = 12 + 18;
        int textBottom = bottom - dropsHeight - 4;

        Component description = Component.translatable(entry.descriptionKey());
        Component ability = Component.translatable(entry.abilityKey());

        // 説明と能力が収まるよう、必要なら文字を縮める
        float scale = fitScale(description, ability, width, textBottom - y);

        g.text(this.font, Component.translatable("gui.pochimod.bestiary.description"), x, y, COLOR_HEADING, false);
        y += 11;
        y = drawScaledLines(g, description, x, y, width, scale, COLOR_TEXT);
        y += 4;
        g.text(this.font, Component.translatable("gui.pochimod.bestiary.ability"), x, y, COLOR_HEADING, false);
        y += 11;
        drawScaledLines(g, ability, x, y, width, scale, COLOR_TEXT);

        // 落とすもの
        int dy = bottom - dropsHeight;
        g.text(this.font, Component.translatable("gui.pochimod.bestiary.drops"), x, dy, COLOR_HEADING, false);
        dy += 11;
        if (drops.isEmpty()) {
            g.text(this.font, Component.translatable("gui.pochimod.bestiary.drops.none"), x, dy + 4, COLOR_MUTED, false);
        } else {
            int ix = x;
            for (ItemStack stack : drops) {
                g.fill(ix, dy, ix + 18, dy + 18, COLOR_FRAME_EDGE);
                g.fill(ix + 1, dy + 1, ix + 17, dy + 17, COLOR_FRAME);
                g.item(stack, ix + 1, dy + 1);
                if (mouseX >= ix && mouseX < ix + 18 && mouseY >= dy && mouseY < dy + 18) {
                    g.setTooltipForNextFrame(this.font, stack, mouseX, mouseY);
                }
                ix += 20;
            }
        }
    }

    /** 説明と能力が高さに収まる文字の大きさ */
    private float fitScale(Component a, Component b, int width, int height) {
        for (float s : new float[]{1.0F, 0.9F, 0.8F, 0.7F}) {
            int lines = this.font.split(a, (int) (width / s)).size() + this.font.split(b, (int) (width / s)).size();
            int lineH = Math.round(this.font.lineHeight * s) + 1;
            // 見出し2つ（11 ずつ）と間（4）
            if (lines * lineH + 26 <= height) return s;
        }
        return 0.7F;
    }

    /** 折り返して縮めて描き、次の行の y を返す */
    private int drawScaledLines(GuiGraphicsExtractor g, Component text, int x, int y, int width, float scale, int color) {
        List<FormattedCharSequence> lines = this.font.split(text, (int) (width / scale));
        int lineH = Math.round(this.font.lineHeight * scale) + 1;
        for (FormattedCharSequence line : lines) {
            g.pose().pushMatrix();
            g.pose().translate(x, y);
            g.pose().scale(scale, scale);
            g.text(this.font, line, 0, 0, color, false);
            g.pose().popMatrix();
            y += lineH;
        }
        return y;
    }

    private void drawWrapped(GuiGraphicsExtractor g, Component text, int x, int y, int width, int maxHeight, int color) {
        int lineH = this.font.lineHeight + 1;
        int maxLines = Math.max(1, maxHeight / lineH);
        List<FormattedCharSequence> lines = this.font.split(text, width);
        for (int i = 0; i < lines.size() && i < maxLines; i++) {
            g.text(this.font, lines.get(i), x, y + i * lineH, color, false);
        }
    }

    private void drawCentered(GuiGraphicsExtractor g, Component text, int centerX, int y, int color) {
        g.text(this.font, text, centerX - this.font.width(text) / 2, y, color, false);
    }

    /** そのページの動物を作る（ページが変わったときだけ作り直す） */
    private LivingEntity entityFor(BestiaryEntry entry) {
        if (displayEntityPage == page) return displayEntity;
        displayEntityPage = page;
        displayEntity = null;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        try {
            Entity entity = entry.type().get().create(mc.level, EntitySpawnReason.LOAD);
            // 26.3 から ID の無いエンティティは描けない（getId が例外）。世界に出さない見本なので負の ID を付ける
            if (entity != null) entity.setId(-1 - page);
            if (entity instanceof LivingEntity living) {
                displayEntity = living;
            }
        } catch (RuntimeException e) {
            PochiMod.LOGGER.warn("図鑑用に {} を作れませんでした", entry.id(), e);
        }
        return displayEntity;
    }
}
