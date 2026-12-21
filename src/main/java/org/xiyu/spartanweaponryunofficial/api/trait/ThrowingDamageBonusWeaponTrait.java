package org.xiyu.spartanweaponryunofficial.api.trait;

import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.xiyu.spartanweaponryunofficial.item.SwordBaseItem;
import org.xiyu.spartanweaponryunofficial.item.ThrowingWeaponItem;

public class ThrowingDamageBonusWeaponTrait extends DamageBonusWeaponTrait {

    public ThrowingDamageBonusWeaponTrait(
            String typeIn, String modIdIn, DamageCalculationFunc func) {
        super(typeIn, modIdIn, func);
        this.isMelee = true;
    }

    @Override
    public Optional<IMeleeTraitCallback> getMeleeCallback() {
        return Optional.empty();
    }

    @Override
    protected void addTooltipDescription(ItemStack stack, List<Component> tooltip) {
        float multiplier =
                stack.getItem() instanceof ThrowingWeaponItem weapon
                        ? weapon.getThrowDamageMultiplier()
                        : stack.getItem() instanceof SwordBaseItem weapon
                                ? weapon.getThrowDamageMultiplier()
                                : this.magnitude;
        tooltip.add(
                tooltipIndent()
                        .append(
                                Component.translatable(
                                                "tooltip."
                                                        + this.modId
                                                        + ".trait."
                                                        + this.type
                                                        + ".desc",
                                                (multiplier - 1.0f) * 100.0f)
                                        .withStyle(DESCRIPTION_FORMAT)));
    }
}
