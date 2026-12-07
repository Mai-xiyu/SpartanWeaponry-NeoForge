package org.xiyu.spartanweaponryunofficial.item;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.xiyu.spartanweaponryunofficial.util.ItemStackDataHelper;

final class ThrowingWeaponStackState {
    private ThrowingWeaponStackState() {}

    static void init(ItemStack stack, boolean initUuid) {
        normalize(stack, Integer.MAX_VALUE, initUuid);
    }

    static void normalize(ItemStack stack, int maxAmmo, boolean ensureUuid) {
        int safeMaxAmmo = Math.max(0, maxAmmo);
        ItemStackDataHelper.updateTag(
                stack,
                tag -> {
                    int ammoUsed =
                            Mth.clamp(tag.getIntOr(ThrowingWeaponItem.NBT_AMMO_USED, 0), 0, safeMaxAmmo);
                    tag.putInt(ThrowingWeaponItem.NBT_AMMO_USED, ammoUsed);

                    if (ensureUuid && ThrowingWeaponItem.getWeaponUuid(tag).isEmpty()) {
                        tag.putString(ThrowingWeaponItem.NBT_UUID, UUID.randomUUID().toString());
                        if (shouldMarkOriginal(tag)) {
                            tag.putBoolean(ThrowingWeaponItem.NBT_ORIGINAL, true);
                        }
                    }
                });
    }

    static int getAmmoUsed(ItemStack stack) {
        return ItemStackDataHelper.getTag(stack).getIntOr(ThrowingWeaponItem.NBT_AMMO_USED, 0);
    }

    static int getAmmoRemaining(ItemStack stack, int maxAmmo) {
        int safeMaxAmmo = Math.max(0, maxAmmo);
        return Mth.clamp(safeMaxAmmo - getAmmoUsed(stack), 0, safeMaxAmmo);
    }

    static boolean hasAmmoRemaining(ItemStack stack, int maxAmmo) {
        return getAmmoUsed(stack) < Math.max(0, maxAmmo);
    }

    static void incrementAmmoUsed(ItemStack stack) {
        ItemStackDataHelper.updateTag(
                stack,
                tag ->
                        tag.putInt(
                                ThrowingWeaponItem.NBT_AMMO_USED,
                                tag.getIntOr(ThrowingWeaponItem.NBT_AMMO_USED, 0) + 1));
    }

    static boolean isNotOriginal(ItemStack stack) {
        CompoundTag tag = ItemStackDataHelper.getTag(stack);
        return tag.contains(ThrowingWeaponItem.NBT_ORIGINAL)
                && !tag.getBooleanOr(ThrowingWeaponItem.NBT_ORIGINAL, false);
    }

    static Optional<UUID> getUuid(ItemStack stack) {
        CompoundTag tag = ItemStackDataHelper.getTag(stack);
        return ThrowingWeaponItem.getWeaponUuid(tag);
    }

    private static boolean shouldMarkOriginal(CompoundTag tag) {
        return !tag.getBooleanOr(ThrowingWeaponItem.NBT_RECOVERED, false)
                && (!tag.contains(ThrowingWeaponItem.NBT_ORIGINAL)
                        || tag.getBooleanOr(ThrowingWeaponItem.NBT_ORIGINAL, false));
    }
}
