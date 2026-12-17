package net.mifort.mixin;

import net.mifort.CameraAnimation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.map.gui.GuiMap;

@Mixin(Minecraft.class)
public class BlockMapOpenMixin {

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void birdeye$handleScreens(Screen screen, CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;

        if (screen instanceof GuiMap) {
            if (CameraAnimation.isAnimating() && mc.screen == null) {
                ci.cancel();
                return;
            }
            CameraAnimation.setSuspended(false);
            return;
        }

        if (!CameraAnimation.isDetached() || CameraAnimation.isAnimating()) {
            return;
        }

        if (screen != null && mc.screen instanceof GuiMap) {
            CameraAnimation.setSuspended(true);
            return;
        }

        if (screen == null && CameraAnimation.isSuspended()) {
            ci.cancel();
            CameraAnimation.restoreMap(mc);
        }
    }
}