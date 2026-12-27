package org.xiyu.spartanweaponryunofficial.gametest;

import java.util.function.Consumer;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.xiyu.spartanweaponryunofficial.init.ModItems;

public final class DynamiteGameTests {
    private DynamiteGameTests() {}

    public static void refused_dynamite_stays_in_hand(GameTestHelper helper) {
        Player player = player(helper);
        ItemStack dynamite = new ItemStack(ModItems.DYNAMITE.get(), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, dynamite);

        refused(player, () -> dynamite.getItem().use(player.level(), player, InteractionHand.MAIN_HAND));
        helper.assertTrue(dynamite.getCount() == 2, "A refused throw must keep the dynamite");

        dynamite.getItem().use(player.level(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(clearShots(helper, player) == 1, "The next throw must fly");
        helper.assertTrue(dynamite.getCount() == 1, "The next throw must spend one dynamite");
        helper.succeed();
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
