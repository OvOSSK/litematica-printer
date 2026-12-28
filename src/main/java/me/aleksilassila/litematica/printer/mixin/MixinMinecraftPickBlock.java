package me.aleksilassila.litematica.printer.mixin;

import me.aleksilassila.litematica.printer.utils.mods.QuickShulkerBridge;
import me.aleksilassila.litematica.printer.integration.inventory.ManualEasyPlace;
import me.aleksilassila.litematica.printer.utils.mods.TakeItOutUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

@Environment(EnvType.CLIENT)
// Priority rationale: Printer must serialize a missing-item pick request before Take It Out's
// default-priority HEAD hook can independently dispatch the same request a second time.
@Mixin(value = Minecraft.class, priority = 900)
public abstract class MixinMinecraftPickBlock {

    @Inject(method = "pickBlock", at = @At("HEAD"), cancellable = true)
    private void litematica_printer$pickRealBlock(CallbackInfo ci) {
        ManualEasyPlace.cancel();
        Minecraft client = (Minecraft) (Object) this;
        if (client.level == null || client.gameMode == null
                || client.player == null
                || client.player.getAbilities().instabuild || client.player.isSpectator()
                || !(client.hitResult instanceof BlockHitResult hitResult)
                || hitResult.getType() != HitResult.Type.BLOCK) {
            return;
        }
        var pos = hitResult.getBlockPos();
        var picked = client.level.getBlockState(pos).getBlock().getCloneItemStack(client.level, pos, client.level.getBlockState(pos));
        if (QuickShulkerBridge.handleRealPickBlock(client, picked)) {
            ci.cancel();
        } else if (TakeItOutUtils.isLoaded() && (!TakeItOutUtils.canNativePickBlock()
                || picked.hasTag() || QuickShulkerBridge.protectsStoredCounterpart(picked))) {
            // Older native TIO hooks send without checking the server channel or item components.
            int slot = client.player.getInventory().findSlotMatchingItem(picked);
            if (slot < 0) return;
            if (slot < 9) client.player.getInventory().selected = slot;
            else client.gameMode.handlePickItem(slot);
            ci.cancel();
        }
    }

}
