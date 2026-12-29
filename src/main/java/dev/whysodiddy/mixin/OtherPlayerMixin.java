package dev.whysodiddy.mixin;

import dev.whysodiddy.Config;
import net.minecraft.client.network.OtherClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Removes the distance cutoff for drawing other players. */
@Mixin(OtherClientPlayerEntity.class)
public class OtherPlayerMixin {
    @Inject(method = "shouldRender(D)Z", at = @At("HEAD"), cancellable = true)
    private void whysodiddy$anyDistance(double distance, CallbackInfoReturnable<Boolean> cir) {
        if (Config.get().highlighter) cir.setReturnValue(true);
    }
}
