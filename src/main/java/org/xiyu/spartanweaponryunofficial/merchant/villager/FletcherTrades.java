package org.xiyu.spartanweaponryunofficial.merchant.villager;

import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.trading.VillagerTrade;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.merchant.villager.WeaponTradeFunction.Choice;

public final class FletcherTrades {
    public static void entries(BiConsumer<String, VillagerTrade> output) {
        add(output, "1/longbow", ModItems.LONGBOWS.wood.get(), 1, 4, "longbow", 3, 2, false);
        add(output, "3/longbow", ModItems.LONGBOWS.iron.get(), 1, 4, "longbow", 3, 15, false);
        add(output, "3/heavy_crossbow", ModItems.HEAVY_CROSSBOWS.iron.get(), 1, 4, "heavy_crossbow", 3, 15, false);
        add(output, "3/bolts", ModItems.BOLT.get(), 16, 2, "heavy_crossbow", 12, 2, false);
        add(output, "5/longbow", ModItems.LONGBOWS.diamond.get(), 1, 8, "longbow", 5, 40, true);
        add(output, "5/heavy_crossbow", ModItems.HEAVY_CROSSBOWS.diamond.get(), 1, 8, "heavy_crossbow", 5, 40, true);
    }
    private static void add(BiConsumer<String, VillagerTrade> output, String name, Item item, int count, int cost,
                            String type, int uses, int xp, boolean enchanted) {
        output.accept("fletcher/" + name, VillagerTrades.trade(List.of(new Choice(item, count, cost, type)),
                uses, xp, count == 16 ? 1f : .2f, enchanted));
    }
}
