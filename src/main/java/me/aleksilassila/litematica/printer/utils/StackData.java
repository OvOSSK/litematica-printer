package me.aleksilassila.litematica.printer.utils;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public final class StackData {
    private StackData() {}

    public static CompoundTag snapshot(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().copy() : new CompoundTag();
    }

    public static ListTag contents(ItemStack stack) {
        var data = stack.getTagElement("BlockEntityTag");
        return data == null || !data.contains("Items", Tag.TAG_LIST)
                ? null : data.getList("Items", Tag.TAG_COMPOUND);
    }

    public static void writeContents(ItemStack stack, List<ItemStack> items) {
        var slots = NonNullList.withSize(items.size(), ItemStack.EMPTY);
        for (int i = 0; i < items.size(); i++) slots.set(i, items.get(i));
        ContainerHelper.saveAllItems(stack.getOrCreateTagElement("BlockEntityTag"), slots, true);
    }

    public static void removeContents(ItemStack stack) {
        var data = stack.getTagElement("BlockEntityTag");
        if (data == null) return;
        data.remove("Items");
        if (data.isEmpty()) stack.removeTagKey("BlockEntityTag");
    }
}
