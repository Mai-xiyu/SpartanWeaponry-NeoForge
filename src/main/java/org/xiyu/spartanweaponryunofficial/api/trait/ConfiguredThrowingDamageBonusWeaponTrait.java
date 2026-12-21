package org.xiyu.spartanweaponryunofficial.api.trait;

import net.minecraft.world.item.ItemStack;
import org.xiyu.spartanweaponryunofficial.item.SwordBaseItem;
import org.xiyu.spartanweaponryunofficial.item.ThrowingWeaponItem;

/** A neutral throwing multiplier trait which is hidden while its configured bonus is unchanged. */
public class ConfiguredThrowingDamageBonusWeaponTrait extends ThrowingDamageBonusWeaponTrait {
    public ConfiguredThrowingDamageBonusWeaponTrait(String typeIn, String modIdIn) {
        super(typeIn, modIdIn, DamageBonusWeaponTrait.DAMAGE_DEFAULT);
    }

    @Override
    public boolean shouldShowInTooltip(ItemStack stack) {
        if (stack.getItem() instanceof ThrowingWeaponItem weapon) {
            return weapon.hasConfiguredThrowDamageBonus();
        }
        if (stack.getItem() instanceof SwordBaseItem weapon) {
            return weapon.hasConfiguredThrowDamageBonus();
        }
        return false;
    }
}
