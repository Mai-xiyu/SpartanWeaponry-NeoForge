package org.xiyu.spartanweaponryunofficial.data;

import java.util.concurrent.CompletableFuture;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext.EntityTarget;
import net.minecraft.world.level.storage.loot.predicates.*;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.loot.ConfigLootCondition;
import org.xiyu.spartanweaponryunofficial.loot.DecapitateLootModifier;

public class ModGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public ModGlobalLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, ModSpartanWeaponry.ID);
    }
    @Override protected void start() {
        head("player_drop_head", EntityType.PLAYER, Items.PLAYER_HEAD);
        head("skeleton_drop_skull", EntityType.SKELETON, Items.SKELETON_SKULL);
        head("wither_skeleton_drop_skull", EntityType.WITHER_SKELETON, Items.WITHER_SKELETON_SKULL);
        head("zombie_drop_head", EntityType.ZOMBIE, Items.ZOMBIE_HEAD);
        head("creeper_drop_head", EntityType.CREEPER, Items.CREEPER_HEAD);
        head("ender_dragon_drop_head", EntityType.ENDER_DRAGON, Items.DRAGON_HEAD);
        head("blaze_drop_head", EntityType.BLAZE, ModItems.BLAZE_HEAD.get());
        head("enderman_drop_head", EntityType.ENDERMAN, ModItems.ENDERMAN_HEAD.get());
        head("spider_drop_head", EntityType.SPIDER, ModItems.SPIDER_HEAD.get());
        head("cave_spider_drop_head", EntityType.CAVE_SPIDER, ModItems.CAVE_SPIDER_HEAD.get());
        head("piglin_drop_head", EntityType.PIGLIN, Items.PIGLIN_HEAD);
        head("zombified_piglin_drop_head", EntityType.ZOMBIFIED_PIGLIN, ModItems.ZOMBIFIED_PIGLIN_HEAD.get());
        head("husk_drop_head", EntityType.HUSK, ModItems.HUSK_HEAD.get());
        head("stray_drop_skull", EntityType.STRAY, ModItems.STRAY_SKULL.get());
        head("drowned_drop_head", EntityType.DROWNED, ModItems.DROWNED_HEAD.get());
        head("pillager_drop_head", EntityType.PILLAGER, ModItems.ILLAGER_HEAD.get());
        head("vindicator_drop_head", EntityType.VINDICATOR, ModItems.ILLAGER_HEAD.get());
        head("illusioner_drop_head", EntityType.ILLUSIONER, ModItems.ILLAGER_HEAD.get());
        head("evoker_drop_head", EntityType.EVOKER, ModItems.ILLAGER_HEAD.get());
        head("witch_drop_head", EntityType.WITCH, ModItems.WITCH_HEAD.get());
    }
    private void head(String name, EntityType<?> type, Item item) {
        add(name, new DecapitateLootModifier(new LootItemCondition[] {
                ConfigLootCondition.builder().build(),
                LootItemKilledByPlayerCondition.killedByPlayer().build(),
                LootItemEntityPropertyCondition.hasProperties(EntityTarget.THIS,
                        EntityPredicate.Builder.entity().of(registries.lookupOrThrow(Registries.ENTITY_TYPE), type)).build()
        }, item));
    }
}
