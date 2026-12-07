package org.xiyu.spartanweaponryunofficial.merchant.villager;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import org.xiyu.spartanweaponryunofficial.api.crafting.condition.TypeDisabledCondition;
import org.xiyu.spartanweaponryunofficial.util.Config;

/** One trade entry chooses one enabled weapon, preserving the original trade pool weight. */
public record WeaponTradeFunction(List<Choice> choices, boolean enchanted) implements LootItemFunction {
    public static final MapCodec<WeaponTradeFunction> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Choice.CODEC.listOf().fieldOf("choices").forGetter(WeaponTradeFunction::choices),
            Codec.BOOL.optionalFieldOf("enchanted", false).forGetter(WeaponTradeFunction::enchanted)
    ).apply(i, WeaponTradeFunction::new));

    public record Choice(Holder<Item> item, int count, int cost, String type) {
        public static final Codec<Choice> CODEC = RecordCodecBuilder.create(i -> i.group(
                Item.CODEC.fieldOf("item").forGetter(Choice::item),
                Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(Choice::count),
                Codec.intRange(1, 64).fieldOf("cost").forGetter(Choice::cost),
                Codec.STRING.fieldOf("type").forGetter(Choice::type)
        ).apply(i, Choice::new));
        public Choice(Item item, int count, int cost, String type) {
            this(item.builtInRegistryHolder(), count, cost, type);
        }
    }

    @Override public ItemStack apply(ItemStack stack, LootContext context) {
        if (Config.INSTANCE.disableVillagerTrading.get()) return ItemStack.EMPTY;
        List<Choice> available = choices.stream()
                .filter(choice -> !TypeDisabledCondition.disabledRecipeTypes.contains(choice.type())).toList();
        if (available.isEmpty()) return ItemStack.EMPTY;
        Choice choice = available.get(context.getRandom().nextInt(available.size()));
        ItemStack result = new ItemStack(choice.item(), choice.count());
        if (enchanted) result = EnchantmentHelper.enchantItem(context.getRandom(), result,
                5 + context.getRandom().nextInt(15), context.getLevel().registryAccess(), Optional.empty());
        result.set(DataComponents.ADDITIONAL_TRADE_COST, choice.cost() - 1);
        return result;
    }
    @Override public MapCodec<WeaponTradeFunction> codec() { return CODEC; }
}
