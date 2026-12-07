package org.xiyu.spartanweaponryunofficial.gametest;

import java.lang.reflect.Method;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import org.xiyu.spartanweaponryunofficial.api.OilEffects;
import org.xiyu.spartanweaponryunofficial.api.SpartanWeaponryAPI;
import org.xiyu.spartanweaponryunofficial.api.WeaponMaterial;
import org.xiyu.spartanweaponryunofficial.api.WeaponTraits;
import org.xiyu.spartanweaponryunofficial.capability.IOilHandler;
import org.xiyu.spartanweaponryunofficial.capability.QuiverItemStackHandler;
import org.xiyu.spartanweaponryunofficial.entity.projectile.ThrowingWeaponEntity;
import org.xiyu.spartanweaponryunofficial.init.ModCapabilities;
import org.xiyu.spartanweaponryunofficial.init.ModEntities;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.inventory.QuiverArrowMenu;
import org.xiyu.spartanweaponryunofficial.item.QuiverBaseItem;
import org.xiyu.spartanweaponryunofficial.item.ThrowingWeaponItem;
import org.xiyu.spartanweaponryunofficial.util.Config;
import org.xiyu.spartanweaponryunofficial.util.ItemStackDataHelper;
import org.xiyu.spartanweaponryunofficial.util.OilHelper;

public final class MigrationGameTests {

    public static void trade_registry_preserves_config_and_prices(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(helper.getLevel())
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, player.position())
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, player)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED, net.minecraft.util.Unit.INSTANCE)
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.VILLAGER_TRADE);
        var context = new net.minecraft.world.level.storage.loot.LootContext.Builder(params).create(java.util.Optional.empty());
        var trades = registries.lookupOrThrow(net.minecraft.core.registries.Registries.VILLAGER_TRADE);
        boolean disabled = Config.INSTANCE.disableVillagerTrading.get();
        try {
            Config.INSTANCE.disableVillagerTrading.set(false);
            Config.INSTANCE.disableVillagerTrading.clearCache();
            var boltKey = org.xiyu.spartanweaponryunofficial.merchant.villager.VillagerTrades.key("fletcher/3/bolts");
            var trade = trades.getOrThrow(boltKey).value();
            var offer = trade.getOffer(context);
            helper.assertTrue(offer != null && offer.getResult().is(ModItems.BOLT.get())
                    && offer.getResult().getCount() == 16 && offer.getBaseCostA().getCount() == 2,
                    "Data-driven bolt trade must retain 16 bolts for 2 emeralds");
            var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.VILLAGER_TRADE,
                    Identifier.withDefaultNamespace("fletcher/level_3"));
            helper.assertTrue(trades.getOrThrow(tag).stream().anyMatch(holder -> holder.is(boltKey)),
                    "Trade must be part of the native fletcher trade set");
            var master = trades.getOrThrow(org.xiyu.spartanweaponryunofficial.merchant.villager.VillagerTrades.key("weaponsmith/5/weapon")).value().getOffer(context);
            helper.assertTrue(master != null && master.getResult().isEnchanted(), "Master weapon trade must enchant its result");
            Config.INSTANCE.disableVillagerTrading.set(true);
            Config.INSTANCE.disableVillagerTrading.clearCache();
            helper.assertTrue(trade.getOffer(context) == null, "Disabled trading must not produce new offers");
        } finally {
            Config.INSTANCE.disableVillagerTrading.set(disabled);
            Config.INSTANCE.disableVillagerTrading.clearCache();
        }
        helper.succeed();
    }

    public static void oil_recipe_stream_and_loot_injection_survive_migration(GameTestHelper helper) {
        var buffer = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),
                helper.getLevel().registryAccess(), net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE);
        try {
            var codec = org.xiyu.spartanweaponryunofficial.item.crafting.ApplyOilRecipe.STREAM_CODEC;
            codec.encode(buffer, new org.xiyu.spartanweaponryunofficial.item.crafting.ApplyOilRecipe());
            helper.assertTrue(codec.decode(buffer) != null && buffer.readableBytes() == 0,
                    "Oil custom recipe must round-trip without unsynchronized registry data");
        } finally { buffer.release(); }
        var loot = helper.getLevel().getServer().reloadableRegistries();
        for (var key : java.util.List.of(
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_WEAPONSMITH,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_FLETCHER,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.END_CITY_TREASURE)) {
            helper.assertTrue(loot.getLootTable(key).getPool("spartan_weaponry_unofficial_inject") != null,
                    "Missing chest injection for " + key.identifier());
        }
        var modifiers = helper.getLevel().getServer().getServerResources().managers()
                .getListener(net.neoforged.neoforge.resource.NeoForgeReloadListeners.LOOT_MODIFIERS_KEY);
        helper.assertTrue(modifiers.getModifier(Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "blaze_drop_head")) != null,
                "26.1 must discover generated global loot modifiers without the old global list");
        helper.succeed();
    }

    public static void projectile_damage_and_piercing_survive_migration(GameTestHelper helper) {
        var enchantments = helper.getLevel().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        helper.assertTrue(enchantments.getOrThrow(org.xiyu.spartanweaponryunofficial.init.ModEnchantments.PROPEL)
                        .is(net.minecraft.tags.EnchantmentTags.NON_TREASURE),
                "Throwing enchantments must remain obtainable through the non-treasure tag");
        var damageTypes = helper.getLevel().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE);
        helper.assertTrue(damageTypes.getOrThrow(org.xiyu.spartanweaponryunofficial.init.ModDamageTypes.KEY_ARMOR_PIERCING_MELEE)
                        .is(net.minecraft.tags.DamageTypeTags.IS_PLAYER_ATTACK),
                "Armor-piercing melee must retain native player-attack semantics");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack weapon = ModItems.THROWING_KNIVES.iron.get().getDefaultInstance();
        ThrowingWeaponEntity thrown = new ThrowingWeaponEntity(ModEntities.THROWING_WEAPON.get(), player, helper.getLevel(), weapon);
        thrown.setWeapon(weapon);
        thrown.setBaseDamage(9.5);
        var saved = SpartanGameTests.saveEntity(thrown, helper);
        // Old 26.1 saves can contain only the custom Weapon key after the native field failed to encode.
        saved.remove("item");
        ThrowingWeaponEntity restored = new ThrowingWeaponEntity(ModEntities.THROWING_WEAPON.get(), helper.getLevel());
        restored.readAdditionalSaveData(net.minecraft.world.level.storage.TagValueInput.create(
                net.minecraft.util.ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
        helper.assertTrue(restored.getBaseDamage() == 9.5, "Reloaded projectile must use saved base damage");
        SpartanGameTests.saveEntity(restored, helper);
        var bolt = new org.xiyu.spartanweaponryunofficial.entity.projectile.BoltEntity(ModEntities.BOLT.get(), helper.getLevel());
        bolt.initEntity(1, 1, 0, ModItems.BOLT.get().getDefaultInstance());
        CompoundTag piercing = new CompoundTag();
        piercing.putByte("PierceLevel", (byte) 1);
        bolt.readAdditionalSaveData(net.minecraft.world.level.storage.TagValueInput.create(
                net.minecraft.util.ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), piercing));
        Husk target = helper.spawnWithNoFreeWill(EntityType.HUSK, 1, 1, 1);
        try {
            Method hit = bolt.getClass().getDeclaredMethod("onHitEntity", net.minecraft.world.phys.EntityHitResult.class);
            Method canHit = bolt.getClass().getDeclaredMethod("canHitEntity", net.minecraft.world.entity.Entity.class);
            hit.setAccessible(true);
            canHit.setAccessible(true);
            hit.invoke(bolt, new net.minecraft.world.phys.EntityHitResult(target));
            helper.assertFalse((boolean) canHit.invoke(bolt, target), "Piercing bolt must not hit one entity repeatedly");
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Unable to exercise piercing collision", exception);
        } finally {
            thrown.discard();
            restored.discard();
            bolt.discard();
            target.discard();
        }
        helper.succeed();
    }

    public static void shield_breach_uses_native_blocking_duration(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ModItems.HALBERDS.iron.get().getDefaultInstance());
        helper.assertTrue(player.getSecondsToDisableBlocking() >= 5,
                "Halberd Shield Breach must reach the native 26.1 blocking system");
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ModItems.SPEARS.iron.get().getDefaultInstance());
        helper.assertTrue(player.getSecondsToDisableBlocking() == 0, "Spear must not disable shields");
        helper.succeed();
    }
    private MigrationGameTests() {}

    public static void addon_factory_uses_registered_properties(GameTestHelper helper) {
        var item = SpartanGameTests.ADDON_SPEAR.get();
        helper.assertTrue(BuiltInRegistries.ITEM.getKey(item).equals(
                Identifier.fromNamespaceAndPath("spartan_weaponry_test", "registered_spear")),
                "Addon factory must use the registration namespace and ID");
        var classification = SpartanWeaponryAPI.getWeaponClassification(item).orElseThrow();
        helper.assertTrue(classification.weaponItemType() == SpartanWeaponryAPI.WeaponItemType.SPEAR,
                "Addon spear classification is missing");
        helper.assertTrue(SpartanWeaponryAPI.getWeaponClassification(ModItems.SPEARS.iron.get()).isPresent(),
                "Built-in weapons must also be classified");
        helper.assertTrue(WeaponTraits.registry() != null && OilEffects.registry() != null,
                "API registry accessors must work after loading");
        helper.assertTrue(WeaponMaterial.colorRGB((byte) 255, (byte) 128, (byte) 0) == 0xFF8000,
                "Byte RGB components must be unsigned");
        helper.assertTrue(WeaponMaterial.colorRGB(-1, 999, 127) == 0x00FF7F,
                "Integer RGB components must be clamped");
        try {
            SpartanWeaponryAPI.createSpear(WeaponMaterial.IRON);
            helper.fail("The legacy factory must explain the required registration properties");
        } catch (IllegalStateException expected) {
            helper.assertTrue(expected.getMessage().contains("registerItem"), "Missing factory migration hint");
        }
        helper.succeed();
    }

    public static void oil_switch_preserves_coating(GameTestHelper helper) {
        boolean enabled = Config.INSTANCE.enableWeaponOil.get();
        boolean recipesDisabled = Config.INSTANCE.disableOilRecipes.get();
        Player attacker = helper.makeMockPlayer(GameType.SURVIVAL);
        Husk target = helper.spawnWithNoFreeWill(EntityType.HUSK, 1, 1, 1);
        try {
            helper.assertFalse(Config.INSTANCE.enableWeaponOil.getDefault(), "Oil must default to disabled");
            Config.INSTANCE.enableWeaponOil.set(true);
            Config.INSTANCE.enableWeaponOil.clearCache();
            ItemStack weapon = ModItems.SPEARS.iron.get().getDefaultInstance();
            IOilHandler oil = weapon.getCapability(ModCapabilities.OIL_CAPABILITY);
            helper.assertTrue(oil != null, "Oil capability must be registered before item tags load");
            oil.setEffect(OilEffects.UNDEAD.get(), OilHelper.makeOilStack(OilEffects.UNDEAD.get()));
            int uses = oil.getUsesLeft();
            CompoundTag coating = ItemStackDataHelper.getTag(weapon).copy();
            Config.INSTANCE.enableWeaponOil.set(false);
            Config.INSTANCE.enableWeaponOil.clearCache();
            helper.assertTrue(oil.useEffect(8.0F, helper.getLevel(), target, attacker, weapon) == 8.0F,
                    "Disabled oil must leave combat damage unchanged");
            helper.assertTrue(oil.getUsesLeft() == uses && coating.equals(ItemStackDataHelper.getTag(weapon)),
                    "Disabling oil must preserve stored coating and remaining uses");
            ItemStack saved = SpartanGameTests.parseStack(helper.getLevel().registryAccess(),
                    (CompoundTag) ItemStack.CODEC.encodeStart(
                            helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE), weapon).getOrThrow());
            Config.INSTANCE.enableWeaponOil.set(true);
            Config.INSTANCE.enableWeaponOil.clearCache();
            IOilHandler restored = saved.getCapability(ModCapabilities.OIL_CAPABILITY);
            helper.assertTrue(restored != null && restored.isOiled(), "Coating must survive stack persistence");
            helper.assertTrue(restored.getEffect().orElseThrow() == OilEffects.UNDEAD.get(),
                    "Persisted oil must retain its registry identity");
            helper.assertTrue(OilHelper.getOilFromStack(OilHelper.makeOilStack(OilEffects.UNDEAD.get())) == OilEffects.UNDEAD.get(),
                    "Oil item creation and lookup must preserve standard effect IDs");
            helper.assertTrue(OilHelper.makeOilStack(OilEffects.UNDEAD.get()).getHoverName().getContents()
                            instanceof net.minecraft.network.chat.contents.TranslatableContents name
                            && name.getKey().equals("item.spartan_weaponry_unofficial.weapon_oil.undead"),
                    "Oil names must distinguish the stored oil effect");
            ItemStack unknownOil = OilHelper.makeOilStack(OilEffects.NONE.get());
            ItemStackDataHelper.updateTag(unknownOil, tag -> {
                CompoundTag data = tag.getCompoundOrEmpty("Oil");
                data.putString("Effect", "missing_addon:removed_oil");
                data.putString("Potion", "not a valid:id");
                tag.put("Oil", data);
            });
            helper.assertTrue(OilHelper.getOilFromStack(unknownOil) == OilEffects.NONE.get(),
                    "Removed addon oils must retain the baseline no-effect fallback");
            helper.assertTrue(OilHelper.getPotionFromStack(unknownOil) == null,
                    "Invalid legacy potion identifiers must not crash oil tooltips");
            float damage = restored.useEffect(8.0F, helper.getLevel(), target, attacker, saved);
            helper.assertTrue(damage > 8.0F,
                    "Standard oil damage=" + damage + "; modifier=" + OilEffects.UNDEAD.get().getDamageModifier()
                            + "; enabled=" + Config.INSTANCE.enableWeaponOil.get()
                            + "; undead=" + target.getType().builtInRegistryHolder().is(net.minecraft.tags.EntityTypeTags.UNDEAD));
            Config.INSTANCE.disableOilRecipes.set(true);
            Config.INSTANCE.disableOilRecipes.clearCache();
            helper.assertTrue(org.xiyu.spartanweaponryunofficial.util.WeaponOilConfig.isEnabled()
                            && !org.xiyu.spartanweaponryunofficial.util.WeaponOilConfig.areRecipesEnabled(),
                    "Disabling oil recipes must leave existing coating effects enabled");
        } finally {
            Config.INSTANCE.enableWeaponOil.set(enabled);
            Config.INSTANCE.disableOilRecipes.set(recipesDisabled);
            Config.INSTANCE.enableWeaponOil.clearCache();
            Config.INSTANCE.disableOilRecipes.clearCache();
            target.discard();
        }
        helper.succeed();
    }

    public static void quiver_menu_tracks_source_and_rejects_bad_slots(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack quiver = ModItems.SMALL_ARROW_QUIVER.get().getDefaultInstance();
        player.getInventory().setItem(0, quiver);
        QuiverArrowMenu menu = new QuiverArrowMenu(1, player.getInventory(), quiver,
                QuiverBaseItem.SlotType.HOTBAR, 0);
        helper.assertTrue(menu.stillValid(player), "Menu must remain valid while the source quiver is present");
        helper.assertTrue(menu.quickMoveStack(player, -1).isEmpty()
                        && menu.quickMoveStack(player, Integer.MAX_VALUE).isEmpty(),
                "Out-of-range shift-click indices must not access the slot list");
        player.getInventory().setItem(0, Items.DIRT.getDefaultInstance());
        helper.assertFalse(menu.stillValid(player), "Replacing the source item must close its quiver menu");
        helper.succeed();
    }

    public static void quiver_deserialization_keeps_configured_capacity(GameTestHelper helper) {
        ItemStack quiver = ModItems.SMALL_ARROW_QUIVER.get().getDefaultInstance();
        int capacity = ((QuiverBaseItem) quiver.getItem()).getAmmoSlots();
        CompoundTag ammo = new CompoundTag();
        ammo.putInt("Size", Integer.MAX_VALUE);
        ListTag items = new ListTag();
        for (int slot : new int[] {0, 0, -1, capacity, Integer.MAX_VALUE}) {
            CompoundTag item = (CompoundTag) ItemStack.CODEC.encodeStart(
                    helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE),
                    new ItemStack(Items.ARROW, 2)).getOrThrow();
            item.putInt("Slot", slot);
            items.add(item);
        }
        ammo.put("Items", items);
        ItemStackDataHelper.updateTag(quiver, tag -> tag.put(QuiverBaseItem.NBT_AMMO, ammo));
        QuiverItemStackHandler handler = new QuiverItemStackHandler(quiver, capacity);
        helper.assertTrue(handler.getSlots() == capacity && handler.getStackInSlot(0).getCount() == 2,
                "Persisted size and duplicate slots must not resize or duplicate quiver contents");
        helper.assertFalse(handler.isEmpty(), "A quiver containing arrows must not be empty");
        helper.assertTrue(((QuiverBaseItem) quiver.getItem()).getTotalAmmoCount(quiver) == 2,
                "Ammo count must ignore duplicate and out-of-range entries");
        handler.extractItem(0, 2, false);
        helper.assertTrue(handler.isEmpty(), "Extracting the final arrows must empty the quiver");
        helper.succeed();
    }

    public static void throwing_weapon_recovery_preserves_identity(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ThrowingWeaponItem item = ModItems.THROWING_KNIVES.iron.get();
        ItemStack original = item.getDefaultInstance();
        helper.assertTrue(item.getUseAnimation(original) == ItemUseAnimation.TRIDENT,
                "Throwing weapons must use the throwing animation, not the native spear jab");
        helper.assertTrue(WeaponTraits.THROWABLE.get().getActionCallback().orElseThrow()
                        .getUseAnimation(original) == ItemUseAnimation.TRIDENT,
                "Throwable melee traits must retain their throwing animation");
        item.normalizeStackState(original, helper.getLevel(), true);
        UUID identity = ThrowingWeaponItem.getWeaponUuid(ItemStackDataHelper.getTag(original)).orElseThrow();
        ItemStackDataHelper.updateTag(original, tag -> tag.putInt(ThrowingWeaponItem.NBT_AMMO_USED, 1));
        player.getInventory().setItem(0, original);
        ThrowingWeaponEntity thrown = new ThrowingWeaponEntity(
                ModEntities.THROWING_WEAPON.get(), player, helper.getLevel(), original);
        thrown.setWeapon(original);
        thrown.pickup = net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup.ALLOWED;
        thrown.shakeTime = 0;
        try {
            Method attemptCatch = ThrowingWeaponEntity.class.getDeclaredMethod("attemptCatch", Player.class);
            attemptCatch.setAccessible(true);
            helper.assertTrue((boolean) attemptCatch.invoke(thrown, player), "Returned weapon must merge into its original stack");
            helper.assertTrue(ItemStackDataHelper.getTag(original).getIntOr(ThrowingWeaponItem.NBT_AMMO_USED, 0) == 0,
                    "Catching one thrown copy must restore exactly one ammo charge");
            helper.assertTrue(ThrowingWeaponItem.getWeaponUuid(ItemStackDataHelper.getTag(original)).orElseThrow().equals(identity),
                    "Catching must preserve original weapon identity");
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Unable to exercise thrown-weapon recovery", exception);
        } finally {
            thrown.discard();
        }
        helper.succeed();
    }
}
