package org.xiyu.spartanweaponryunofficial.capability;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.xiyu.spartanweaponryunofficial.item.QuiverBaseItem;
import org.xiyu.spartanweaponryunofficial.util.ItemStackDataHelper;

public class QuiverItemStackHandler extends ItemStackHandler implements IQuiverItemHandler {
    private final ItemStack quiverStack;
    // What the stack held when this handler last read or wrote it.
    private CustomData knownData;
    private CompoundTag knownAmmo = new CompoundTag();

    public QuiverItemStackHandler(ItemStack stack, int size) {
        super(size);
        this.quiverStack = stack;
        this.refresh();
    }

    /**
     * Every capability lookup makes its own handler, so another one may have changed the ammo saved on the stack.
     * Reads it again when that happened.
     */
    private void refresh() {
        CustomData data = this.quiverStack.get(DataComponents.CUSTOM_DATA);
        if (data == this.knownData) return;
        this.knownData = data;
        CompoundTag ammo = ItemStackDataHelper.getTag(this.quiverStack).getCompoundOrEmpty(QuiverBaseItem.NBT_AMMO);
        if (ammo.equals(this.knownAmmo)) return;
        this.loadAmmo(ammo);
        this.knownAmmo = ammo.copy();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        this.refresh();
        return super.getStackInSlot(slot);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        this.refresh();
        super.setStackInSlot(slot, stack);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        this.refresh();
        return super.insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        this.refresh();
        return super.extractItem(slot, amount, simulate);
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
        this.refresh();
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
            CompoundTag ammo = output.buildResult();
            tag.put(QuiverBaseItem.NBT_AMMO, ammo);
            this.knownAmmo = ammo.copy();
        });
        this.knownData = this.quiverStack.get(DataComponents.CUSTOM_DATA);
    }

    private static RegistryAccess getRegistryAccess() {
        // Only the running server knows the registries that datapacks fill, such as enchantments.
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server != null
                ? server.registryAccess()
                : RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
    }

    @Override
    public boolean isEmpty() {
        this.refresh();
        for (ItemStack stack : this.stacks) {
            if (!stack.isEmpty())
                return false;
        }
        return true;
    }
}
