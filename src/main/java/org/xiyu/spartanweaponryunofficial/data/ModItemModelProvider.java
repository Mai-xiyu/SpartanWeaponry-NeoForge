package org.xiyu.spartanweaponryunofficial.data;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.api.data.model.BaseModels;
import org.xiyu.spartanweaponryunofficial.api.data.model.ModelGenerator;
import org.xiyu.spartanweaponryunofficial.init.ModItems;

public class ModItemModelProvider extends ModelProvider {
    private static final List<WeaponModelGroup> WEAPON_MODEL_GROUPS =
            List.of(
                    new WeaponModelGroup(ModItems.DAGGERS, ModelGenerator::createDaggerModels),
                    new WeaponModelGroup(
                            ModItems.PARRYING_DAGGERS, ModelGenerator::createParryingDaggerModels),
                    new WeaponModelGroup(ModItems.LONGSWORDS, ModelGenerator::createLongswordModel),
                    new WeaponModelGroup(ModItems.KATANAS, ModelGenerator::createKatanaModel),
                    new WeaponModelGroup(ModItems.SABERS, ModelGenerator::createSaberModel),
                    new WeaponModelGroup(ModItems.RAPIERS, ModelGenerator::createRapierModel),
                    new WeaponModelGroup(
                            ModItems.GREATSWORDS, ModelGenerator::createGreatswordModel),
                    new WeaponModelGroup(
                            ModItems.BATTLE_HAMMERS, ModelGenerator::createBattleHammerModel),
                    new WeaponModelGroup(ModItems.WARHAMMERS, ModelGenerator::createWarhammerModel),
                    new WeaponModelGroup(ModItems.SPEARS, ModelGenerator::createSpearModel),
                    new WeaponModelGroup(ModItems.HALBERDS, ModelGenerator::createHalberdModel),
                    new WeaponModelGroup(ModItems.PIKES, ModelGenerator::createPikeModel),
                    new WeaponModelGroup(ModItems.LANCES, ModelGenerator::createLanceModel),
                    new WeaponModelGroup(ModItems.LONGBOWS, ModelGenerator::createLongbowModels),
                    new WeaponModelGroup(
                            ModItems.HEAVY_CROSSBOWS, ModelGenerator::createHeavyCrossbowModels),
                    new WeaponModelGroup(
                            ModItems.THROWING_KNIVES, ModelGenerator::createThrowingKnifeModels),
                    new WeaponModelGroup(ModItems.TOMAHAWKS, ModelGenerator::createTomahawkModels),
                    new WeaponModelGroup(ModItems.JAVELINS, ModelGenerator::createJavelinModels),
                    new WeaponModelGroup(
                            ModItems.BOOMERANGS, ModelGenerator::createBoomerangModels),
                    new WeaponModelGroup(ModItems.BATTLEAXES, ModelGenerator::createBattleaxeModel),
                    new WeaponModelGroup(
                            ModItems.FLANGED_MACES, ModelGenerator::createFlangedMaceModel),
                    new WeaponModelGroup(ModItems.GLAIVES, ModelGenerator::createGlaiveModel),
                    new WeaponModelGroup(
                            ModItems.QUARTERSTAVES, ModelGenerator::createQuarterstaffModel),
                    new WeaponModelGroup(ModItems.SCYTHES, ModelGenerator::createScytheModel));


    public ModItemModelProvider(PackOutput output) { super(output, ModSpartanWeaponry.ID); }
    @Override public String getName() { return "Spartan Weaponry Item Models"; }
    @Override protected Stream<? extends Holder<Block>> getKnownBlocks() { return Stream.empty(); }
    @Override protected Stream<? extends Holder<Item>> getKnownItems() {
        return super.getKnownItems().filter(holder -> !(holder.value() instanceof BlockItem));
    }
    @Override protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators items) {
        ModelGenerator generator = new ModelGenerator(items);
        // Generate the models
        generator.createSimpleModel(ModItems.SIMPLE_HANDLE.get(), Identifier.withDefaultNamespace("item/handheld"));
        generator.createSimpleModel(ModItems.HANDLE.get(), Identifier.withDefaultNamespace("item/handheld"));
        generator.createSimpleModel(ModItems.SIMPLE_POLE.get(), BaseModels.POLE);
        generator.createSimpleModel(ModItems.POLE.get(), BaseModels.POLE);
        generator.createSimpleModel(ModItems.EXPLOSIVE_CHARGE.get());
        generator.createSimpleModel(ModItems.GREASE_BALL.get());
        WEAPON_MODEL_GROUPS.forEach(group -> group.createModels(generator));
        generator.createClubModel(ModItems.WOODEN_CLUB.get());
        generator.createClubModel(ModItems.STUDDED_CLUB.get());
        generator.createCestusModel(ModItems.CESTUS.get());
        generator.createCestusModel(ModItems.STUDDED_CESTUS.get());

        generator.createSimpleModel(ModItems.WOODEN_ARROW.get());
        generator.createTippedProjectile(ModItems.TIPPED_WOODEN_ARROW.get(), false);
        generator.createSimpleModel(ModItems.COPPER_ARROW.get());
        generator.createTippedProjectile(ModItems.TIPPED_COPPER_ARROW.get(), false);
        generator.createSimpleModel(ModItems.IRON_ARROW.get());
        generator.createTippedProjectile(ModItems.TIPPED_IRON_ARROW.get(), false);
        generator.createSimpleModel(ModItems.DIAMOND_ARROW.get());
        generator.createTippedProjectile(ModItems.TIPPED_DIAMOND_ARROW.get(), false);
        generator.createSimpleModel(ModItems.NETHERITE_ARROW.get());
        generator.createTippedProjectile(ModItems.TIPPED_NETHERITE_ARROW.get(), false);
        generator.createSimpleModel(ModItems.EXPLOSIVE_ARROW.get());
        generator.createSimpleModel(ModItems.BOLT.get());
        generator.createTippedProjectile(ModItems.TIPPED_BOLT.get(), true);
        generator.createSimpleModel(ModItems.SPECTRAL_BOLT.get());
        generator.createSimpleModel(ModItems.COPPER_BOLT.get());
        generator.createTippedProjectile(ModItems.TIPPED_COPPER_BOLT.get(), true);
        generator.createSimpleModel(ModItems.DIAMOND_BOLT.get());
        generator.createTippedProjectile(ModItems.TIPPED_DIAMOND_BOLT.get(), true);
        generator.createSimpleModel(ModItems.NETHERITE_BOLT.get());
        generator.createTippedProjectile(ModItems.TIPPED_NETHERITE_BOLT.get(), true);

        generator.createQuiverModels(ModItems.SMALL_ARROW_QUIVER.get(), 3);
        generator.createQuiverModels(ModItems.MEDIUM_ARROW_QUIVER.get(), 3);
        generator.createQuiverModels(ModItems.LARGE_ARROW_QUIVER.get(), 5);
        generator.createQuiverModels(ModItems.HUGE_ARROW_QUIVER.get(), 5);
        generator.createQuiverModels(ModItems.SMALL_BOLT_QUIVER.get(), 3);
        generator.createQuiverModels(ModItems.MEDIUM_BOLT_QUIVER.get(), 3);
        generator.createQuiverModels(ModItems.LARGE_BOLT_QUIVER.get(), 5);
        generator.createQuiverModels(ModItems.HUGE_BOLT_QUIVER.get(), 5);

        generator.createSimpleModel(ModItems.QUIVER_COMPARTMENT.get());
        generator.createSimpleModel(ModItems.MEDIUM_QUIVER_BRACE.get());
        generator.createSimpleModel(ModItems.LARGE_QUIVER_BRACE.get());
        generator.createSimpleModel(ModItems.HUGE_QUIVER_BRACE.get());

        generator.createSimpleModel(ModItems.DYNAMITE.get());

        generator.createWeaponOilModel(ModItems.WEAPON_OIL.get());

    }
    private record WeaponModelGroup(ModItems.WeaponItemGroup<? extends Item> items, BiConsumer<ModelGenerator, Item> modelFactory) {
        private void createModels(ModelGenerator generator) {
            for (Item item : items.getAsList()) modelFactory.accept(generator, item);
        }
    }
}
