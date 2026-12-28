package me.aleksilassila.litematica.printer.integration.quickshulker;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;

/** Sends a click without predicting it locally, so changed slots are returned by the server. */
public final class QuickShulkerClicks {
    private static final int FULL_SYNC_STATE_ID = -1;

    private QuickShulkerClicks() { }

    public static void send(AbstractContainerMenu menu, int slot, int button, ClickType type) {
        send(menu, menu.getStateId(), slot, button, type);
    }

    public static void requestFullSync(AbstractContainerMenu menu) {
        // Slot -1 PICKUP is a vanilla no-op (unlike -999, which drops the cursor).
        // Revisions are 0..32767. A mismatch forces a full authoritative snapshot.
        send(menu, FULL_SYNC_STATE_ID, -1, 0, ClickType.PICKUP);
    }

    /** One click and one authoritative full reply, avoiding a second in-flight snapshot request. */
    public static void sendWithFullSync(AbstractContainerMenu menu, int slot, int button, ClickType type) {
        send(menu, FULL_SYNC_STATE_ID, slot, button, type);
    }

    /** Report the simulated result of an ordinary PICKUP without mutating the local menu. */
    public static void sendPlannedPickup(AbstractContainerMenu menu, int slot, int button,
                                         ItemStack slotAfter, ItemStack cursorAfter) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) return;
        var changed = new Int2ObjectOpenHashMap<ItemStack>(1);
        changed.put(slot, slotAfter.copy());
        connection.send(new ServerboundContainerClickPacket(menu.containerId, menu.getStateId(),
                (short) slot, (byte) button, ClickType.PICKUP, cursorAfter.copy(), changed));
    }

    static void sendPlannedSwap(AbstractContainerMenu menu, int slot, int handSlot, int button,
                                ItemStack slotAfter, ItemStack handAfter, boolean fullSync) {
        var connection = Minecraft.getInstance().getConnection();
        var changed = new Int2ObjectOpenHashMap<ItemStack>(2);
        changed.put(slot, slotAfter.copy());
        changed.put(handSlot, handAfter.copy());
        int stateId = fullSync ? FULL_SYNC_STATE_ID : menu.getStateId();
        connection.send(new ServerboundContainerClickPacket(menu.containerId, stateId,
                (short) slot, (byte) button, ClickType.SWAP, ItemStack.EMPTY.copy(), changed));
    }

    private static void send(AbstractContainerMenu menu, int stateId, int slot, int button, ClickType type) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) return;
        connection.send(new ServerboundContainerClickPacket(menu.containerId, stateId,
                slot, button, type, menu.getCarried().copy(), new Int2ObjectOpenHashMap<>()));
    }
}
