package me.aleksilassila.litematica.printer.mixin.printer.mc;

import me.aleksilassila.litematica.printer.render.Render2D;
import me.aleksilassila.litematica.printer.render.HudVisibilityPolicy;
import me.aleksilassila.litematica.printer.render.ModeSwitchOverlay;
import me.aleksilassila.litematica.printer.render.SchematicProgressHud;
import me.aleksilassila.litematica.printer.utils.render.Render2DUtils;
import me.aleksilassila.litematica.printer.config.Configs;
import me.aleksilassila.litematica.printer.config.ProgressHudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;

import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


import net.minecraft.client.gui.GuiGraphics;

@Mixin(Gui.class)
public abstract class MixinGui {
    // @formatter:off
    @Inject(method = "render", at = @At("TAIL"))

    private void hookRenderHud(GuiGraphics guiGraphics, float f, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        boolean guiHidden = mc.options.hideGui;
        boolean printerHud = !mc.player.isSpectator() && HudVisibilityPolicy.shouldRender(
                Configs.Core.WORK_SWITCH.getBooleanValue(),
                Configs.Core.RENDER_HUD.getBooleanValue(),
                Configs.Core.MISSING_MATERIAL_HUD.getBooleanValue(),
                guiHidden);
        boolean progressHud = !guiHidden && ProgressHudConfig.ENABLED.getBooleanValue();
        if (printerHud || progressHud) {
            Render2DUtils.initGuiGraphics(guiGraphics);
            int width = mc.getWindow().getGuiScaledWidth();
            int height = mc.getWindow().getGuiScaledHeight();
            if (printerHud) Render2D.INSTANCE.render(width, height);
            if (progressHud) SchematicProgressHud.INSTANCE.render(mc, width, height);
        }
        ModeSwitchOverlay.INSTANCE.render(guiGraphics, mc);
    }
    // @formatter:on
}
