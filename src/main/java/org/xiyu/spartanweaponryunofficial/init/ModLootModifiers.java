package org.xiyu.spartanweaponryunofficial.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.loot.ConfigLootCondition;
import org.xiyu.spartanweaponryunofficial.loot.DecapitateLootModifier;
import org.xiyu.spartanweaponryunofficial.loot.LuckyThrowLootModifier;

import java.util.function.Supplier;

public class ModLootModifiers {
    public static final DeferredRegister<MapCodec<? extends net.minecraft.world.level.storage.loot.functions.LootItemFunction>> LOOT_FUNCTION_REGISTRY =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, ModSpartanWeaponry.ID);
    public static final Supplier<MapCodec<org.xiyu.spartanweaponryunofficial.merchant.villager.WeaponTradeFunction>> WEAPON_TRADE =
            LOOT_FUNCTION_REGISTRY.register("weapon_trade", () -> org.xiyu.spartanweaponryunofficial.merchant.villager.WeaponTradeFunction.CODEC);
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> REGISTRY = DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ModSpartanWeaponry.ID);

    // Loot condition type registry - now stores MapCodec directly (LootItemConditionType removed in MC 26.1)
    public static final DeferredRegister<MapCodec<? extends LootItemCondition>> LOOT_CONDITION_REGISTRY = DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, ModSpartanWeaponry.ID);

    // Loot Modifiers
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<DecapitateLootModifier>> DECAPITATE = REGISTRY.register("decapitate", () -> DecapitateLootModifier.DECAPITATE_CODEC);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<LuckyThrowLootModifier>> LUCKY_THROW = REGISTRY.register("lucky_throw", () -> LuckyThrowLootModifier.CODEC);

    // Loot Conditions - register the MapCodec directly
    public static final Supplier<MapCodec<ConfigLootCondition>> CONFIG_ENABLED = LOOT_CONDITION_REGISTRY.register("new_heads_enabled", () -> ConfigLootCondition.CODEC);
}
