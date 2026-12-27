package org.xiyu.spartanweaponryunofficial.gametest;

import java.util.function.Consumer;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.item.HeavyCrossbowItem;
import org.xiyu.spartanweaponryunofficial.util.ItemStackDataHelper;

public final class HeavyCrossbowAmmoGameTests {
    private HeavyCrossbowAmmoGameTests() {}

    public static void crossbow_needs_ammo_when_loading_ends(GameTestHelper helper) {
        Player player = player(helper, GameType.SURVIVAL);
        ItemStack crossbow = crossbow(player, new ItemStack(ModItems.BOLT.get()));
        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        finishLoading(crossbow, player);
        helper.assertFalse(charged(crossbow), "A crossbow must not load a bolt after the ammo is gone");

        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.BOLT.get()));
        finishLoading(crossbow, player);
        helper.assertTrue(charged(crossbow), "A crossbow must still load with ammo");
        helper.assertTrue(player.getOffhandItem().isEmpty(), "Loading must take the bolt");

        Player creative = player(helper, GameType.CREATIVE);
        creative.getAbilities().instabuild = true;
        ItemStack free = crossbow(creative, ItemStack.EMPTY);
        finishLoading(free, creative);
        helper.assertTrue(charged(free), "A creative crossbow must load without ammo");
        helper.succeed();
    }

    public static void refused_crossbow_shot_stays_loaded(GameTestHelper helper) {
        Player player = player(helper, GameType.SURVIVAL);
        ItemStack crossbow = crossbow(player, new ItemStack(ModItems.BOLT.get()));
        finishLoading(crossbow, player);
        helper.assertTrue(charged(crossbow), "The crossbow must be loaded first");

        Consumer<EntityJoinLevelEvent> refuse = event -> {
            if (event.getEntity() instanceof AbstractArrow arrow && arrow.getOwner() == player) event.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(EntityJoinLevelEvent.class, refuse);
        try {
            fire(crossbow, player);
        } finally {
            NeoForge.EVENT_BUS.unregister(refuse);
        }
        helper.assertTrue(charged(crossbow), "A refused shot must leave the crossbow loaded");
        helper.assertTrue(crossbow.getDamageValue() == 0, "A refused shot must not wear the crossbow");

        fire(crossbow, player);
        helper.assertFalse(charged(crossbow), "The next shot must fire");
        helper.assertTrue(crossbow.getDamageValue() == 1, "The next shot must wear the crossbow");
        helper.getLevel().getEntitiesOfClass(AbstractArrow.class, player.getBoundingBox().inflate(64.0),
                arrow -> arrow.getOwner() == player).forEach(AbstractArrow::discard);
        helper.succeed();
    }

    private static Player player(GameTestHelper helper, GameType mode) {
        Player player = helper.makeMockPlayer(mode);
        player.setPos(helper.absoluteVec(new Vec3(1.0, 2.0, 1.0)));
        return player;
    }

    private static ItemStack crossbow(Player player, ItemStack ammo) {
        ItemStack crossbow = ModItems.HEAVY_CROSSBOWS.iron.get().getDefaultInstance();
        player.setItemInHand(InteractionHand.MAIN_HAND, crossbow);
        player.setItemInHand(InteractionHand.OFF_HAND, ammo);
        return crossbow;
    }

    private static boolean charged(ItemStack crossbow) {
        return ItemStackDataHelper.getTag(crossbow).getBooleanOr(HeavyCrossbowItem.NBT_CHARGED, false);
    }

    private static void finishLoading(ItemStack crossbow, Player player) {
        HeavyCrossbowItem item = (HeavyCrossbowItem) crossbow.getItem();
        release(crossbow, player, item.getFullLoadTicks(crossbow, player.level()));
    }

    private static void fire(ItemStack crossbow, Player player) {
        HeavyCrossbowItem item = (HeavyCrossbowItem) crossbow.getItem();
        release(crossbow, player, item.getAimTicks(crossbow, player.level()));
    }

    private static void release(ItemStack crossbow, Player player, int usedTicks) {
        int remaining = crossbow.getItem().getUseDuration(crossbow, player) - usedTicks;
        player.startUsingItem(InteractionHand.MAIN_HAND);
        HeavyCrossbowGameTests.setUseItemState(player, crossbow, remaining);
        crossbow.getItem().releaseUsing(crossbow, player.level(), player, remaining);
        player.stopUsingItem();
    }
}
