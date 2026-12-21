package org.xiyu.spartanweaponryunofficial.util;

import java.util.Objects;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.xiyu.spartanweaponryunofficial.item.ThrowingWeaponItem;

public final class ItemStackDataHelper {
    private ItemStackDataHelper() {}

    public static boolean hasTag(ItemStack stack) {
        return stack.has(DataComponents.CUSTOM_DATA);
    }

    public static CompoundTag getTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static void updateTag(ItemStack stack, Consumer<CompoundTag> updater) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, updater);
    }

    public static boolean hasMatchingThrowingWeaponData(ItemStack first, ItemStack second) {
        DataComponentMap firstComponents = first.getComponents();
        DataComponentMap secondComponents = second.getComponents();
        for (DataComponentType<?> type : firstComponents.keySet()) {
            if (isThrowingWeaponMergeState(type)) continue;
            if (!Objects.equals(firstComponents.get(type), secondComponents.get(type)))
                return false;
        }
        for (DataComponentType<?> type : secondComponents.keySet()) {
            if (isThrowingWeaponMergeState(type)) continue;
            if (!firstComponents.has(type)) return false;
        }

        CompoundTag firstTag =
                first.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).getUnsafe();
        CompoundTag secondTag =
                second.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).getUnsafe();
        return hasMatchingPersistentTags(firstTag, secondTag)
                && hasMatchingPersistentTags(secondTag, firstTag);
    }

    private static boolean isThrowingWeaponMergeState(DataComponentType<?> type) {
        return type == DataComponents.DAMAGE || type == DataComponents.CUSTOM_DATA;
    }

    private static boolean hasMatchingPersistentTags(CompoundTag first, CompoundTag second) {
        for (String key : first.getAllKeys()) {
            if (!isThrowingWeaponMergeState(key)
                    && !Objects.equals(first.get(key), second.get(key))) return false;
        }
        return true;
    }

    private static boolean isThrowingWeaponMergeState(String key) {
        return key.equals(ThrowingWeaponItem.NBT_AMMO_USED)
                || key.equals(ThrowingWeaponItem.NBT_UUID)
                || key.equals(ThrowingWeaponItem.NBT_ORIGINAL)
                || key.equals(ThrowingWeaponItem.NBT_RECOVERED);
    }

    @Nullable public static CompoundTag getTagElement(ItemStack stack, String key) {
        CompoundTag tag = getTag(stack);
        return tag.contains(key, Tag.TAG_COMPOUND) ? tag.getCompound(key) : null;
    }

    public static CompoundTag getOrCreateTagElement(ItemStack stack, String key) {
        final CompoundTag[] result = new CompoundTag[1];
        updateTag(
                stack,
                tag -> {
                    CompoundTag element = tag.getCompound(key);
                    if (element.isEmpty()) {
                        element = new CompoundTag();
                        tag.put(key, element);
                    }
                    result[0] = element;
                });
        return result[0] == null ? new CompoundTag() : result[0];
    }
}
