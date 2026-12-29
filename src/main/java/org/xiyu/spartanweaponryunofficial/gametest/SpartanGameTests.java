package org.xiyu.spartanweaponryunofficial.gametest;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;

public final class SpartanGameTests {
    private static final DeferredRegister.Items ADDON_ITEMS = DeferredRegister.createItems("spartan_weaponry_test");
    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.Item> ADDON_SPEAR =
            ADDON_ITEMS.registerItem("registered_spear", properties ->
                    org.xiyu.spartanweaponryunofficial.api.SpartanWeaponryAPI.createSpear(
                            org.xiyu.spartanweaponryunofficial.api.WeaponMaterial.IRON, properties));
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, ModSpartanWeaponry.ID);

    private SpartanGameTests() {}

    public static void register(IEventBus modBus) {
        if (!GameTestHooks.isGametestEnabled()) return;
        ADDON_ITEMS.register(modBus);
        Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("preserves_special_crossbow_projectiles", HeavyCrossbowGameTests::preserves_special_crossbow_projectiles);
        tests.put("multishot_survives_reload_without_duplicating_ammo", HeavyCrossbowGameTests::multishot_survives_reload_without_duplicating_ammo);
        tests.put("crossbow_needs_ammo_when_loading_ends", HeavyCrossbowAmmoGameTests::crossbow_needs_ammo_when_loading_ends);
        tests.put("refused_crossbow_shot_stays_loaded", HeavyCrossbowAmmoGameTests::refused_crossbow_shot_stays_loaded);
        tests.put("heavy_crossbow_arrows_pierce_armor", WeaponBehaviorGameTests::heavy_crossbow_arrows_pierce_armor);
        tests.put("incendiary_and_hydrodynamic_are_exclusive", WeaponBehaviorGameTests::incendiary_and_hydrodynamic_are_exclusive);
        tests.put("throwable_traits_preserve_addon_enchantments", WeaponBehaviorGameTests::throwable_traits_preserve_addon_enchantments);
        tests.put("harvest_respects_protection", ProtectionGameTests::harvest_respects_protection);
        tests.put("creative_harvest_respects_protection", ProtectionGameTests::creative_harvest_respects_protection);
        tests.put("stick_conversion_respects_protection", ProtectionGameTests::stick_conversion_respects_protection);
        tests.put("creative_offhand_stick_respects_protection", ProtectionGameTests::creative_offhand_stick_respects_protection);
        tests.put("quiver_respects_reserved_arrows", ProtectionGameTests::quiver_respects_reserved_arrows);
        tests.put("refused_dynamite_stays_in_hand", DynamiteGameTests::refused_dynamite_stays_in_hand);
        tests.put("throwing_enchantments_are_opt_in_for_daggers", WeaponBehaviorGameTests::throwing_enchantments_are_opt_in_for_daggers);
        tests.put("spears_have_reach_one", WeaponBehaviorGameTests::spears_have_reach_one);
        tests.put("throwing_weapon_normalization_handles_expanse", WeaponBehaviorGameTests::throwing_weapon_normalization_handles_expanse);
        tests.put("refused_longbow_shot_costs_nothing", RangedAmmoGameTests::refused_longbow_shot_costs_nothing);
        tests.put("refused_throw_costs_nothing", RangedAmmoGameTests::refused_throw_costs_nothing);
        tests.put("addon_factory_uses_registered_properties", MigrationGameTests::addon_factory_uses_registered_properties);
        tests.put("oil_switch_preserves_coating", MigrationGameTests::oil_switch_preserves_coating);
        tests.put("quiver_menu_tracks_source_and_rejects_bad_slots", MigrationGameTests::quiver_menu_tracks_source_and_rejects_bad_slots);
        tests.put("quiver_shift_click_saves_the_new_count", QuiverSavingGameTests::quiver_shift_click_saves_the_new_count);
        tests.put("quiver_handlers_see_each_other", QuiverSavingGameTests::quiver_handlers_see_each_other);
        tests.put("quiver_keeps_enchanted_ammo", QuiverSavingGameTests::quiver_keeps_enchanted_ammo);
        tests.put("quiver_deserialization_keeps_configured_capacity", MigrationGameTests::quiver_deserialization_keeps_configured_capacity);
        tests.put("throwing_weapon_recovery_preserves_identity", MigrationGameTests::throwing_weapon_recovery_preserves_identity);
        tests.put("only_recoverable_throws_drop_on_despawn", ThrownWeaponGameTests::only_recoverable_throws_drop_on_despawn);
        tests.put("trade_registry_preserves_config_and_prices", MigrationGameTests::trade_registry_preserves_config_and_prices);
        tests.put("oil_recipe_stream_and_loot_injection_survive_migration", MigrationGameTests::oil_recipe_stream_and_loot_injection_survive_migration);
        tests.put("lucky_throw_only_grows_loot", LuckyThrowGameTests::lucky_throw_only_grows_loot);
        tests.put("projectile_damage_and_piercing_survive_migration", MigrationGameTests::projectile_damage_and_piercing_survive_migration);
        tests.put("shield_breach_uses_native_blocking_duration", MigrationGameTests::shield_breach_uses_native_blocking_duration);
        if (net.neoforged.fml.ModList.get().isLoaded("curios"))
            tests.put("equipped_quiver_retains_menu_source", CuriosGameTests::equipped_quiver_retains_menu_source);
        tests.forEach((name, function) -> FUNCTIONS.register(name, () -> function));
        FUNCTIONS.register(modBus);
        modBus.addListener((RegisterGameTestsEvent event) -> tests.forEach((name, function) -> {
            Identifier id = Identifier.fromNamespaceAndPath(ModSpartanWeaponry.ID, name);
            var environment = event.registerEnvironment(id);
            var data = new TestData<>(environment,
                    Identifier.fromNamespaceAndPath(ModSpartanWeaponry.ID, "empty"),
                    240, 0, true);
            event.registerTest(id, new FunctionGameTestInstance(
                    net.minecraft.resources.ResourceKey.create(Registries.TEST_FUNCTION, id), data));
        }));
    }

    static CompoundTag saveEntity(Entity entity, GameTestHelper helper) {
        ProblemReporter.Collector problems = new ProblemReporter.Collector();
        TagValueOutput output = TagValueOutput.createWithContext(
                problems, helper.getLevel().registryAccess());
        entity.saveWithoutId(output);
        helper.assertTrue(problems.isEmpty(), "Entity persistence must not discard codec errors: " + problems.getReport());
        return output.buildResult();
    }

    static ItemStack parseStack(RegistryAccess registries, CompoundTag tag) {
        return ItemStack.OPTIONAL_CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag)
                .getOrThrow();
    }
}
