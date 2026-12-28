package org.xiyu.spartanweaponryunofficial.gametest;

import java.util.List;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import org.xiyu.spartanweaponryunofficial.event.CommonEventHandler;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.item.ThrowingWeaponItem;
import org.xiyu.spartanweaponryunofficial.util.ItemStackDataHelper;

public final class ThrowingWeaponTossGameTests {
    private ThrowingWeaponTossGameTests() {}

    private static ItemStack usedKnives(int ammoUsed) {
        ItemStack stack = ModItems.THROWING_KNIVES.iron.get().getDefaultInstance();
        ItemStackDataHelper.updateTag(stack, tag -> tag.putInt(ThrowingWeaponItem.NBT_AMMO_USED, ammoUsed));
        return stack;
    }

    public static void tossing_empty_knives_preserves_the_stack(GameTestHelper helper) {
        for (GameType mode : List.of(GameType.SURVIVAL, GameType.CREATIVE)) {
            var player = helper.makeMockPlayer(mode);
            var inventory = player.getInventory();
            for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
                inventory.setItem(slot, new ItemStack(Items.STONE));
            }
            ItemStack empty = usedKnives(ModItems.THROWING_KNIVES.iron.get().getMaxAmmoBase());
            var entity = new ItemEntity(helper.getLevel(), 0, 0, 0, empty.copy());
            var toss = new ItemTossEvent(entity, player);
            CommonEventHandler.onItemToss(toss);
            helper.assertTrue(!toss.isCanceled() && ItemStack.matches(entity.getItem(), empty),
                    "A full " + mode + " inventory must leave the placeholder on the ground");

            inventory.setItem(0, ItemStack.EMPTY);
            CommonEventHandler.onItemToss(toss);
            helper.assertTrue(toss.isCanceled() && ItemStack.matches(inventory.getItem(0), empty),
                    "An open slot must receive the placeholder in " + mode);
        }
        helper.succeed();
    }
}
