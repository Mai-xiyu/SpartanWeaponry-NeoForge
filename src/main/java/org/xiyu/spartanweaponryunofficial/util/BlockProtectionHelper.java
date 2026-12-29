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
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

public final class BlockProtectionHelper {
    private BlockProtectionHelper() {}

    /** Allow client prediction, then check the actual block and any protection mods on the server. */
    public static boolean mayBreak(Level level, Player player, BlockPos pos, BlockState state) {
        if (player == null || !player.mayBuild())
            return false;
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            if (!serverPlayer.mayInteract(serverLevel, pos)
                    || serverPlayer.blockActionRestricted(serverLevel, pos, serverPlayer.gameMode())
                    || (state.getBlock() instanceof GameMasterBlock && !serverPlayer.canUseGameMasterBlocks()))
                return false;

            // These are right-click actions. CommonHooks.fireBlockBreak would pre-cancel
            // for a creative player's main-hand sword, even when using the other hand.
            var event = NeoForge.EVENT_BUS.post(new BreakBlockEvent(serverLevel, pos, state, serverPlayer));
            if (event.isCanceled() && event.shouldNotifyClient())
                serverPlayer.connection.send(new ClientboundBlockUpdatePacket(pos, state));
            return !event.isCanceled();
        }
        return level.isClientSide();
    }
}
