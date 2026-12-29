package dev.whysodiddy;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final String[] NAMES = {"Highlighter", "Fullbright", "Auto Sprint", "Info HUD", "Trial ESP"};
    private static final int W = 220, ROW = 26;

    public MenuScreen() { super(Text.literal("Whysodiddy Client")); }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x88000000);
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - 176) / 2; }

    private boolean on(int i) {
        Config c = Config.get();
        return switch (i) { case 0 -> c.highlighter; case 1 -> c.fullbright; case 2 -> c.autoSprint; case 3 -> c.infoHud; default -> c.trialEsp; };
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int x = left(), y = top(), accent = 0xFF000000 | Config.get().color();
        ctx.fill(x, y, x + W, y + 176, 0xF0141620);
        ctx.fill(x, y, x + W, y + 2, accent);
        ctx.drawTextWithShadow(textRenderer, "Whysodiddy Client", x + 10, y + 12, accent);
        for (int i = 0; i < NAMES.length; i++) {
            int ry = y + 32 + i * ROW;
            boolean hover = mx >= x + 6 && mx < x + W - 6 && my >= ry && my < ry + 22;
            ctx.fill(x + 6, ry, x + W - 6, ry + 22, hover ? 0xFF262A3A : 0xFF1C1F2B);
            ctx.drawTextWithShadow(textRenderer, NAMES[i], x + 14, ry + 7, 0xFFFFFFFF);
            if (i == 0) ctx.drawTextWithShadow(textRenderer, "[settings]", x + 108, ry + 7, 0xFFA0A4B8);
            int sx = x + W - 40;
            ctx.fill(sx, ry + 6, sx + 26, ry + 16, on(i) ? accent : 0xFF44475A);
            int knob = on(i) ? sx + 17 : sx + 1;
            ctx.fill(knob, ry + 7, knob + 8, ry + 15, 0xFFFFFFFF);
        }
        super.render(ctx, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int x = left();
        for (int i = 0; i < NAMES.length; i++) {
            int ry = top() + 32 + i * ROW;
            if (mx < x + 6 || mx >= x + W - 6 || my < ry || my >= ry + 22) continue;
            if (i == 0 && (click.button() == 1 || (mx >= x + 104 && mx < x + 170))) {
                client.setScreen(new ColorScreen(this));
                return true;
            }
            Config c = Config.get();
            switch (i) {
                case 0 -> c.highlighter = !c.highlighter;
                case 1 -> c.fullbright = !c.fullbright;
                case 2 -> c.autoSprint = !c.autoSprint;
                case 3 -> c.infoHud = !c.infoHud;
                default -> c.trialEsp = !c.trialEsp;
            }
            c.save();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (Whysodiddy.menuKey.matchesKey(input)) { close(); return true; }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() { return false; }
}
