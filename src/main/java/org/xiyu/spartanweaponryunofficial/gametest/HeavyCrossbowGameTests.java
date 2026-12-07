package org.xiyu.spartanweaponryunofficial.gametest;

import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.entity.projectile.ArrowBaseEntity;
import org.xiyu.spartanweaponryunofficial.entity.projectile.BoltEntity;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.item.HeavyCrossbowItem;
import org.xiyu.spartanweaponryunofficial.util.Config;
import org.xiyu.spartanweaponryunofficial.util.ItemStackDataHelper;

public final class HeavyCrossbowGameTests {
    private HeavyCrossbowGameTests() {}

    public static void multishot_survives_reload_without_duplicating_ammo(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.0, 2.0, 1.0)));
        boolean originalMode = Config.INSTANCE.useBoltsForCrossbows.get();
        try {
            for (boolean bolts : new boolean[] {true, false}) {
                Config.INSTANCE.useBoltsForCrossbows.set(bolts);
                HeavyCrossbowItem crossbowItem =
                        (HeavyCrossbowItem) ModItems.HEAVY_CROSSBOWS.iron.get();
                ItemStack crossbow = crossbowItem.getDefaultInstance();
                crossbow.enchant(helper.getLevel().registryAccess()
                        .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.MULTISHOT), 1);
                Item ammoItem = bolts ? ModItems.BOLT.get() : ModItems.IRON_ARROW.get();
                ItemStack ammo = new ItemStack(ammoItem, 5);
                player.setItemInHand(InteractionHand.MAIN_HAND, crossbow);
                player.setItemInHand(InteractionHand.OFF_HAND, ammo);
                helper.assertTrue(crossbowItem.use(player.level(), player, InteractionHand.MAIN_HAND)
                        .consumesAction(), "Multishot crossbow must start loading");
                int remaining = crossbowItem.getUseDuration(crossbow, player)
                        - crossbowItem.getFullLoadTicks(crossbow, player.level());
                setUseItemState(player, crossbow, remaining);
                crossbowItem.releaseUsing(crossbow, player.level(), player, remaining);
                player.stopUsingItem();
                helper.assertTrue(ammo.getCount() == 4, "Multishot must consume exactly one projectile");

                ItemStack restored = SpartanGameTests.parseStack(helper.getLevel().registryAccess(),
                        (CompoundTag) ItemStack.CODEC.encodeStart(helper.getLevel().registryAccess()
                                .createSerializationContext(NbtOps.INSTANCE), crossbow).getOrThrow());
                assertStoredProjectile(helper, restored, ammoItem);
                helper.assertTrue(ItemStackDataHelper.getTag(restored).getBooleanOr(
                        HeavyCrossbowItem.NBT_CHARGED, false), "Reloaded crossbow must remain charged");
                player.setItemInHand(InteractionHand.MAIN_HAND, restored);
                helper.assertTrue(crossbowItem.use(player.level(), player, InteractionHand.MAIN_HAND)
                        .consumesAction(), "Reloaded crossbow must start aiming");
                remaining = crossbowItem.getUseDuration(restored, player)
                        - crossbowItem.getAimTicks(restored, player.level());
                setUseItemState(player, restored, remaining);
                crossbowItem.releaseUsing(restored, player.level(), player, remaining);
                player.stopUsingItem();
                List<AbstractArrow> projectiles = helper.getLevel().getEntitiesOfClass(
                        AbstractArrow.class, player.getBoundingBox().inflate(64.0),
                        projectile -> projectile.getOwner() == player);
                try {
                    helper.assertTrue(projectiles.size() == 3, "Reloaded multishot must fire three projectiles");
                    helper.assertTrue(projectiles.stream().filter(projectile ->
                            projectile.pickup == AbstractArrow.Pickup.ALLOWED).count() == 1,
                            "Only one multishot projectile may be recovered in survival");
                    helper.assertTrue(projectiles.stream().filter(projectile ->
                            projectile.pickup == AbstractArrow.Pickup.CREATIVE_ONLY).count() == 2,
                            "Both multishot copies must require creative pickup");
                    helper.assertTrue(ammo.getCount() == 4, "Firing must not consume additional ammunition");
                    helper.assertFalse(ItemStackDataHelper.getTag(restored).getBooleanOr(
                            HeavyCrossbowItem.NBT_CHARGED, false), "Firing must clear the charge");
                    helper.assertTrue(restored.getDamageValue() == 3,
                            "Multishot must apply its crossbow durability cost");
                } finally {
                    projectiles.forEach(Entity::discard);
                }
            }
            helper.succeed();
        } finally {
            player.stopUsingItem();
            Config.INSTANCE.useBoltsForCrossbows.set(originalMode);
        }
    }

    public static void preserves_special_crossbow_projectiles(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        player.setPos(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.0, 2.0, 1.0)));
        boolean originalMode = Config.INSTANCE.useBoltsForCrossbows.get();

        Config.INSTANCE.useBoltsForCrossbows.set(true);
        runScenario(
                helper,
                player,
                ModItems.NETHERITE_BOLT.get(),
                "Bolt",
                () ->
                        runScenario(
                                helper,
                                player,
                                ModItems.TIPPED_NETHERITE_BOLT.get(),
                                "Bolt",
                                () -> {
                                    Config.INSTANCE.useBoltsForCrossbows.set(false);
                                    runScenario(
                                            helper,
                                            player,
                                            ModItems.NETHERITE_ARROW.get(),
                                            "Arrow",
                                            () ->
                                                    runScenario(
                                                            helper,
                                                            player,
                                                            ModItems.TIPPED_NETHERITE_ARROW.get(),
                                                            "Arrow",
                                                            () -> {
                                                                Config.INSTANCE.useBoltsForCrossbows
                                                                        .set(originalMode);
                                                                helper.succeed();
                                                            }));
                                }));
    }

    private static void runScenario(
            GameTestHelper helper,
            Player player,
            Item ammoItem,
            String entityNbtKey,
            Runnable next) {
        player.stopUsingItem();
        HeavyCrossbowItem crossbowItem =
                (HeavyCrossbowItem) ModItems.HEAVY_CROSSBOWS.netherite.get();
        ItemStack crossbow = crossbowItem.getDefaultInstance();
        ItemStack ammo = new ItemStack(ammoItem);
        player.setItemInHand(InteractionHand.MAIN_HAND, crossbow);
        player.setItemInHand(InteractionHand.OFF_HAND, ammo);

        if (!crossbowItem
                .use(player.level(), player, InteractionHand.MAIN_HAND)
                .consumesAction()) {
            helper.fail("Heavy crossbow refused supported projectile " + ammoItem);
            return;
        }

        int useDuration = crossbowItem.getUseDuration(crossbow, player);
        setUseItemState(
                player,
                crossbow,
                useDuration - crossbowItem.getFullLoadTicks(crossbow, player.level()));
        crossbowItem.releaseUsing(
                crossbow,
                player.level(),
                player,
                useDuration - crossbowItem.getFullLoadTicks(crossbow, player.level()));
        assertStoredProjectile(helper, crossbow, ammoItem);

        crossbowItem.releaseUsing(crossbow, player.level(), player, useDuration);
        helper.runAfterDelay(
                1,
                () -> {
                    AbstractArrow projectile = findProjectile(helper, player, ammoItem);
                    if (projectile == null) return;

                    CompoundTag entityData = SpartanGameTests.saveEntity(projectile, helper);
                    ItemStack fired =
                            SpartanGameTests.parseStack(player.level().registryAccess(), entityData.getCompoundOrEmpty(entityNbtKey));
                    if (!fired.is(ammoItem)) {
                        helper.fail(
                                "Crossbow fired " + fired.getItem() + " instead of " + ammoItem);
                        return;
                    }
                    WeaponBehaviorGameTests.hitArmoredTarget(helper, projectile, true);
                    next.run();
                });
    }

    private static void assertStoredProjectile(
            GameTestHelper helper, ItemStack crossbow, Item item) {
        CompoundTag crossbowTag = ItemStackDataHelper.getTag(crossbow);
        ItemStack stored =
                SpartanGameTests.parseStack(helper.getLevel().registryAccess(), crossbowTag.getCompoundOrEmpty(HeavyCrossbowItem.NBT_PROJECTILE));
        if (!stored.is(item))
            helper.fail(
                    "Crossbow stored "
                            + stored.getItem()
                            + " instead of "
                            + item
                            + "; tag="
                            + crossbowTag);
    }

    private static AbstractArrow findProjectile(
            GameTestHelper helper, Player player, Item ammoItem) {
        AABB searchBox = player.getBoundingBox().inflate(64.0);
        if (ammoItem.getClass().getSimpleName().contains("Bolt")) {
            List<BoltEntity> bolts =
                    helper.getLevel()
                            .getEntitiesOfClass(BoltEntity.class, searchBox, Entity::isAlive);
            if (!bolts.isEmpty()) return bolts.get(0);
        } else {
            List<ArrowBaseEntity> arrows =
                    helper.getLevel()
                            .getEntitiesOfClass(ArrowBaseEntity.class, searchBox, Entity::isAlive);
            if (!arrows.isEmpty()) return arrows.get(0);
        }
        helper.fail("Crossbow did not spawn a projectile for " + ammoItem);
        return null;
    }

    private static void setUseItemState(
            Player player, ItemStack useItem, int useItemRemainingTicks) {
        try {
            Field useItemField = LivingEntity.class.getDeclaredField("useItem");
            Field remainingField = LivingEntity.class.getDeclaredField("useItemRemaining");
            useItemField.setAccessible(true);
            remainingField.setAccessible(true);
            useItemField.set(player, useItem);
            remainingField.setInt(player, useItemRemainingTicks);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Unable to prepare mock player use state", exception);
        }
    }
}
