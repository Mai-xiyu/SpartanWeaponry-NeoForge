package org.xiyu.spartanweaponryunofficial.data;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.trading.VillagerTrade;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.merchant.villager.VillagerTrades;

public class ModVillagerTradeTagsProvider extends TagsProvider<VillagerTrade> {
    public ModVillagerTradeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registry) {
        super(output, Registries.VILLAGER_TRADE, registry, ModSpartanWeaponry.ID);
    }
    @Override protected void addTags(HolderLookup.Provider registries) {
        VillagerTrades.entries((name, trade) -> {
            String[] path = name.split("/");
            getOrCreateRawBuilder(TagKey.create(Registries.VILLAGER_TRADE,
                    Identifier.withDefaultNamespace(path[0] + "/level_" + path[1])))
                    .addElement(VillagerTrades.key(name).identifier());
        });
    }
}
