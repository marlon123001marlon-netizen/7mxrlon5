package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Util;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

public abstract class BaseScreen extends Screen {
    static final int WHITE = 0xFFFFFFFF, GRAY = 0xFFAFAFBE;
    static final int W = 380, H = 228;
    protected final Screen parent;
    protected int left, top;
    private final String heading;
    private long opened = Util.getMillis();

    protected BaseScreen(String title, Screen parent) {
        super(Ui.text(title));
        this.heading = title;
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = (width - W - 34) / 2 + 34;
        top = (height - H) / 2;
        nav(0, Icon.item(Items.COMPASS), "Start", () -> new MainScreen());
        nav(1, Icon.LOCK, "Drop-Schutz", () -> new ProtectionScreen(new MainScreen()));
        nav(2, Icon.item(Items.ELYTRA), "Dropped Loot", () -> new LootScreen(new MainScreen()));
        nav(3, Icon.HAND, "Hand-Items", () -> new ItemListScreen(new MainScreen(), ItemListScreen.Mode.HELD));
        nav(4, Icon.item(Items.END_CRYSTAL), "Boden-Items",
                () -> new ItemListScreen(new MainScreen(), ItemListScreen.Mode.DROPPED));
        nav(5, Icon.item(Items.CHEST), "Inventory Save", () -> new KitScreen(new MainScreen()));
        nav(6, Icon.item(Items.SPYGLASS), "InvSee Summary",
                () -> new ItemListScreen(new MainScreen(), ItemListScreen.Mode.SUMMARY));
        nav(7, Icon.item(Items.PAINTING), "Themes", () -> new ThemeScreen(new MainScreen()));
        nav(8, Icon.item(Items.TOTEM_OF_UNDYING), "Totem Pop", () -> new TotemScreen(new MainScreen()));
        if (parent != null) {
            addRenderableWidget(new FlatButton(left + W - 26, top + 8, 18, 18, () -> "<",
                    () -> minecraft.setScreen(parent)));
        }
    }

    private void nav(int row, Icon icon, String name, Supplier<Screen> target) {
        FlatButton button = new FlatButton(left - 32, top + 5 + row * 24, 26, 22, () -> "",
                () -> minecraft.setScreen(target.get())).icon(icon);
        button.setTooltip(Tooltip.create(Ui.text(name)));
        addRenderableWidget(button);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Theme theme = Theme.current();
        float t = Math.min(1f, (Util.getMillis() - opened) / 180f);
        float ease = 1f - (1f - t) * (1f - t) * (1f - t);
        g.pose().pushMatrix();
        g.pose().translate(0f, (1f - ease) * 10f);
        for (int[] box : new int[][]{{left - 36, 34}, {left, W}}) {
            Ui.round(g, box[0] - 1, top - 1, box[1] + 2, H + 2, 11, (theme.accent() & 0xFFFFFF) | 0x70000000);
            Ui.round(g, box[0], top, box[1], H, 10, theme.panel());
        }
        long now = Util.getMillis();
        int effect = Config.data.effect;
        if (effect == 0) effect = theme.festive() ? 1 : 2;
        for (int i = 0; effect != 5 && i < 40; i++) {
            int px = left + 6 + (i * 97) % (W - 16) + (int) (Math.sin(now / 700.0 + i) * 3);
            int move = (int) ((now / (30 + i % 5 * 8) + i * 47L) % (H - 12));
            int py = effect == 4 ? top + H - 8 - move : top + 4 + move;
            int tint = theme.accent() & 0xFFFFFF;
            if (effect == 1) Ui.round(g, px, py, 2 + i % 2, 2 + i % 2, 2, 0xA0FFFFFF);
            else if (effect == 2) Ui.round(g, px, py, 4, 3, 2, tint | 0x70000000);
            else if (effect == 3) {
                int a = (int) (90 + 80 * Math.sin(now / 300.0 + i)) << 24;
                int sy = top + 6 + (i * 53) % (H - 14);
                g.fill(px - 2, sy, px + 3, sy + 1, a | 0xFFFFFF);
                g.fill(px, sy - 2, px + 1, sy + 3, a | 0xFFFFFF);
            } else Ui.round(g, px, py, 3 + i % 4, 3 + i % 4, 4, tint | 0x50000000);
        }
        if (theme.festive()) {
            int[] lights = {0xFFFF4B4B, 0xFF4BE06A, 0xFFFFD24A, 0xFF5AB0FF};
            for (int i = 0; i < 30; i++) {
                int bulb = (int) (now / 450 + i) % 4;
                Ui.round(g, left + 12 + i * 12, top - 1 + i % 2 * 2, 4, 5, 2, lights[bulb]);
            }
        }
        g.drawString(font, title, left + 14, top + 13, WHITE);
        Ui.round(g, left + 14, top + 27, font.width(title), 2, 1, theme.accent());
        super.render(g, mouseX, mouseY, delta);
        renderContent(g, mouseX, mouseY);
        g.pose().popMatrix();
    }

    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {}

    protected String heading() { return heading; }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public void added() {
        super.added();
        opened = Util.getMillis();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
