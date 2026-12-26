package net.i_no_am.clickcrystals.addon.module.modules.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import io.github.itzispyder.clickcrystals.events.EventHandler;
import io.github.itzispyder.clickcrystals.events.events.world.ClientTickEndEvent;
import io.github.itzispyder.clickcrystals.modules.ModuleSetting;
import io.github.itzispyder.clickcrystals.modules.settings.SettingSection;
import io.github.itzispyder.clickcrystals.gui.misc.Color;
import io.github.itzispyder.clickcrystals.util.minecraft.PlayerUtils;
import net.i_no_am.clickcrystals.addon.module.AddonListenerModule;
import net.minecraft.util.ARGB;

import java.awt.*;


public class HitColor extends AddonListenerModule {
    public HitColor() {
        super("hit-color", "Recolors the flash an entity shows when it takes a hit");
    }

    private final SettingSection scGeneral = getGeneralSection();
    public final ModuleSetting<Color> color = scGeneral.add(createColorSetting()
            .name("flash-color")
            .description("Color the hit flash is tinted with.")
            .def(0xFF00FFFF)
            .build());

    private GpuTextureView overlay;
    private int overlayColor;

    @Override
    public void onDisable() {
        closeOverlay();
    }

    @EventHandler
    private void onTick(ClientTickEndEvent event) {
        if (!isEnabled() || PlayerUtils.invalid()) return;
        if (overlay != null && overlayColor == argb()) return;

        closeOverlay();
        overlayColor = argb();
        overlay = createOverlay(overlayColor);
    }

    public GpuTextureView getOverlay() {
        return overlay;
    }

    public Color getColor() {
        return color.getVal().withAlpha(255 - color.getVal().getAlpha());
    }

    private void closeOverlay() {
        if (overlay == null) return;
        overlay.close();
        overlay = null;
    }

    // same texture as vanilla's OverlayTexture, with the hit color in the top half
    private static GpuTextureView createOverlay(int hitColor) {
        GpuDevice device = RenderSystem.getDevice();
        GpuTexture texture = device.createTexture(() -> "Hit Color Overlay", GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING, GpuFormat.RGBA8_UNORM, 16, 16, 1, 1);
        GpuTextureView view = device.createTextureView(texture);

        try (NativeImage image = new NativeImage(16, 16, false)) {
            for (int i = 0; i < 16; ++i) {
                for (int j = 0; j < 16; ++j) {
                    if (i < 8) {
                        image.setPixel(j, i, hitColor);
                    } else {
                        int k = (int) ((1.0F - (float) j / 15.0F * 0.75F) * 255.0F);
                        image.setPixel(j, i, ARGB.white(k));
                    }
                }
            }
            image.writeToGpuTexture(device.createCommandEncoder(), texture);
        }

        texture.close(); // freed together with the view
        return view;
    }

    private int argb() {
        int alpha = 255 - color.getVal().getAlpha();
        return (alpha << 24) | (color.getVal().getRed() << 16) | (color.getVal().getGreen() << 8) | color.getVal().getBlue();
    }
}
