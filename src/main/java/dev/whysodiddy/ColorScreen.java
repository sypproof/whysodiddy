package dev.whysodiddy;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import java.util.function.Consumer;

public class ColorScreen extends Screen {
    private final Screen parent;

    public ColorScreen(Screen parent) {
        super(Text.literal("Highlighter Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config c = Config.get();
        int x = width / 2 - 100, y = height / 2 - 60;
        slider(x, y, "Hue", c.hue, v -> c.hue = v);
        slider(x, y + 24, "Saturation", c.saturation, v -> c.saturation = v);
        slider(x, y + 48, "Brightness", c.brightness, v -> c.brightness = v);
        addDrawableChild(ButtonWidget.builder(aurora(), b -> {
            c.aurora = !c.aurora;
            b.setMessage(aurora());
        }).dimensions(x, y + 72, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(x, y + 120, 200, 20).build());
    }

    private Text aurora() { return Text.literal("Aurora shimmer: " + (Config.get().aurora ? "ON" : "OFF")); }

    private void slider(int x, int y, String name, float start, Consumer<Float> set) {
        addDrawableChild(new SliderWidget(x, y, 200, 20, Text.empty(), start) {
            { updateMessage(); }
            @Override protected void updateMessage() { setMessage(Text.literal(name + ": " + (int) (value * 100) + "%")); }
            @Override protected void applyValue() { set.accept((float) value); }
        });
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0xC0101218);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 78, 0xFFFFFFFF);
        ctx.fill(width / 2 - 100, height / 2 + 38, width / 2 + 100, height / 2 + 52, 0xFF000000 | Config.get().color());
    }

    @Override
    public void close() {
        Config.get().save();
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
