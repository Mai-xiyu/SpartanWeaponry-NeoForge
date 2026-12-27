package org.xiyu.spartanweaponryunofficial.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import org.xiyu.spartanweaponryunofficial.capability.QuiverItemStackHandler;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.inventory.QuiverArrowMenu;
import org.xiyu.spartanweaponryunofficial.item.QuiverBaseItem;

public final class QuiverSavingGameTests {
    private QuiverSavingGameTests() {}

    public static void quiver_shift_click_saves_the_new_count(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack quiver = quiver();
        handler(quiver).insertItem(0, new ItemStack(Items.ARROW, 10), false);
        player.getInventory().setItem(0, quiver);
        player.getInventory().setItem(9, new ItemStack(Items.ARROW, 20));
        QuiverArrowMenu menu = new QuiverArrowMenu(1, player.getInventory(), quiver,
                QuiverBaseItem.SlotType.HOTBAR, 0);

        menu.quickMoveStack(player, slotOf(menu, player, 9));
        helper.assertTrue(player.getInventory().getItem(9).isEmpty(), "Shift-click must move the arrows into the quiver");
        assertTotal(helper, quiver, player, "After a shift-click into the quiver");

        // Leave room for only a part of the stack, so the quiver keeps the rest.
        for (int i = 1; i < 36; i++) player.getInventory().setItem(i, new ItemStack(Items.DIRT, 64));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.DIRT, 64));
        player.getInventory().setItem(9, new ItemStack(Items.ARROW, 44));
        handler(quiver).extractItem(0, 64, false);
        handler(quiver).insertItem(0, new ItemStack(Items.ARROW, 30), false);
        menu.quickMoveStack(player, 0);
        helper.assertTrue(player.getInventory().getItem(9).getCount() == 64, "Shift-click must fill the arrow stack");
        helper.assertTrue(saved(quiver) == 10, "The quiver must save the 10 arrows that are left, not " + saved(quiver));
        helper.succeed();
    }

    public static void quiver_handlers_see_each_other(GameTestHelper helper) {
        ItemStack quiver = quiver();
        QuiverItemStackHandler open = handler(quiver);
        handler(quiver).insertItem(0, new ItemStack(Items.ARROW, 10), false);
        helper.assertTrue(open.getStackInSlot(0).getCount() == 10, "An open quiver must show arrows picked up meanwhile");
        open.insertItem(1, new ItemStack(Items.SPECTRAL_ARROW, 3), false);
        helper.assertTrue(saved(quiver) == 13, "Saving an open quiver must keep arrows picked up meanwhile");
        handler(quiver).extractItem(0, 64, false);
        helper.assertTrue(open.extractItem(0, 64, false).isEmpty(), "Arrows taken elsewhere must not be taken twice");
        helper.succeed();
    }

    public static void quiver_keeps_enchanted_ammo(GameTestHelper helper) {
        ItemStack quiver = quiver();
        ItemStack arrows = new ItemStack(Items.ARROW, 5);
        arrows.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.UNBREAKING), 1);
        handler(quiver).insertItem(0, arrows.copy(), false);
        ItemStack loaded = handler(quiver).getStackInSlot(0);
        helper.assertTrue(ItemStack.isSameItemSameComponents(arrows, loaded) && loaded.getCount() == 5,
                "Ammo with data from a datapack registry must survive saving");
        helper.succeed();
    }

    private static ItemStack quiver() {
        return ModItems.SMALL_ARROW_QUIVER.get().getDefaultInstance();
    }

    private static QuiverItemStackHandler handler(ItemStack quiver) {
        return new QuiverItemStackHandler(quiver, ((QuiverBaseItem) quiver.getItem()).getAmmoSlots());
    }

    /** Counts what a fresh handler reads back from the stack. */
    private static int saved(ItemStack quiver) {
        QuiverItemStackHandler handler = handler(quiver);
        int count = 0;
        for (int i = 0; i < handler.getSlots(); i++) count += handler.getStackInSlot(i).getCount();
        return count;
    }

    private static void assertTotal(GameTestHelper helper, ItemStack quiver, Player player, String when) {
        int carried = player.getInventory().countItem(Items.ARROW);
        helper.assertTrue(saved(quiver) + carried == 30,
                when + " there must be 30 arrows, not " + saved(quiver) + " saved and " + carried + " carried");
    }

    private static int slotOf(QuiverArrowMenu menu, Player player, int inventorySlot) {
        for (Slot slot : menu.slots)
            if (slot.container == player.getInventory() && slot.getContainerSlot() == inventorySlot) return slot.index;
        throw new IllegalStateException("No menu slot for inventory slot " + inventorySlot);
    }
}
