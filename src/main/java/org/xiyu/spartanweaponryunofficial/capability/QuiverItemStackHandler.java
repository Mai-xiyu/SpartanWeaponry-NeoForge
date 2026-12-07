package org.xiyu.spartanweaponryunofficial.capability;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.xiyu.spartanweaponryunofficial.item.QuiverBaseItem;
import org.xiyu.spartanweaponryunofficial.util.ItemStackDataHelper;

public class QuiverItemStackHandler extends ItemStackHandler implements IQuiverItemHandler {
    private final ItemStack quiverStack;

    public QuiverItemStackHandler(ItemStack stack, int size) {
        super(size);
        this.quiverStack = stack;
        CompoundTag tag = ItemStackDataHelper.getTag(stack).getCompoundOrEmpty(QuiverBaseItem.NBT_AMMO);
        if (!tag.isEmpty()) this.loadAmmo(tag);
    }

    public void loadAmmo(CompoundTag tag) {
        int slotCount = this.getSlots();
        this.stacks = NonNullList.withSize(slotCount, ItemStack.EMPTY);
        boolean[] occupied = new boolean[slotCount];
        ListTag items = tag.getListOrEmpty("Items");
        for (int itemIndex = 0; itemIndex < items.size(); itemIndex++) {
            CompoundTag entry = items.getCompoundOrEmpty(itemIndex);
            int slot = entry.getIntOr("Slot", -1);
            if (slot < 0 || slot >= slotCount || occupied[slot]) continue;
            ItemStack.OPTIONAL_CODEC.parse(getRegistryAccess().createSerializationContext(NbtOps.INSTANCE), entry)
                    .result().filter(item -> !item.isEmpty()).ifPresent(item -> {
                        occupied[slot] = true;
                        this.stacks.set(slot, item);
                    });
        }
        this.onLoad();
    }

    /**
     * Resizes the stack list to the specified size. NOTE: If reducing the size of the stack list, any items over the specified size will be LOST
     *
     */
    public void resize(int size) {
        NonNullList<ItemStack> newStacks = NonNullList.withSize(size, ItemStack.EMPTY);

        for (int i = 0; i < newStacks.size(); i++) {
            if (i < this.stacks.size())
                newStacks.set(i, this.stacks.get(i));
        }
        this.stacks = newStacks;
        this.syncToStack();
    }

    @Override
    protected void onContentsChanged(int slot) {
        this.syncToStack();
    }

    private void syncToStack() {
        ItemStackDataHelper.updateTag(this.quiverStack, tag -> {
            TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, getRegistryAccess());
            this.serialize(output);
            tag.put(QuiverBaseItem.NBT_AMMO, output.buildResult());
        });
    }

    private static RegistryAccess getRegistryAccess() {
        return RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.stacks) {
            if (!stack.isEmpty())
                return false;
        }
        return true;
    }
}
