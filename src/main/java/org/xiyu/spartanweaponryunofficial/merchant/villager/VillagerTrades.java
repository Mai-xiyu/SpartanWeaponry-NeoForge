package org.xiyu.spartanweaponryunofficial.merchant.villager;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.VillagerTrade;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.merchant.villager.WeaponTradeFunction.Choice;

public final class VillagerTrades {
    public static ResourceKey<VillagerTrade> key(String name) {
        return ResourceKey.create(Registries.VILLAGER_TRADE, Identifier.fromNamespaceAndPath(ModSpartanWeaponry.ID, name));
    }
    public static void bootstrap(BootstrapContext<VillagerTrade> context) {
        entries((name, trade) -> context.register(key(name), trade));
    }
    public static void entries(BiConsumer<String, VillagerTrade> output) {
        FletcherTrades.entries(output);
        WeaponsmithTrades.entries(output);
    }
    static VillagerTrade trade(List<Choice> choices, int uses, int xp, float discount, boolean enchanted) {
        return new VillagerTrade(new TradeCost(Items.EMERALD, 1),
                new ItemStackTemplate(choices.getFirst().item()), uses, xp, discount, Optional.empty(),
                List.of(new WeaponTradeFunction(choices, enchanted)));
    }
}
