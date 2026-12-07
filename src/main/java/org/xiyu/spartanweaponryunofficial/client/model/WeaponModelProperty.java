package org.xiyu.spartanweaponryunofficial.client.model;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.xiyu.spartanweaponryunofficial.api.ModToolActions;
import org.xiyu.spartanweaponryunofficial.api.WeaponTraits;
import org.xiyu.spartanweaponryunofficial.init.ModCapabilities;
import org.xiyu.spartanweaponryunofficial.item.*;
import org.xiyu.spartanweaponryunofficial.util.WeaponOilConfig;

/** Runtime properties shared by built-in and addon item model generators. */
public record WeaponModelProperty(Kind kind) implements RangeSelectItemModelProperty {
    public static final MapCodec<WeaponModelProperty> CODEC =
            StringRepresentable.fromEnum(Kind::values).fieldOf("kind").xmap(WeaponModelProperty::new, WeaponModelProperty::kind);

    public enum Kind implements StringRepresentable {
        PULL, LOADED, EMPTY, BLOCKING, THROWING, QUIVER, COATED;
        @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    @Override
    public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
        LivingEntity entity = owner == null ? null : owner.asLivingEntity();
        boolean using = entity != null && entity.isUsingItem() && entity.getUseItem() == stack;
        return switch (kind) {
            case PULL -> {
                if (!using) yield 0;
                if (stack.getItem() instanceof HeavyCrossbowItem crossbow)
                    yield crossbow.isLoaded(stack) ? 0 : (float) crossbow.getLoadingTicks(stack, entity) / crossbow.getFullLoadTicks(stack, entity.level());
                if (stack.getItem() instanceof LongbowItem bow) yield bow.getNockProgress(stack, entity);
                yield 0;
            }
            case LOADED -> stack.getItem() instanceof HeavyCrossbowItem crossbow && crossbow.isLoaded(stack) ? 1 : 0;
            case EMPTY -> stack.getItem() instanceof ThrowingWeaponItem weapon && level != null
                    && org.xiyu.spartanweaponryunofficial.util.ItemStackDataHelper.getTag(stack)
                            .getIntOr(ThrowingWeaponItem.NBT_AMMO_USED, 0) >= weapon.getMaxAmmo(stack, level) ? 1 : 0;
            case BLOCKING -> using && stack.canPerformAction(ModToolActions.MELEE_BLOCK) ? 1 : 0;
            case THROWING -> using && entity.getTicksUsingItem() > 0
                    && (stack.getItem() instanceof ThrowingWeaponItem
                    || stack.getItem() instanceof SwordBaseItem weapon && weapon.hasWeaponTrait(WeaponTraits.THROWABLE.get())) ? 1 : 0;
            case QUIVER -> stack.getItem() instanceof QuiverBaseItem quiver ? quiver.getAmmoCount(stack) : 0;
            case COATED -> {
                var oil = stack.getCapability(ModCapabilities.OIL_CAPABILITY);
                yield WeaponOilConfig.isEnabled() && oil != null && oil.isOiled() ? 1 : 0;
            }
        };
    }

    @Override public MapCodec<WeaponModelProperty> type() { return CODEC; }
}
