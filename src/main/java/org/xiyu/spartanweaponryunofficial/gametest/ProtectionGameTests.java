package org.xiyu.spartanweaponryunofficial.gametest;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.TriState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import org.xiyu.spartanweaponryunofficial.api.WeaponTraits;
import org.xiyu.spartanweaponryunofficial.api.trait.HarvesterWeaponTrait;
import org.xiyu.spartanweaponryunofficial.init.ModCapabilities;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.item.QuiverBaseItem;
import org.xiyu.spartanweaponryunofficial.util.ItemStackDataHelper;

public final class ProtectionGameTests {
    private ProtectionGameTests() {}

    public static void harvest_respects_protection(GameTestHelper helper) {
        checkHarvest(helper, player(helper));
    }

    public static void creative_harvest_respects_protection(GameTestHelper helper) {
        FakePlayer player = player(helper);
        player.setGameMode(GameType.CREATIVE);
        helper.assertTrue(player.isCreative(), "The harvester must be in creative mode");
        checkHarvest(helper, player);
    }

    private static void checkHarvest(GameTestHelper helper, Player player) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.SCYTHES.iron.get().getDefaultInstance());
        BlockPos crop = BlockPos.ZERO;
        helper.setBlock(crop.below(), Blocks.FARMLAND);
        var ripe = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7);
        helper.setBlock(crop, ripe);
        BlockPos pos = helper.absolutePos(crop);
        var context = new UseOnContext(player, InteractionHand.MAIN_HAND, hit(pos));
        var harvester = (HarvesterWeaponTrait) WeaponTraits.HARVESTER.get();

        denyBreak(player, pos, () -> harvester.useOn(context));
        helper.assertTrue(helper.getBlockState(crop).equals(ripe), "Protected wheat must stay ripe");
        helper.assertItemEntityNotPresent(Items.WHEAT, crop, 1.0);

        harvester.useOn(context);
        helper.assertTrue(helper.getBlockState(crop).equals(Blocks.WHEAT.defaultBlockState()),
                "An allowed harvest must replant the wheat");
        helper.assertItemEntityPresent(Items.WHEAT, crop, 1.0);
        helper.succeed();
    }

    public static void stick_conversion_respects_protection(GameTestHelper helper) {
        checkStickConversion(helper, player(helper), InteractionHand.MAIN_HAND);
    }

    public static void creative_offhand_stick_respects_protection(GameTestHelper helper) {
        FakePlayer player = player(helper);
        player.setGameMode(GameType.CREATIVE);
        helper.assertTrue(player.isCreative(), "The stick user must be in creative mode");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        checkStickConversion(helper, player, InteractionHand.OFF_HAND);
    }

    private static void checkStickConversion(GameTestHelper helper, Player player, InteractionHand hand) {
        ItemStack sticks = new ItemStack(Items.STICK, 2);
        player.setItemInHand(hand, sticks);
        BlockPos grass = BlockPos.ZERO;
        helper.setBlock(grass.below(), Blocks.DIRT);
        helper.setBlock(grass, Blocks.SHORT_GRASS);
        BlockPos pos = helper.absolutePos(grass);

        var refused = new PlayerInteractEvent.RightClickBlock(player, hand, pos, hit(pos));
        refused.setUseItem(TriState.FALSE);
        NeoForge.EVENT_BUS.post(refused);
        Runnable click = () -> NeoForge.EVENT_BUS.post(
                new PlayerInteractEvent.RightClickBlock(player, hand, pos, hit(pos)));
        denyBreak(player, pos, click);
        helper.assertTrue(helper.getBlockState(grass).is(Blocks.SHORT_GRASS), "Protected grass must remain");
        helper.assertTrue(sticks.getCount() == 2 && !player.getCooldowns().isOnCooldown(sticks),
                "A refused conversion must cost no sticks or cooldown");
        helper.assertItemEntityNotPresent(ModItems.SIMPLE_HANDLE.get(), grass, 1.0);

        click.run();
        helper.assertTrue(helper.getBlockState(grass).isAir() && sticks.getCount() == 1,
                "An allowed conversion must remove the grass and use one stick");
        helper.assertItemEntityPresent(ModItems.SIMPLE_HANDLE.get(), grass, 1.0);
        helper.succeed();
    }

    public static void quiver_respects_reserved_arrows(GameTestHelper helper) {
        Player player = player(helper);
        ItemStack quiver = ModItems.SMALL_ARROW_QUIVER.get().getDefaultInstance();
        ItemStackDataHelper.updateTag(quiver, tag -> tag.putBoolean(QuiverBaseItem.NBT_AMMO_COLLECT, true));
        player.getInventory().setItem(0, quiver);
        var handler = quiver.getCapability(ModCapabilities.QUIVER_ITEM_CAPABILITY);
        helper.assertTrue(handler != null && handler.isEmpty(), "The quiver must start empty");
        var arrows = new ItemEntity(helper.getLevel(), player.getX(), player.getY(), player.getZ(),
                new ItemStack(Items.ARROW, 3));
        arrows.setNoPickUpDelay();
        arrows.setTarget(UUID.randomUUID());
        helper.assertTrue(helper.getLevel().addFreshEntity(arrows), "The arrows must spawn in the level");

        arrows.playerTouch(player);
        helper.assertTrue(arrows.isAlive() && arrows.getItem().getCount() == 3 && handler.isEmpty(),
                "Arrows reserved for another player must stay on the ground");
        arrows.setTarget(player.getUUID());
        var refused = new ItemEntityPickupEvent.Pre(player, arrows);
        refused.setCanPickup(TriState.FALSE);
        NeoForge.EVENT_BUS.post(refused);
        helper.assertTrue(arrows.getItem().getCount() == 3 && handler.isEmpty(),
                "A refused pickup must leave all arrows outside the quiver");

        arrows.playerTouch(player);
        helper.assertTrue(!handler.isEmpty(),
                "The intended player must be able to collect the arrows into the quiver");
        helper.succeed();
    }

    private static FakePlayer player(GameTestHelper helper) {
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "test-player"));
        player.setPos(helper.absoluteVec(new Vec3(0.5, 0.0, 0.5)));
        return player;
    }

    private static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
    }

    private static void denyBreak(Player player, BlockPos pos, Runnable action) {
        Consumer<BreakBlockEvent> deny = event -> {
            if (event.getPlayer() == player && event.getPos().equals(pos))
                event.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(BreakBlockEvent.class, deny);
        try {
            action.run();
        } finally {
            NeoForge.EVENT_BUS.unregister(deny);
        }
    }
}
