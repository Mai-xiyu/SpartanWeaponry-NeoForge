package org.xiyu.spartanweaponryunofficial.data;

import java.util.stream.Stream;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.block.ExtendedSkullBlock;
import org.xiyu.spartanweaponryunofficial.init.ModBlocks;

public class ModBlockModelProvider extends ModelProvider {
    public ModBlockModelProvider(PackOutput output) { super(output, ModSpartanWeaponry.ID); }
    @Override public String getName() { return "Spartan Weaponry Block Models"; }
    @Override protected Stream<? extends Holder<Item>> getKnownItems() {
        return super.getKnownItems().filter(holder -> holder.value() instanceof BlockItem);
    }
    @Override protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators items) {
        for (var entry : ModBlocks.REGISTRY.getEntries()) {
            if (!(entry.get() instanceof ExtendedSkullBlock skull)) continue;
            Identifier wall = entry.getId().withPath(path -> path.replace("_head", "_wall_head").replace("_skull", "_wall_skull"));
            blocks.createHead(skull, BuiltInRegistries.BLOCK.getValue(wall), skull.getType(),
                    Identifier.withDefaultNamespace("item/template_skull"));
        }
    }
}
