package org.xiyu.spartanweaponryunofficial.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import org.xiyu.spartanweaponryunofficial.init.ModCapabilities;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.inventory.QuiverArrowMenu;
import org.xiyu.spartanweaponryunofficial.item.QuiverBaseItem;
import org.xiyu.spartanweaponryunofficial.util.QuiverHelper;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosCapability;

/** Only registered when the optional Curios mod is loaded. */
public final class CuriosGameTests {
    public static void equipped_quiver_retains_menu_source(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var inventory = CuriosApi.getCuriosInventory(player).orElseThrow();
        inventory.loadDatapacks();
        var back = inventory.getStacksHandler("back").orElseThrow().getStacks();
        ItemStack quiver = ModItems.SMALL_ARROW_QUIVER.get().getDefaultInstance();
        helper.assertTrue(quiver.getCapability(CuriosCapability.ITEM) != null, "Quiver must expose Curios capability");
        back.setStackInSlot(0, quiver);
        helper.assertTrue(QuiverHelper.getQuiverCurio(player).orElseThrow().stack() == quiver,
                "Equipped quiver must be discoverable without a hotbar copy");
        var menu = new QuiverArrowMenu(1, player.getInventory(), quiver, QuiverBaseItem.SlotType.CURIO, -1, "back", 0);
        helper.assertTrue(menu.stillValid(player), "Curios menu must track its actual slot");
        var ammo = quiver.getCapability(ModCapabilities.QUIVER_ITEM_CAPABILITY);
        ammo.insertItem(0, new ItemStack(Items.ARROW, 5), false);
        var slot = CuriosApi.getCuriosInventory(player).orElseThrow().findCurio("back", 0).orElseThrow().slotContext();
        var curio = quiver.getCapability(CuriosCapability.ITEM);
        var sync = curio.writeSyncData(slot);
        ItemStack copy = ModItems.SMALL_ARROW_QUIVER.get().getDefaultInstance();
        copy.getCapability(CuriosCapability.ITEM).readSyncData(slot, sync);
        helper.assertTrue(((QuiverBaseItem) copy.getItem()).getTotalAmmoCount(copy) == 5,
                "Curios custom sync must retain quiver ammunition");
        back.setStackInSlot(0, ItemStack.EMPTY);
        helper.assertFalse(menu.stillValid(player), "Unequipping quiver must invalidate its menu");
        helper.succeed();
    }
}
