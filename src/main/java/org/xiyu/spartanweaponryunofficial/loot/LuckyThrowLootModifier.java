package org.xiyu.spartanweaponryunofficial.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;
import org.xiyu.spartanweaponryunofficial.entity.projectile.ThrowingWeaponEntity;
import org.xiyu.spartanweaponryunofficial.init.ModEnchantments;

/**
 * Lucky Throw. Works on what the victim's loot table rolled, so cargo, saddles, worn gear and a player's
 * inventory are never multiplied.
 */
public class LuckyThrowLootModifier extends LootModifier {
    public static final MapCodec<LuckyThrowLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, LuckyThrowLootModifier::new));

    public LuckyThrowLootModifier(LootItemCondition[] conditionsIn, int priority) {
        super(conditionsIn, priority);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(@NotNull ObjectArrayList<ItemStack> rolledLoot, LootContext context) {
        if (!(context.getOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY) instanceof ThrowingWeaponEntity throwingWeapon))
            return rolledLoot;
        int luckLevel = ModEnchantments.getLevel(context.getLevel().registryAccess(), ModEnchantments.LUCKY_THROW, throwingWeapon.getWeaponItem());
        if (luckLevel > 0) {
            for (ItemStack stack : rolledLoot) {
                if (!stack.isEmpty())
                    stack.grow(context.getRandom().nextInt(luckLevel + 1));
            }
        }
        return rolledLoot;
    }

    @Override
    public @NotNull MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
