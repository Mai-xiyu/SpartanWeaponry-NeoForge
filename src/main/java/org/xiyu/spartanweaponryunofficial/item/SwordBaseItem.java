package org.xiyu.spartanweaponryunofficial.item;

import com.google.common.collect.ImmutableList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import org.xiyu.spartanweaponryunofficial.client.InputHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.ItemAbility;
import org.jetbrains.annotations.NotNull;
import org.xiyu.spartanweaponryunofficial.api.*;
import org.xiyu.spartanweaponryunofficial.api.trait.VersatileWeaponTrait;
import org.xiyu.spartanweaponryunofficial.api.trait.WeaponTrait;
import org.xiyu.spartanweaponryunofficial.client.ClientHelper;
import org.xiyu.spartanweaponryunofficial.util.WeaponArchetype;

public class SwordBaseItem extends Item
        implements IWeaponTraitContainer<SwordBaseItem>, IReloadable {
    protected float attackDamage = 1.0f;
    protected double attackSpeed = 0.0D;
    protected WeaponMaterial material;
    protected String customDisplayName = null;

    protected boolean doCraftCheck = true;
    protected boolean canBeCrafted = true;

    protected ItemAttributeModifiers modifiers;
    protected final WeaponArchetype archetype;

    /**
     * A list of *ALL* Weapon Traits, including material bonus traits. Refreshed when the world is
     * loaded (after tags are updated)
     */
    protected List<WeaponTrait> traits = ImmutableList.of();

    public SwordBaseItem(
            Item.Properties prop,
            WeaponMaterial materialIn,
            WeaponArchetype archetypeIn,
            float weaponBaseDamage,
            float weaponDamageMultiplier,
            double weaponSpeed) {
        super(prop.sword(new ToolMaterial(materialIn.getIncorrectBlocksForDrops(), materialIn.getUses(),
                materialIn.getSpeed(), materialIn.getAttackDamageBonus(), materialIn.getEnchantmentValue(),
                materialIn.getRepairTag()), weaponBaseDamage, (float) weaponSpeed - 4.0F));
        this.material = materialIn;
        this.archetype = archetypeIn;
        this.setAttackDamageAndSpeed(weaponBaseDamage, weaponDamageMultiplier, weaponSpeed);

        ReloadableHandler.addToItemReloadList(this);

    }

    public SwordBaseItem(
            Item.Properties prop,
            WeaponMaterial materialIn,
            WeaponArchetype archetypeIn,
            float weaponBaseDamage,
            float weaponDamageMultiplier,
            double weaponSpeed,
            String customDisplayNameIn) {
        this(prop, materialIn, archetypeIn, weaponBaseDamage, weaponDamageMultiplier, weaponSpeed);
        if (materialIn.useCustomDisplayName()) this.customDisplayName = customDisplayNameIn;
    }

    @Override
    public void reload() {
        this.setAttackDamageAndSpeed(
                this.archetype.getBaseDamage(),
                this.archetype.getDamageMultiplier(),
                this.archetype.getAttackSpeed());

        this.traits = WeaponTraitResolver.resolveTraits(this.archetype, this.material);
        this.modifiers =
                WeaponAttributeBuilder.buildMainHandAttributes(
                        this.getDirectAttackDamage(), this.attackSpeed, this.traits);
    }

    @Override
    public @NotNull ItemAttributeModifiers getDefaultAttributeModifiers(@NotNull ItemStack stack) {
        return this.modifiers != null ? this.modifiers : super.getDefaultAttributeModifiers(stack);
    }

    /**
     * Called each tick as long the item is on a player inventory. Uses by maps to check if is on a
     * player hand and update it's contents.
     */
    @Override
    public void inventoryTick(
            ItemStack stack, net.minecraft.server.level.ServerLevel level,
            Entity entity, net.minecraft.world.entity.EquipmentSlot slot) {
        this.inventoryTick(stack, level, entity, slot == null ? -1 : slot.getIndex(),
                slot == net.minecraft.world.entity.EquipmentSlot.MAINHAND);
    }

    public void inventoryTick(
            @NotNull ItemStack stack,
            @NotNull Level level,
            @NotNull Entity entity,
            int itemSlot,
            boolean isSelected) {
        // Check for two-handed traits, and other such effects
        if (entity instanceof LivingEntity living) {

            if (this.traits != null)
                this.traits.forEach(
                        (trait) ->
                                WeaponTraitResolver.getGenericCallback(trait)
                                        .ifPresent(
                                                (callback) ->
                                                        callback.onItemUpdate(
                                                                this.material,
                                                                stack,
                                                                level,
                                                                living,
                                                                itemSlot,
                                                                isSelected)));
        }
    }

    /**
     * Returns the amount of damage this item will deal. One heart of damage is equal to 2 damage
     * points.
     */
    public float getDamage() {
        return this.material.getAttackDamageBonus();
    }

    @Override
    public int getMaxDamage(@NotNull ItemStack stack) {
        return this.material.getUses();
    }

    @Override
    public float getDestroySpeed(@NotNull ItemStack stack, @NotNull BlockState state) {
        for (WeaponTrait trait : this.getAllWeaponTraitsWithType(WeaponTraits.TYPE_VERSATILE)) {
            VersatileWeaponTrait versatileTrait = (VersatileWeaponTrait) trait;
            if (state.is(versatileTrait.getEffectiveBlocks())) return this.material.getSpeed();
        }
        if (this.archetype.isBladed() && state.is(Blocks.COBWEB)) return 15.0f;
        return super.getDestroySpeed(stack, state);
    }

    public boolean canDisableShield(
            @NotNull ItemStack stack,
            @NotNull ItemStack shield,
            @NotNull LivingEntity entity,
            @NotNull LivingEntity attacker) {
        return this.hasWeaponTrait(WeaponTraits.SHIELD_BREACH.get());
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        if (this.customDisplayName == null) return super.getName(stack);
        return Component.translatable(this.customDisplayName, this.material.translateName());
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
            net.minecraft.world.item.component.TooltipDisplay display,
            Consumer<Component> tooltip, TooltipFlag flag) {
        List<Component> lines = new java.util.ArrayList<>();
        this.appendHoverText(stack, context, lines, flag);
        lines.forEach(tooltip);
    }

    public void appendHoverText(
            @NotNull ItemStack stack,
            Item.@NotNull TooltipContext tooltipContext,
            @NotNull List<Component> tooltip,
            @NotNull TooltipFlag flagIn) {
        boolean isShiftPressed = FMLEnvironment.getDist().isClient() && InputHelper.isShiftDown();

        if (this.doCraftCheck && tooltipContext.level() != null) {
            this.canBeCrafted =
                    WeaponTooltipBuilder.checkBuiltInMaterialCraftability(
                            this.material, this.canBeCrafted);
            this.doCraftCheck = false;
        }

        if (!this.canBeCrafted)
            WeaponTooltipBuilder.addUncraftableMaterialTooltip(this.material, tooltip);

        this.archetype.addTagErrorTooltip(stack, tooltip);
        this.material.addTagErrorTooltip(stack, tooltip);

        if (this.traits != null && !this.traits.isEmpty()) {
            WeaponTooltipBuilder.addTraitHeader(tooltip, isShiftPressed, ChatFormatting.AQUA);
            this.archetype.addTraitsToTooltip(stack, tooltip, isShiftPressed);
            //            tooltip.add(Component.empty());
        }
        this.material.addTraitsToTooltip(stack, this.archetype.getType(), tooltip, isShiftPressed);

    }

    public float getDirectAttackDamage() {
        return this.attackDamage;
    }

    @Override
    public void hurtEnemy(
            @NotNull ItemStack stack,
            @NotNull LivingEntity target,
            @NotNull LivingEntity attacker) {
        this.traits.forEach(
                (trait) ->
                        trait.getMeleeCallback()
                                .ifPresent(
                                        (callback) ->
                                                callback.onHitEntity(
                                                        this.material,
                                                        stack,
                                                        target,
                                                        attacker,
                                                        null)));

        super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext contextIn) {
        return WeaponActionDispatcher.useOn(
                this.archetype.getActionTrait(), contextIn, () -> super.useOn(contextIn));
    }

    @Override
    public @NotNull InteractionResult use(
            @NotNull Level levelIn, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        return WeaponActionDispatcher.use(
                this.archetype.getActionTrait(),
                stack,
                levelIn,
                player,
                hand,
                () -> super.use(levelIn, player, hand));
    }

    @Override
    public boolean releaseUsing(
            @NotNull ItemStack stack,
            @NotNull Level level,
            @NotNull LivingEntity entityLiving,
            int timeLeft) {
        WeaponActionDispatcher.releaseUsing(
                this.archetype.getActionTrait(),
                stack,
                level,
                entityLiving,
                timeLeft,
                this.getDirectAttackDamage());
        super.releaseUsing(stack, level, entityLiving, timeLeft);
        return true;
    }

    @Override
    public void onUseTick(
            @NotNull Level levelIn,
            @NotNull LivingEntity player,
            @NotNull ItemStack stack,
            int count) {
        WeaponActionDispatcher.onUseTick(
                this.archetype.getActionTrait(),
                stack,
                player,
                count,
                this.getDirectAttackDamage());
        super.onUseTick(levelIn, player, stack, count);
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
        return WeaponActionDispatcher.getUseDuration(
                this.archetype.getActionTrait(),
                stack,
                entity,
                () -> super.getUseDuration(stack, entity));
    }

    @Override
    public @NotNull ItemUseAnimation getUseAnimation(@NotNull ItemStack stack) {
        return WeaponActionDispatcher.getUseAnimation(
                this.archetype.getActionTrait(), stack, () -> super.getUseAnimation(stack));
    }

    @Override
    public boolean doesSneakBypassUse(
            @NotNull ItemStack stack,
            @NotNull LevelReader level,
            @NotNull BlockPos pos,
            @NotNull Player player) {
        return WeaponActionDispatcher.doesSneakBypassUse(
                this.archetype.getActionTrait(),
                stack,
                level,
                pos,
                player,
                () -> super.doesSneakBypassUse(stack, level, pos, player));
    }

    @Override
    public void onCraftedBy(ItemStack stack, Player player) {
        this.onCraftedBy(stack, player.level(), player);
    }

    public void onCraftedBy(
            @NotNull ItemStack stack, @NotNull Level levelIn, @NotNull Player playerIn) {
        this.traits.forEach(
                (trait) ->
                        WeaponTraitResolver.getGenericCallback(trait)
                                .ifPresent(
                                        (callback) -> callback.onCreateItem(this.material, stack)));
        super.onCraftedBy(stack, playerIn);
    }

    @Override
    public boolean canPerformAction(ItemInstance stack, ItemAbility ability) {
        return stack instanceof ItemStack itemStack
                ? this.canPerformAction(itemStack, ability)
                : this.archetype.canPerformToolAction(ability);
    }

    public boolean canPerformAction(@NotNull ItemStack stack, @NotNull ItemAbility toolAction) {
        for (WeaponTrait trait : this.traits) {
            // Pass the action to another trait if false
            if (trait.canPerformToolAction(stack, toolAction)) return true;
        }
        return this.archetype.canPerformToolAction(toolAction);
    }

    public int getEnchantmentValue(@NotNull ItemStack stack) {
        return this.material.getEnchantmentValue();
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        Optional<Boolean> traitCompatibility =
                WeaponTraitResolver.getEnchantmentCompatibility(this.traits, enchantment);
        if (traitCompatibility.isPresent()) return traitCompatibility.get();
        if (enchantment.is(Enchantments.SWEEPING_EDGE)) return false;
        return stack.is(Items.ENCHANTED_BOOK) || enchantment.value().isSupportedItem(stack);
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        Optional<Boolean> traitCompatibility =
                WeaponTraitResolver.getEnchantmentCompatibility(this.traits, enchantment);
        if (traitCompatibility.isPresent()) return traitCompatibility.get();
        if (enchantment.is(Enchantments.SWEEPING_EDGE)) return false;
        Optional<HolderSet<Item>> primaryItems = enchantment.value().definition().primaryItems();
        return this.supportsEnchantment(stack, enchantment)
                && (primaryItems.isEmpty() || stack.is(primaryItems.get()));
    }

    @Override
    public <T extends LivingEntity> int damageItem(
            @NotNull ItemStack stack, int amount, T entity, @NotNull Consumer<Item> onBroken) {
        return WeaponTraitResolver.applyDamageCallbacks(this.traits, stack, entity, amount);
    }

    // IWeaponTraitContainer

    @Override
    public SwordBaseItem getAsItem() {
        return this;
    }

    @Override
    public boolean hasWeaponTrait(WeaponTrait prop) {
        return this.traits.contains(prop);
    }

    @Override
    public boolean hasWeaponTraitWithType(String type) {
        return this.traits != null
                && this.traits.stream().anyMatch((trait) -> trait.getType().equals(type));
    }

    @Override
    public WeaponTrait getFirstWeaponTraitWithType(String type) {
        for (WeaponTrait trait : this.traits) {
            if (trait.getType().equals(type)) return trait;
        }
        return null;
    }

    @Override
    public List<WeaponTrait> getAllWeaponTraitsWithType(String type) {
        if (this.traits.isEmpty()) return ImmutableList.of();

        return this.traits.stream().filter((trait) -> trait.getType().equals(type)).toList();
    }

    @Override
    public Collection<WeaponTrait> getAllWeaponTraits() {
        // Traits are immutable anyway so it should be safe to reference them directly
        return this.traits;
    }

    @Override
    public WeaponMaterial getMaterial() {
        return this.material;
    }

    public void setAttackDamageAndSpeed(float baseDamage, float damageMultiplier, double speed) {
        this.attackDamage =
                (this.material.getAttackDamageBonus() * damageMultiplier) + baseDamage - 1.0f;
        this.attackSpeed = speed;
    }
}


