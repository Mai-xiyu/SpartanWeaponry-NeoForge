package org.xiyu.spartanweaponryunofficial.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;

public final class BlockProtectionHelper {
    private BlockProtectionHelper() {}

    /** Allow client prediction, but ask the server and protection mods before changing a block. */
    public static boolean mayBreak(Level level, Player player, BlockPos pos, BlockState state) {
        if (player == null || !player.mayBuild()) return false;
        if (level.isClientSide) return true;
        return level instanceof ServerLevel serverLevel
                && player instanceof ServerPlayer serverPlayer
                && serverPlayer.mayInteract(serverLevel, pos)
                && !CommonHooks.fireBlockBreak(
                                level,
                                serverPlayer.gameMode.getGameModeForPlayer(),
                                serverPlayer,
                                pos,
                                state)
                        .isCanceled();
    }
}
