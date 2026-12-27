package org.xiyu.spartanweaponryunofficial.gametest;

import java.util.List;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import org.xiyu.spartanweaponryunofficial.entity.projectile.ThrowingWeaponEntity;
import org.xiyu.spartanweaponryunofficial.init.ModEntities;
import org.xiyu.spartanweaponryunofficial.init.ModItems;

public final class ThrownWeaponGameTests {
    private ThrownWeaponGameTests() {}

    /** Runs the despawn timer out, without waiting a minute for it. */
    private static final class ExpiringKnife extends ThrowingWeaponEntity {
        private ExpiringKnife(Player shooter, GameTestHelper helper, ItemStack weapon) {
            super(ModEntities.THROWING_WEAPON.get(), shooter, helper.getLevel(), weapon);
        }

        private void expire() {
            this.despawnTicks = 1200;
            this.tickDespawn();
        }
    }

    public static void only_recoverable_throws_drop_on_despawn(GameTestHelper helper) {
        for (Pickup pickup : Pickup.values()) {
            int expected = pickup == Pickup.ALLOWED ? 1 : 0;
            int dropped = expire(helper, pickup);
            helper.assertTrue(dropped == expected,
                    "A despawning " + pickup + " throw dropped " + dropped + " weapons, not " + expected);
        }
        helper.succeed();
    }

    private static int expire(GameTestHelper helper, Pickup pickup) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 position = helper.absoluteVec(new Vec3(1.0, 2.0, 1.0));
        player.setPos(position);
        ItemStack weapon = ModItems.THROWING_KNIVES.iron.get().getDefaultInstance();
        ExpiringKnife knife = new ExpiringKnife(player, helper, weapon);
        knife.setWeapon(weapon);
        knife.setPos(position);
        knife.pickup = pickup;
        knife.expire();
        helper.assertTrue(knife.isRemoved(), "An expired throw must leave the world");
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                knife.getBoundingBox().inflate(2.0),
                item -> item.getItem().is(ModItems.THROWING_KNIVES.iron.get()));
        int count = drops.stream().mapToInt(item -> item.getItem().getCount()).sum();
        drops.forEach(ItemEntity::discard);
        return count;
    }
}
