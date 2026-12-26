package net.i_no_am.clickcrystals.addon.mixin;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import io.github.itzispyder.clickcrystals.modules.Module;
import net.i_no_am.clickcrystals.addon.module.modules.render.HitColor;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(OverlayTexture.class)
public class MixinOverlayTexture {

    @Inject(method = "getTextureView", at = @At("HEAD"), cancellable = true)
    private void useHitColorOverlay(CallbackInfoReturnable<GpuTextureView> cir) {
        GpuTextureView overlay = Module.get(HitColor.class).getOverlay();
        if (overlay != null) cir.setReturnValue(overlay);
    }
}
