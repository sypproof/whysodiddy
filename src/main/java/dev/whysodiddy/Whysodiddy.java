package dev.whysodiddy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Whysodiddy implements ClientModInitializer {
    public static KeyBinding menuKey;
    private boolean gaveVision, sprinting;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.whysodiddy.menu",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_ALT,
                KeyBinding.Category.create(Identifier.of("whysodiddy", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        TrialEsp.init();
        HudElementRegistry.addLast(Identifier.of("whysodiddy", "hud"), (ctx, counter) -> hud(ctx));
    }

    private void tick(MinecraftClient mc) {
        while (menuKey.wasPressed()) if (mc.currentScreen == null) mc.setScreen(new MenuScreen());
        if (mc.player == null) { gaveVision = false; return; }
        Config c = Config.get();

        if (c.fullbright && !mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1, 0, false, false, false));
            gaveVision = true;
        } else if (!c.fullbright && gaveVision) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            gaveVision = false;
        }

        if (c.autoSprint) { mc.options.sprintKey.setPressed(true); sprinting = true; }
        else if (sprinting) { mc.options.sprintKey.setPressed(false); sprinting = false; }
    }

    private void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Config c = Config.get();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        int y = 6;
        if (c.infoHud) {
            line(ctx, "FPS " + mc.getCurrentFps(), y, 0xFFFFFFFF); y += 11;
            line(ctx, "XYZ " + mc.player.getBlockPos().toShortString(), y, 0xFFFFFFFF); y += 11;
        }
        if (c.highlighter) {
            int count = 0;
            PlayerEntity nearest = null;
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p == mc.player) continue;
                count++;
                if (nearest == null || p.squaredDistanceTo(mc.player) < nearest.squaredDistanceTo(mc.player)) nearest = p;
            }
            int color = 0xFF000000 | c.color();
            line(ctx, "Players loaded: " + count, y, color);
            if (nearest != null) line(ctx, "Nearest: " + nearest.getBlockPos().toShortString()
                    + " (" + (int) nearest.distanceTo(mc.player) + "m)", y + 11, color);
            y += 22;
        }
        if (c.trialEsp) {
            line(ctx, "Vaults: " + TrialEsp.VAULTS.size(), y, TrialEsp.GOLD);
            line(ctx, "Trial spawners: " + TrialEsp.SPAWNERS.size(), y + 11, TrialEsp.ORANGE);
        }
    }

    private void line(DrawContext ctx, String text, int y, int color) {
        ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, 6, y, color);
    }
}
