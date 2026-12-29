package de.mxrlon.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

public class Ui {
    private static final Style FONT = Style.EMPTY.withFont(
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("mxrlon", "ui")));

    public static Component text(String text) {
        return Component.literal(text).withStyle(FONT);
    }

    public static void round(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        float s = (float) net.minecraft.client.Minecraft.getInstance().getWindow().getGuiScale();
        int px = Math.round(x * s), py = Math.round(y * s), pw = Math.round(w * s), ph = Math.round(h * s);
        int pr = Math.min(Math.round(r * s), Math.min(pw, ph) / 2);
        g.pose().pushMatrix();
        g.pose().scale(1f / s, 1f / s);
        for (int i = 0; i < pr; i++) {
            double d = pr - i - 0.5;
            double inset = pr - Math.sqrt((double) pr * pr - d * d);
            int in = (int) Math.ceil(inset);
            int edge = (color & 0xFFFFFF) | ((int) ((color >>> 24) * (in - inset)) << 24);
            for (int row : new int[]{py + i, py + ph - i - 1}) {
                g.fill(px + in, row, px + pw - in, row + 1, color);
                if (in > 0 && (edge >>> 24) > 0) {
                    g.fill(px + in - 1, row, px + in, row + 1, edge);
                    g.fill(px + pw - in, row, px + pw - in + 1, row + 1, edge);
                }
            }
        }
        g.fill(px, py + pr, px + pw, py + ph - pr, color);
        g.pose().popMatrix();
    }
}
