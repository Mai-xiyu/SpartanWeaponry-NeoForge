package org.xiyu.spartanweaponryunofficial.gametest;

import java.util.function.Consumer;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.item.ThrowingWeaponItem;
import org.xiyu.spartanweaponryunofficial.util.ItemStackDataHelper;

public final class RangedAmmoGameTests {
    private RangedAmmoGameTests() {}

    public static void refused_longbow_shot_costs_nothing(GameTestHelper helper) {
        Player player = player(helper);
        ItemStack longbow = ModItems.LONGBOWS.iron.get().getDefaultInstance();
        ItemStack arrows = new ItemStack(Items.ARROW, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, longbow);
        player.setItemInHand(InteractionHand.OFF_HAND, arrows);

        refused(player, () -> release(longbow, player));
        helper.assertTrue(arrows.getCount() == 2, "A refused shot must keep the arrow");
        helper.assertTrue(longbow.getDamageValue() == 0, "A refused shot must not wear the longbow");

        release(longbow, player);
        helper.assertTrue(clearShots(helper, player) == 1, "The next shot must fire one arrow");
        helper.assertTrue(arrows.getCount() == 1, "The next shot must spend one arrow");
        helper.assertTrue(longbow.getDamageValue() == 1, "The next shot must wear the longbow");

        release(longbow, player);
        clearShots(helper, player);
        helper.assertTrue(player.getOffhandItem().isEmpty(), "The last arrow must leave the hand");
        helper.succeed();
    }

    public static void refused_throw_costs_nothing(GameTestHelper helper) {
        Player player = player(helper);
        ThrowingWeaponItem item = ModItems.THROWING_KNIVES.iron.get();
        ItemStack knives = item.getDefaultInstance();
        item.normalizeStackState(knives, helper.getLevel(), true);
        knives.setDamageValue(5);
        player.setItemInHand(InteractionHand.MAIN_HAND, knives);

        refused(player, () -> release(knives, player));
        helper.assertTrue(ammoUsed(knives) == 0, "A refused throw must keep its ammo");
        helper.assertTrue(knives.getDamageValue() == 5, "A refused throw must not touch the durability");

        release(knives, player);
        helper.assertTrue(clearShots(helper, player) == 1, "The next throw must fly");
        helper.assertTrue(ammoUsed(knives) == 1, "The next throw must spend one ammo");
        helper.succeed();
    }

    private static int ammoUsed(ItemStack stack) {
        return ItemStackDataHelper.getTag(stack).getIntOr(ThrowingWeaponItem.NBT_AMMO_USED, 0);
    }

    private static void release(ItemStack weapon, Player player) {
        int remaining = weapon.getItem().getUseDuration(weapon, player) - 100;
        weapon.getItem().releaseUsing(weapon, player.level(), player, remaining);
    }

    private static Player player(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(helper.absoluteVec(new Vec3(1.0, 2.0, 1.0)));
        return player;
    }

    /** Runs a shot while the level refuses every projectile of this player. */
    private static void refused(Player player, Runnable shot) {
        Consumer<EntityJoinLevelEvent> refuse = event -> {
            if (event.getEntity() instanceof Projectile projectile && projectile.getOwner() == player)
                event.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(EntityJoinLevelEvent.class, refuse);
        try {
            shot.run();
        } finally {
            NeoForge.EVENT_BUS.unregister(refuse);
        }
    }

    private static int clearShots(GameTestHelper helper, Player player) {
        var shots = helper.getLevel().getEntitiesOfClass(Projectile.class, player.getBoundingBox().inflate(64.0),
                projectile -> projectile.getOwner() == player);
        shots.forEach(Projectile::discard);
        return shots.size();
    }
}
