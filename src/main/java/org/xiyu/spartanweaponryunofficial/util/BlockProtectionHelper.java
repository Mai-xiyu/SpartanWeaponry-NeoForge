package org.xiyu.spartanweaponryunofficial.util;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

public final class BlockProtectionHelper {
    private BlockProtectionHelper() {}

    /** Allow client prediction, but ask the server and protection mods before changing a block. */
    public static boolean mayBreak(Level level, Player player, BlockPos pos, BlockState state) {
        if (player == null || !player.mayBuild()) return false;
        if (level.isClientSide) return true;
        if (!(level instanceof ServerLevel serverLevel)
                || !(player instanceof ServerPlayer serverPlayer)) return false;

        if (!serverPlayer.mayInteract(serverLevel, pos)) return false;
        if (serverPlayer.blockActionRestricted(
                serverLevel, pos, serverPlayer.gameMode.getGameModeForPlayer())) return false;
        if (state.getBlock() instanceof GameMasterBlock && !serverPlayer.canUseGameMasterBlocks())
            return false;

        // These are right-click actions. CommonHooks.fireBlockBreak also checks whether
        // the main-hand item can attack blocks, which rejects swords in creative mode.
        var event = new BlockEvent.BreakEvent(serverLevel, pos, state, serverPlayer);
        NeoForge.EVENT_BUS.post(event);
        if (event.isCanceled()) {
            serverPlayer.connection.send(new ClientboundBlockUpdatePacket(pos, state));
            return false;
        }
        return true;
    }
}
