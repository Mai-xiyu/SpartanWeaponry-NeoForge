package org.xiyu.spartanweaponryunofficial.merchant.villager;

import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.world.item.trading.VillagerTrade;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.merchant.villager.WeaponTradeFunction.Choice;

public final class WeaponsmithTrades {
    public static void entries(BiConsumer<String, VillagerTrade> output) {
        output.accept("weaponsmith/1/weapon", VillagerTrades.trade(List.of(
                new Choice(ModItems.DAGGERS.iron.get(), 1, 2, "dagger"),
                new Choice(ModItems.LONGSWORDS.iron.get(), 1, 3, "longsword"),
                new Choice(ModItems.KATANAS.iron.get(), 1, 3, "katana"),
                new Choice(ModItems.SPEARS.iron.get(), 1, 2, "spear"),
                new Choice(ModItems.FLANGED_MACES.iron.get(), 1, 3, "flanged_mace"),
                new Choice(ModItems.QUARTERSTAVES.iron.get(), 1, 2, "quarterstaff")), 5, 2, .2f, false));
        output.accept("weaponsmith/2/weapon", VillagerTrades.trade(List.of(
                new Choice(ModItems.SABERS.iron.get(), 1, 4, "saber"),
                new Choice(ModItems.RAPIERS.iron.get(), 1, 4, "rapier"),
                new Choice(ModItems.GREATSWORDS.iron.get(), 1, 5, "greatsword"),
                new Choice(ModItems.BATTLE_HAMMERS.iron.get(), 1, 4, "battle_hammer"),
                new Choice(ModItems.WARHAMMERS.iron.get(), 1, 3, "warhammer"),
                new Choice(ModItems.HALBERDS.iron.get(), 1, 4, "halberd"),
                new Choice(ModItems.PIKES.iron.get(), 1, 3, "pike"),
                new Choice(ModItems.LANCES.iron.get(), 1, 3, "lance"),
                new Choice(ModItems.BATTLEAXES.iron.get(), 1, 4, "battleaxe"),
                new Choice(ModItems.GLAIVES.iron.get(), 1, 3, "glaive"),
                new Choice(ModItems.SCYTHES.iron.get(), 1, 4, "scythe")), 5, 10, .2f, false));
        output.accept("weaponsmith/3/weapon", VillagerTrades.trade(List.of(
                new Choice(ModItems.DAGGERS.diamond.get(), 1, 4, "dagger"),
                new Choice(ModItems.LONGSWORDS.diamond.get(), 1, 6, "longsword"),
                new Choice(ModItems.KATANAS.diamond.get(), 1, 6, "katana"),
                new Choice(ModItems.SPEARS.diamond.get(), 1, 4, "spear"),
                new Choice(ModItems.FLANGED_MACES.diamond.get(), 1, 6, "flanged_mace"),
                new Choice(ModItems.QUARTERSTAVES.diamond.get(), 1, 4, "quarterstaff")), 5, 20, .2f, false));
        output.accept("weaponsmith/4/weapon", VillagerTrades.trade(List.of(
                new Choice(ModItems.SABERS.diamond.get(), 1, 8, "saber"),
                new Choice(ModItems.RAPIERS.diamond.get(), 1, 8, "rapier"),
                new Choice(ModItems.GREATSWORDS.diamond.get(), 1, 10, "greatsword"),
                new Choice(ModItems.BATTLE_HAMMERS.diamond.get(), 1, 8, "battle_hammer"),
                new Choice(ModItems.WARHAMMERS.diamond.get(), 1, 6, "warhammer"),
                new Choice(ModItems.HALBERDS.diamond.get(), 1, 8, "halberd"),
                new Choice(ModItems.PIKES.diamond.get(), 1, 6, "pike"),
                new Choice(ModItems.LANCES.diamond.get(), 1, 6, "lance"),
                new Choice(ModItems.BATTLEAXES.diamond.get(), 1, 8, "battleaxe"),
                new Choice(ModItems.GLAIVES.diamond.get(), 1, 6, "glaive"),
                new Choice(ModItems.SCYTHES.diamond.get(), 1, 8, "scythe")), 5, 25, .2f, false));
        output.accept("weaponsmith/5/weapon", VillagerTrades.trade(List.of(
                new Choice(ModItems.DAGGERS.diamond.get(), 1, 6, "dagger"),
                new Choice(ModItems.LONGSWORDS.diamond.get(), 1, 9, "longsword"),
                new Choice(ModItems.KATANAS.diamond.get(), 1, 9, "katana"),
                new Choice(ModItems.SABERS.diamond.get(), 1, 12, "saber"),
                new Choice(ModItems.RAPIERS.diamond.get(), 1, 12, "rapier"),
                new Choice(ModItems.GREATSWORDS.diamond.get(), 1, 15, "greatsword"),
                new Choice(ModItems.BATTLE_HAMMERS.diamond.get(), 1, 12, "battle_hammer"),
                new Choice(ModItems.WARHAMMERS.diamond.get(), 1, 9, "warhammer"),
                new Choice(ModItems.SPEARS.diamond.get(), 1, 6, "spear"),
                new Choice(ModItems.HALBERDS.diamond.get(), 1, 12, "halberd"),
                new Choice(ModItems.PIKES.diamond.get(), 1, 9, "pike"),
                new Choice(ModItems.LANCES.diamond.get(), 1, 9, "lance"),
                new Choice(ModItems.BATTLEAXES.diamond.get(), 1, 12, "battleaxe"),
                new Choice(ModItems.FLANGED_MACES.diamond.get(), 1, 9, "flanged_mace"),
                new Choice(ModItems.QUARTERSTAVES.diamond.get(), 1, 6, "quarterstaff"),
                new Choice(ModItems.GLAIVES.diamond.get(), 1, 9, "glaive"),
                new Choice(ModItems.SCYTHES.diamond.get(), 1, 12, "scythe")), 5, 30, .2f, true));
    }
}
