package de.mxrlon.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class Slider extends AbstractWidget {
    private final String label;
    private final float min, max;
    private final Supplier<Float> get;
    private final Consumer<Float> set;

    public Slider(int x, int y, int w, String label, float min, float max, Supplier<Float> get, Consumer<Float> set) {
        super(x, y, w, 22, Component.literal(label));
        this.label = label;
        this.min = min;
        this.max = max;
        this.get = get;
        this.set = set;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        float value = get.get();
        int filled = Math.round((value - min) / (max - min) * width);
        g.drawString(Minecraft.getInstance().font, Ui.text(label + ": " + String.format(Locale.ROOT, "%.1fx", value)),
                getX(), getY() + 2, BaseScreen.GRAY);
        g.fill(getX(), getY() + 15, getX() + width, getY() + 19, 0xFF33333F);
        g.fill(getX(), getY() + 15, getX() + filled, getY() + 19, Theme.current().accent());
        g.fill(getX() + filled - 2, getY() + 12, getX() + filled + 2, getY() + 22, BaseScreen.WHITE);
    }

    private void update(double mouseX) {
        float part = (float) Math.clamp((mouseX - getX()) / width, 0.0, 1.0);
        set.accept(Math.round((min + part * (max - min)) * 10f) / 10f);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        update(event.x());
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        update(event.x());
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
