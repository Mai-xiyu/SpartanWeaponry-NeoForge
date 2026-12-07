package org.xiyu.spartanweaponryunofficial.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.xiyu.spartanweaponryunofficial.item.QuiverBaseItem;
import org.xiyu.spartanweaponryunofficial.util.ItemStackDataHelper;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;

public class CurioHandler implements ICurio {
    protected final QuiverBaseItem quiverItem;
    protected final ItemStack quiverStack;

    public CurioHandler(QuiverBaseItem item, ItemStack stack) {
        this.quiverItem = item;
        this.quiverStack = stack;
    }

    @Override
    public ItemStack getStack() {
        return this.quiverStack;
    }

    @Override
    public boolean canSync(SlotContext slotContext) {
        return true;
    }

    @Override
    public void readSyncData(SlotContext slotContext, CompoundTag compound) {
        if (compound == null) return;
        // Item capabilities are reconstructed from components in 26.1; persist the received state.
        CompoundTag ammo = compound.getCompoundOrEmpty(QuiverBaseItem.NBT_AMMO);
        ItemStackDataHelper.updateTag(this.quiverStack, tag -> tag.put(QuiverBaseItem.NBT_AMMO, ammo.copy()));
    }

    private CompoundTag writeSyncDataInternal() {
        CompoundTag tag = new CompoundTag();
        CompoundTag ammo =
                ItemStackDataHelper.getTag(this.quiverStack).getCompoundOrEmpty(QuiverBaseItem.NBT_AMMO);
        if (!ammo.isEmpty()) tag.put(QuiverBaseItem.NBT_AMMO, ammo);
        return tag;
    }

    @Override
    public @NotNull CompoundTag writeSyncData(SlotContext slotContext) {
        return this.writeSyncDataInternal();
    }

}
