package org.xiyu.spartanweaponryunofficial.item;

import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.api.tags.ModItemTags;
import org.xiyu.spartanweaponryunofficial.inventory.QuiverBoltMenu;

public class QuiverBoltItem extends QuiverBaseItem {
    public static final Identifier TEXTURE_SMALL =
            Identifier.fromNamespaceAndPath(
                    ModSpartanWeaponry.ID, "textures/model/quiver_bolt_small.png");
    public static final Identifier TEXTURE_MEDIUM =
            Identifier.fromNamespaceAndPath(
                    ModSpartanWeaponry.ID, "textures/model/quiver_bolt_medium.png");
    public static final Identifier TEXTURE_LARGE =
            Identifier.fromNamespaceAndPath(
                    ModSpartanWeaponry.ID, "textures/model/quiver_bolt_large.png");
    public static final Identifier TEXTURE_HUGE =
            Identifier.fromNamespaceAndPath(
                    ModSpartanWeaponry.ID, "textures/model/quiver_bolt_huge.png");

    public QuiverBoltItem(Item.Properties properties, int inventorySize) {
        super(properties, inventorySize);
    }

    @Override
    public void openGui(ItemStack stack, Player player, SlotType slotType, int slot) {
        this.openGui(stack, player, slotType, slot, null, -1);
    }

    @Override
    public void openGui(
            ItemStack stack,
            Player player,
            SlotType slotType,
            int slot,
            String curioIdentifier,
            int curioIndex) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;

        serverPlayer.openMenu(
                new ContainerProvider(
                        Component.translatable(
                                "gui." + ModSpartanWeaponry.ID + ".quiver_bolt.title"),
                        stack,
                        slotType,
                        slot,
                        curioIdentifier,
                        curioIndex),
                buf -> {
                    buf.writeEnum(slotType);
                    buf.writeInt(slot);
                    buf.writeBoolean(curioIdentifier != null && curioIndex >= 0);
                    if (curioIdentifier != null && curioIndex >= 0) {
                        buf.writeUtf(curioIdentifier);
                        buf.writeVarInt(curioIndex);
                    }
                });
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
            net.minecraft.world.item.component.TooltipDisplay display,
            java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        List<Component> lines = new java.util.ArrayList<>();
        this.appendHoverText(stack, context, lines, flag);
        lines.forEach(tooltip);
    }

    @Override
    public void appendHoverText(
            @NotNull ItemStack stack,
            Item.@NotNull TooltipContext tooltipContext,
            @NotNull List<Component> tooltip,
            @NotNull TooltipFlag flagIn) {
        tooltip.add(
                Component.translatable(
                                "tooltip." + ModSpartanWeaponry.ID + ".modifiers.ammo.type",
                                Component.translatable(
                                                "tooltip."
                                                        + ModSpartanWeaponry.ID
                                                        + ".modifiers.ammo.bolt")
                                        .withStyle(ChatFormatting.GRAY))
                        .withStyle(ChatFormatting.DARK_AQUA));
        super.appendHoverText(stack, tooltipContext, tooltip, flagIn);
    }

    protected static class ContainerProvider implements MenuProvider {
        private final Component displayName;
        private final ItemStack quiverStack;
        private final SlotType slotType;
        private final int slot;
        private final String curioIdentifier;
        private final int curioIndex;

        protected ContainerProvider(
                Component displayName,
                ItemStack quiverStack,
                SlotType slotType,
                int slot,
                String curioIdentifier,
                int curioIndex) {
            this.displayName = displayName;
            this.quiverStack = quiverStack;
            this.slotType = slotType;
            this.slot = slot;
            this.curioIdentifier = curioIdentifier;
            this.curioIndex = curioIndex;
        }

        @Override
        public AbstractContainerMenu createMenu(
                int id, @NotNull Inventory inventory, @NotNull Player player) {
            return new QuiverBoltMenu(
                    id,
                    inventory,
                    this.quiverStack,
                    this.slotType,
                    this.slot,
                    this.curioIdentifier,
                    this.curioIndex);
        }

        @Override
        public @NotNull Component getDisplayName() {
            return this.displayName;
        }
    }

    @Override
    public boolean isAmmoValid(ItemStack pickedUpStack, ItemStack quiver) {
        return pickedUpStack.is(ModItemTags.BOLTS);
    }

    @Override
    public @NotNull Optional<TooltipComponent> getTooltipImage(@NotNull ItemStack stackIn) {
        return this.makeTooltipImage(stackIn, true);
    }
}
