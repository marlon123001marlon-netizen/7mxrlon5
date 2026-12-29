package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.function.BooleanSupplier;

public class LootScreen extends BaseScreen {
    public LootScreen(Screen parent) {
        super("Dropped Loot", parent);
    }

    private void toggle(int row, Item icon, String name, BooleanSupplier get, Runnable flip) {
        addRenderableWidget(new FlatButton(left + 20, top + 40 + row * 40, W - 40, 32,
                () -> name + ": " + (get.getAsBoolean() ? "an" : "aus"), flip).icon(Icon.item(icon)));
    }

    @Override
    protected void init() {
        super.init();
        var d = Config.data;
        toggle(0, Items.FEATHER, "2D-Loot aktiv", () -> d.fast, () -> d.fast = !d.fast);
        toggle(1, Items.COAL, "Item-Schatten", () -> d.fastShadows, () -> d.fastShadows = !d.fastShadows);
        toggle(2, Items.PAPER, "Seiten von 2D-Items", () -> d.fastSides, () -> d.fastSides = !d.fastSides);
        toggle(3, Items.GRASS_BLOCK, "3D-Modelle drehen", () -> d.fast3d, () -> d.fast3d = !d.fast3d);
    }
}
