package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import de.mxrlon.Totem;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TotemScreen extends BaseScreen {
    public TotemScreen(Screen parent) {
        super("Totem Pop Size", parent);
    }

    @Override
    protected void init() {
        super.init();
        var d = Config.data;
        addRenderableWidget(new Slider(left + 30, top + 36, W - 60, "Pop-Größe (0 = aus)", 0f, 2f, () -> d.popSize, v -> d.popSize = v));
        addRenderableWidget(new Slider(left + 30, top + 64, W - 60, "Höhe", -1f, 1f, () -> d.popY, v -> d.popY = v));
        addRenderableWidget(new Slider(left + 30, top + 92, W - 60, "Seite", -1f, 1f, () -> d.popX, v -> d.popX = v));
        addRenderableWidget(new Slider(left + 30, top + 120, W - 60, "Partikel-Größe", 0.1f, 3f,
                () -> d.particleSize, v -> d.particleSize = v));
        addRenderableWidget(new FlatButton(left + 30, top + 156, W - 60, 22, () -> "Im Spiel testen", () -> {
            var effects = Totem.renderer;
            minecraft.setScreen(null);
            if (effects != null) effects.displayItemActivation(new ItemStack(Items.TOTEM_OF_UNDYING), RandomSource.create());
        }).icon(Icon.item(Items.TOTEM_OF_UNDYING)));
        addRenderableWidget(new FlatButton(left + 30, top + 188, W - 60, 22, () -> "Zurücksetzen", () -> {
            d.popSize = 1f;
            d.popX = 0f;
            d.popY = 0f;
            d.particleSize = 1f;
        }));
    }
}
