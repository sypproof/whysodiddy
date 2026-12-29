package dev.whysodiddy.mixin;

import dev.whysodiddy.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void whysodiddy$outline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Config.get().highlighter && entity instanceof PlayerEntity
                && entity != MinecraftClient.getInstance().player) cir.setReturnValue(true);
    }
}
