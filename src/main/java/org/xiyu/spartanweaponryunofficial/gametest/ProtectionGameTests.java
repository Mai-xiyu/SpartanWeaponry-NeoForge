package org.xiyu.spartanweaponryunofficial.gametest;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.api.WeaponTraits;
import org.xiyu.spartanweaponryunofficial.init.ModCapabilities;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.item.QuiverBaseItem;
import org.xiyu.spartanweaponryunofficial.util.ItemStackDataHelper;

@GameTestHolder(ModSpartanWeaponry.ID)
@PrefixGameTestTemplate(false)
public final class ProtectionGameTests {
    private ProtectionGameTests() {}

    @GameTest(templateNamespace = ModSpartanWeaponry.ID, template = "empty")
    public static void harvest_checks_each_crop(GameTestHelper helper) {
        checkHarvest(helper, GameType.SURVIVAL);
    }

    @GameTest(templateNamespace = ModSpartanWeaponry.ID, template = "empty")
    public static void creative_scythe_respects_protected_crops(GameTestHelper helper) {
        checkHarvest(helper, GameType.CREATIVE);
    }

    private static void checkHarvest(GameTestHelper helper, GameType mode) {
        ServerLevel level = helper.getLevel();
        FakePlayer player = player(level);
        player.setGameMode(mode);
        helper.assertTrue(player.gameMode.getGameModeForPlayer() == mode, "Wrong harvest mode");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SCYTHES.iron.get()));
        BlockPos protectedCrop = helper.absolutePos(BlockPos.ZERO).above();
        BlockPos allowedCrop = protectedCrop.east();
        BlockState ripe = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7);
        for (BlockPos pos : new BlockPos[] {protectedCrop, allowedCrop}) {
            level.setBlockAndUpdate(pos.below(), Blocks.FARMLAND.defaultBlockState());
            level.setBlockAndUpdate(pos, ripe);
        }

        var harvest = WeaponTraits.HARVESTER.get().getActionCallback().orElseThrow();
        var context = new UseOnContext(player, InteractionHand.MAIN_HAND, hit(allowedCrop));
        denyBreak(player, protectedCrop, () -> harvest.useOn(context));

        helper.assertTrue(level.getBlockState(protectedCrop).equals(ripe), "Claimed wheat changed");
        helper.assertTrue(
                level.getBlockState(allowedCrop).equals(Blocks.WHEAT.defaultBlockState()),
                "Allowed wheat was not harvested and replanted");
        helper.succeed();
    }

    @GameTest(templateNamespace = ModSpartanWeaponry.ID, template = "empty")
    public static void protected_grass_keeps_the_stick(GameTestHelper helper) {
        checkStick(helper, player(helper.getLevel()), InteractionHand.MAIN_HAND);
    }

    @GameTest(templateNamespace = ModSpartanWeaponry.ID, template = "empty")
    public static void creative_sword_allows_offhand_stick(GameTestHelper helper) {
        FakePlayer player = player(helper.getLevel());
        player.setGameMode(GameType.CREATIVE);
        helper.assertTrue(player.isCreative(), "Expected a creative player");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        checkStick(helper, player, InteractionHand.OFF_HAND);
    }

    private static void checkStick(GameTestHelper helper, FakePlayer player, InteractionHand hand) {
        ServerLevel level = helper.getLevel();
        player.setItemInHand(hand, new ItemStack(Items.STICK));
        BlockPos pos = helper.absolutePos(BlockPos.ZERO).above();
        level.setBlockAndUpdate(pos.below(), Blocks.DIRT.defaultBlockState());
        level.setBlockAndUpdate(pos, Blocks.SHORT_GRASS.defaultBlockState());

        denyBreak(player, pos, () -> click(player, hand, pos));
        helper.assertTrue(level.getBlockState(pos).is(Blocks.SHORT_GRASS), "Claimed grass changed");
        helper.assertTrue(player.getItemInHand(hand).is(Items.STICK), "Stick consumed");
        helper.assertTrue(!player.getCooldowns().isOnCooldown(Items.STICK), "Stick on cooldown");

        click(player, hand, pos);
        helper.assertTrue(level.isEmptyBlock(pos), "Unprotected grass did not convert");
        helper.succeed();
    }

    @GameTest(templateNamespace = ModSpartanWeaponry.ID, template = "empty")
    public static void quiver_leaves_reserved_arrows_on_ground(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FakePlayer player = player(level);
        ItemStack quiver = new ItemStack(ModItems.SMALL_ARROW_QUIVER.get());
        ItemStackDataHelper.updateTag(
                quiver, tag -> tag.putBoolean(QuiverBaseItem.NBT_AMMO_COLLECT, true));
        player.getInventory().setItem(0, quiver);
        Vec3 pos = Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO));
        var arrows = new ItemEntity(level, pos.x, pos.y, pos.z, new ItemStack(Items.ARROW, 3));
        arrows.setNoPickUpDelay();
        arrows.setTarget(UUID.randomUUID());
        helper.assertTrue(level.addFreshEntity(arrows), "Could not spawn arrows");

        arrows.playerTouch(player);
        helper.assertTrue(
                arrows.isAlive() && arrows.getItem().getCount() == 3,
                "Reserved arrows were picked up");
        helper.assertTrue(
                quiver.getCapability(ModCapabilities.QUIVER_ITEM_CAPABILITY).isEmpty(),
                "Reserved arrows entered the quiver");

        arrows.setTarget(player.getUUID());
        arrows.playerTouch(player);
        var contents = quiver.getCapability(ModCapabilities.QUIVER_ITEM_CAPABILITY);
        helper.assertTrue(
                contents.getStackInSlot(0).getCount() == 3, "Owner's arrows missed the quiver");
        arrows.discard();
        helper.succeed();
    }

    private static FakePlayer player(ServerLevel level) {
        return new FakePlayer(level, new GameProfile(UUID.randomUUID(), "ProtectionTest"));
    }

    private static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
    }

    private static void click(FakePlayer player, InteractionHand hand, BlockPos pos) {
        NeoForge.EVENT_BUS.post(
                new PlayerInteractEvent.RightClickBlock(player, hand, pos, hit(pos)));
    }

    private static void denyBreak(FakePlayer player, BlockPos pos, Runnable action) {
        Consumer<BlockEvent.BreakEvent> deny =
                event -> {
                    if (event.getPlayer() == player && event.getPos().equals(pos))
                        event.setCanceled(true);
                };
        NeoForge.EVENT_BUS.addListener(BlockEvent.BreakEvent.class, deny);
        try {
            action.run();
        } finally {
            NeoForge.EVENT_BUS.unregister(deny);
        }
    }
}
