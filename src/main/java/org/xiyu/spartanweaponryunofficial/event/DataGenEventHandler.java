package org.xiyu.spartanweaponryunofficial.event;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.data.*;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = ModSpartanWeaponry.ID)
public class DataGenEventHandler {
    @SubscribeEvent
    public static void onDataGatherClient(GatherDataEvent.Client ev) {
        DataGenerator gen = ev.getGenerator();
        PackOutput output = gen.getPackOutput();
        gen.addProvider(true, new ModBlockModelProvider(output));
        gen.addProvider(true, new ModItemModelProvider(output));
        gen.addProvider(true, new ModSoundDefinitionsProvider(output));
    }

    @SubscribeEvent
    public static void onDataGatherServer(GatherDataEvent.Server ev) {

        DataGenerator gen = ev.getGenerator();
        PackOutput output = gen.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = ev.getLookupProvider();
        ModDatapackRegistriesProvider mdpProvider = new ModDatapackRegistriesProvider(output, lookupProvider);
        gen.addProvider(true, mdpProvider);
        gen.addProvider(true, new ModVillagerTradeTagsProvider(output, mdpProvider.getRegistryProvider()));
        gen.addProvider(true, new ModBlockTagsProvider(output, lookupProvider));
        gen.addProvider(true, new ModItemTagsProvider(output, lookupProvider));
        gen.addProvider(true, new ModEntityTypeTagsProvider(output, lookupProvider));
        gen.addProvider(true, new ModEnchantmentTagsProvider(output));
        gen.addProvider(true, new ModDamageTypeTagsProvider(output, mdpProvider.getRegistryProvider()));
        gen.addProvider(true, new ModWeaponTraitTagsProvider(output, lookupProvider));
        gen.addProvider(true, new ModAdvancementProvider(output, lookupProvider));
        gen.addProvider(true, new ModRecipeProvider(output, lookupProvider));
        gen.addProvider(true, new ModLootTablesProvider(output, Set.of(), lookupProvider));
        gen.addProvider(true, new ModGlobalLootModifierProvider(output, lookupProvider));
    }
}
