package me.aleksilassila.litematica.printer.interaction;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;


/** Predicts only the main-hand Efficiency modifier while vanilla computes a printer break. */
public final class HeldToolMiningProgress {
    // In 1.20.1 Player.getDestroySpeed reads Efficiency from the current hand.
    // No delayed mining-efficiency attribute exists to project or wait for.
    float progress(BlockState state, LocalPlayer player, ClientLevel level, BlockPos pos) {
        return state.getDestroyProgress(player, level, pos);
    }

    boolean canStartAfterSelection(BlockState state, LocalPlayer player, ClientLevel level, BlockPos pos) {
        return progress(state, player, level, pos) < 1F;
    }
}
