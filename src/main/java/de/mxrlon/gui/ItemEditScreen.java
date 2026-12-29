package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

public class ItemEditScreen extends BaseScreen {
    private final ItemStack stack;
    private final boolean held;

    public ItemEditScreen(Screen parent, ItemStack stack, boolean held) {
        super(stack.getHoverName().getString(), parent);
        this.stack = stack;
        this.held = held;
    }

    private void slider(int y, String label, Map<String, Float> map) {
        String id = Config.id(stack);
        addRenderableWidget(new Slider(left + 30, top + y, W - 60, label, 0.1f, 5f,
                () -> map.getOrDefault(id, 1f),
                v -> {
                    if (v == 1f) map.remove(id);
                    else map.put(id, v);
                }));
    }

    @Override
    protected void init() {
        super.init();
        var d = Config.data;
        if (held) {
            slider(90, "Haupthand", d.mainHand);
            slider(130, "Nebenhand", d.offHand);
        } else {
            slider(148, "Am Boden", d.dropped);
        }
        addRenderableWidget(new FlatButton(left + 30, top + 184, W - 60, 20, () -> "Zurücksetzen", () -> {
            String id = Config.id(stack);
            if (held) {
                d.mainHand.remove(id);
                d.offHand.remove(id);
            } else {
                d.dropped.remove(id);
            }
        }));
    }

    private void preview(GuiGraphics g, int x, String label, float scale) {
        int w = W / 2 - 18, center = x + w / 2, ground = top + 112;
        Ui.round(g, x, top + 34, w, 108, 8, 0x60000000);
        g.drawString(font, Ui.text(label), x + 6, top + 38, GRAY);
        g.fill(center - 20, ground, center + 20, ground + 24, 0xFF7A5537);
        g.fill(center - 20, ground, center + 20, ground + 8, 0xFF5DA84A);
        g.enableScissor(x, top + 48, x + w, top + 142);
        g.pose().pushMatrix();
        g.pose().translate(center, ground);
        g.pose().scale(scale, scale);
        g.renderItem(stack, -8, -16);
        g.pose().popMatrix();
        g.disableScissor();
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {
        if (held) {
            g.renderItem(stack, left + W / 2 - 8, top + 52);
            return;
        }
        float scale = Config.data.dropped.getOrDefault(Config.id(stack), 1f);
        preview(g, left + 14, "Normal", 1f);
        preview(g, left + W / 2 + 4, String.format(java.util.Locale.ROOT, "Eingestellt · %.0f %%", scale * 100), scale);
    }
}
