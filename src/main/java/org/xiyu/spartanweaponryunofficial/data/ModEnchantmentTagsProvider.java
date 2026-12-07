package org.xiyu.spartanweaponryunofficial.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import org.xiyu.spartanweaponryunofficial.init.ModEnchantments;

/** The enchantment definitions are hand-authored datapack resources, outside the datagen lookup. */
public class ModEnchantmentTagsProvider implements DataProvider {
    private final PackOutput.PathProvider output;
    public ModEnchantmentTagsProvider(PackOutput output) {
        this.output = output.createPathProvider(PackOutput.Target.DATA_PACK, "tags/enchantment");
    }
    @Override public CompletableFuture<?> run(CachedOutput cache) {
        JsonArray values = new JsonArray();
        List.of(ModEnchantments.PROPEL, ModEnchantments.RAZORS_EDGE, ModEnchantments.INCENDIARY,
                ModEnchantments.LUCKY_THROW, ModEnchantments.HYDRODYNAMIC, ModEnchantments.SUPERCHARGE,
                ModEnchantments.EXPANSE, ModEnchantments.SHARPSHOOTER, ModEnchantments.COLLECTORANG)
                .forEach(key -> values.add(key.identifier().toString()));
        JsonObject tag = new JsonObject();
        tag.add("values", values);
        return DataProvider.saveStable(cache, tag, output.json(Identifier.withDefaultNamespace("non_treasure")));
    }
    @Override public String getName() { return "Spartan Weaponry Enchantment Tags"; }
}
