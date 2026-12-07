package org.xiyu.spartanweaponryunofficial.entity.projectile;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import org.jetbrains.annotations.NotNull;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.init.ModDamageTypes;
import org.xiyu.spartanweaponryunofficial.init.ModEntities;
import org.xiyu.spartanweaponryunofficial.init.ModItems;

import java.util.List;

public class BoltEntity extends AbstractArrow implements IEntityWithComplexSpawn {
    private it.unimi.dsi.fastutil.ints.IntOpenHashSet piercedEntityIds;
    protected final String NBT_BOLT = "Bolt";
    protected final String NBT_POTION = "Potion";
    protected final String NBT_POTION_COLOUR = "PotionColour";

    protected static final EntityDataAccessor<Integer> DATA_COLOUR = SynchedEntityData.defineId(BoltEntity.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<ItemStack> DATA_BOLT = SynchedEntityData.defineId(BoltEntity.class, EntityDataSerializers.ITEM_STACK);
    protected Potion potion = null;

    protected float baseDamage = 1.0f;
    protected float rangeMultiplier = 1.0f;
    protected float armorPiercingFactor = 0.0f;

    public BoltEntity(EntityType<? extends BoltEntity> type, Level level) {
        super(type, level);
    }

    public BoltEntity(EntityType<? extends BoltEntity> type, double x, double y, double z, Level level, ItemStack pickupItemStack, ItemStack weaponStack) {
        super(type, x, y, z, level, pickupItemStack, weaponStack);
    }

    public BoltEntity(EntityType<? extends BoltEntity> type, LivingEntity shooter, Level level, ItemStack pickupItemStack, ItemStack weaponStack) {
        super(type, shooter, level, pickupItemStack, weaponStack);
    }

    public BoltEntity(LivingEntity shooter, Level level, ItemStack boltStack, ItemStack weaponStack) {
        this(ModEntities.BOLT.get(), shooter, level, boltStack, weaponStack);
    }


    public void initEntity(float baseDamage, float rangeMultiplier, float armorPiercingFactor, ItemStack boltStack) {
        this.baseDamage = baseDamage;
        this.rangeMultiplier = rangeMultiplier;
        this.armorPiercingFactor = armorPiercingFactor;
        this.setBaseDamage(baseDamage);
        this.getEntityData().set(DATA_BOLT, boltStack);
        this.setPickupItemStack(boltStack);
    }
    
    @Override
    public void shootFromRotation(Entity shooter, float pitch, float yaw, float p_184547_4_, float velocity, float inaccuracy)
    {
    	super.shootFromRotation(shooter, pitch, yaw, p_184547_4_, (float)(velocity * rangeMultiplier), inaccuracy);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_COLOUR, -1);
        builder.define(DATA_BOLT, ItemStack.EMPTY);
    }

    @Override
    public void tick() {
        super.tick();

        Level level = this.level();
        if (level.isClientSide()) {
            if (this.isInGround()) {
                if (this.inGroundTime % 5 == 0)
                    this.spawnPotionParticles(1);
            } else
                this.spawnPotionParticles(2);
        } else if (this.isInGround() && this.inGroundTime != 0 && this.inGroundTime >= 600) {
            level.broadcastEntityEvent(this, (byte) 0);
            this.potion = null;
            this.getEntityData().set(DATA_COLOUR, -1);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Level level = this.level();
        RegistryAccess registryAccess = level.registryAccess();
        Entity entity = result.getEntity();
        if (this.getPierceLevel() > 0) {
            if (this.piercedEntityIds == null) this.piercedEntityIds = new it.unimi.dsi.fastutil.ints.IntOpenHashSet(5);
            if (this.piercedEntityIds.size() >= this.getPierceLevel() + 1) {
                this.discard();
                return;
            }
            this.piercedEntityIds.add(entity.getId());
        }
        float velocity = (float) this.getDeltaMovement().length();
        int damage = Mth.ceil(Mth.clamp((double) velocity * ((org.xiyu.spartanweaponryunofficial.mixin.AbstractArrowAccessor) this).spartanWeaponry$getBaseDamage(), 0.0D, 2.147483647E9D));

        if (this.isCritArrow()) {
            long critDamageBonus = this.random.nextInt(damage / 2 + 2);
            damage = (int) Math.min(critDamageBonus + (long) damage, 2147483647L);
        }

        Entity shooter = this.getOwner();
        DamageSource source;
        if (shooter == null)
            source = ModDamageTypes.armorPiercingProjectile(this, this);
        else {
            source = ModDamageTypes.armorPiercingProjectile(this, shooter);
            if (shooter instanceof LivingEntity)
                ((LivingEntity) shooter).setLastHurtMob(entity);
        }

        boolean isEnderman = entity.getType() == EntityType.ENDERMAN;
        int fireTimer = entity.getRemainingFireTicks();
        if (this.isOnFire() && !isEnderman)
            entity.igniteForSeconds(5.0F);

        if (entity.hurtOrSimulate(source, (float) damage)) {
            if (isEnderman)
                return;

            if (entity instanceof LivingEntity livingentity) {
                if (!level.isClientSide() && this.getPierceLevel() <= 0)
                    livingentity.setArrowCount(livingentity.getArrowCount() + 1);

                int knockback = EnchantmentHelper.getItemEnchantmentLevel(registryAccess.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.KNOCKBACK), this.getPickupItem());
                if (knockback > 0) {
                    Vec3 vector3d = this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D).normalize().scale((double) knockback * 0.6D);
                    if (vector3d.lengthSqr() > 0.0D)
                        livingentity.push(vector3d.x, 0.1D, vector3d.z);
                }

                this.doPostHurtEffects(livingentity);
                if (livingentity != shooter && livingentity instanceof Player && shooter instanceof ServerPlayer && !this.isSilent())
                    ((ServerPlayer) shooter).connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.PLAY_ARROW_HIT_SOUND, 0.0F));


                if (!level.isClientSide() && shooter instanceof ServerPlayer serverplayerentity && !entity.isAlive())
                    CriteriaTriggers.KILLED_BY_ARROW.trigger(serverplayerentity, List.of(entity), this.getPickupItem());
            }

            this.playSound(this.getHitGroundSoundEvent(), 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
            if (this.getPierceLevel() <= 0)
                this.discard();
        } else {
            entity.setRemainingFireTicks(fireTimer);
            this.setDeltaMovement(this.getDeltaMovement().scale(-0.1D));
            this.setYRot(this.getYRot() + 180.0f);
            this.yRotO += 180.0F;
            if (!level.isClientSide() && this.getDeltaMovement().lengthSqr() < 1.0E-7D) {
                if (this.pickup == AbstractArrow.Pickup.ALLOWED && this.level() instanceof ServerLevel serverLevel)
                    this.spawnAtLocation(serverLevel, this.getPickupItem(), 0.1F);

                this.discard();
            }
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && (this.piercedEntityIds == null || !this.piercedEntityIds.contains(entity.getId()));
    }

    @Override
    protected void onHitBlock(net.minecraft.world.phys.BlockHitResult result) {
        super.onHitBlock(result);
        if (this.piercedEntityIds != null) this.piercedEntityIds.clear();
    }

    @Override
    protected void doPostHurtEffects(@NotNull LivingEntity living) {
        super.doPostHurtEffects(living);
        Level level = this.level();

        if (this.potion != null) {
            for (MobEffectInstance effect : this.potion.getEffects()) {
                living.addEffect(new MobEffectInstance(effect.getEffect(), Math.max(effect.getDuration() / 8, 1), effect.getAmplifier(), effect.isAmbient(), effect.isVisible()));
            }
        }

        Item arrowItem = this.getPickupItem().getItem();

        // Spawn lightning under the right weather conditions (during a thunderstorm)
        if (level.isThundering() && (arrowItem == ModItems.COPPER_BOLT.get() || arrowItem == ModItems.TIPPED_COPPER_BOLT.get())) {
            // Roll a chance to spawn lightning under the right circumstances
            if (this.random.nextInt(4) < 1) {// ~25%
                LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.EVENT);
                assert lightning != null;
                lightning.setPos(Vec3.atBottomCenterOf(living.blockPosition()));
                lightning.setCause(living instanceof ServerPlayer ? (ServerPlayer) living : null);
                level.addFreshEntity(lightning);
            }
        }
    }

    @Override
    protected @NotNull ItemStack getPickupItem() {
        return this.getEntityData().get(DATA_BOLT);
    }

    @Override
    protected @NotNull ItemStack getDefaultPickupItem() {
        return this.getPickupItem();
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf buffer) {
        double x, y, z;
        x = buffer.readDouble();
        y = buffer.readDouble();
        z = buffer.readDouble();
        this.setDeltaMovement(x, y, z);
    }

    @Override
    public void readAdditionalSaveData(@NotNull ValueInput input) {
        super.readAdditionalSaveData(input);

        input.read(this.NBT_BOLT, ItemStack.CODEC).ifPresent(boltStack -> {
            if (!boltStack.isEmpty()) {
                this.getEntityData().set(DATA_BOLT, boltStack);
                this.setPickupItemStack(boltStack);
            }
        });

        input.getString(this.NBT_POTION).ifPresent(potionStr ->
            this.potion = BuiltInRegistries.POTION.getValue(Identifier.parse(potionStr))
        );

        this.getEntityData().set(DATA_COLOUR, input.getIntOr(this.NBT_POTION_COLOUR, -1));
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        buffer.writeDouble(this.getDeltaMovement().x);
        buffer.writeDouble(this.getDeltaMovement().y);
        buffer.writeDouble(this.getDeltaMovement().z);
    }

    @Override
    public void addAdditionalSaveData(@NotNull ValueOutput output) {
        // 26.1 saves the native pickup field directly, independently of getPickupItem().
        ItemStack pickupStack = this.getPickupItem();
        this.setPickupItemStack(pickupStack.isEmpty() ? Items.ARROW.getDefaultInstance() : pickupStack);
        super.addAdditionalSaveData(output);

        ItemStack boltStack = this.getPickupItem();
        if (!boltStack.isEmpty()) {
            output.store(this.NBT_BOLT, ItemStack.CODEC, boltStack);
        }

        if (this.potion != null) {
            output.putString(this.NBT_POTION, BuiltInRegistries.POTION.getKey(this.potion).toString());
        }

        output.putInt(this.NBT_POTION_COLOUR, this.getEntityData().get(DATA_COLOUR));
    }

    public float getRangeMultiplier() {
        return this.rangeMultiplier;
    }

    public void setPotionEffect(ItemStack stack) {
        PotionContents contents = stack.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        this.potion = contents.potion().map(Holder::value).orElse(null);
        this.getEntityData().set(DATA_COLOUR, contents.getColor());
    }

    private void spawnPotionParticles(int particleCount) {
        int colour = this.getEntityData().get(DATA_COLOUR);
        if (colour != -1 && particleCount > 0) {
            Level level = this.level();
            double cR = (double) (colour >> 16 & 255) / 255.0D;
            double cG = (double) (colour >> 8 & 255) / 255.0D;
            double cB = (double) (colour & 255) / 255.0D;

            for (int i = 0; i < particleCount; i++) {
                level.addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, (float) cR, (float) cG, (float) cB), this.getRandomX(0.5d), this.getRandomY(), this.getRandomZ(0.5d), 0.0D, 0.0D, 0.0D);
            }
        }
    }

    public boolean isValid() {
        return !this.getPickupItem().isEmpty();
    }

    public Identifier getTexture() {
        ItemStack boltStack = this.getPickupItem();
        if (boltStack.isEmpty())
            return Identifier.fromNamespaceAndPath(ModSpartanWeaponry.ID, "missing_stack");

        String boltRegName = BuiltInRegistries.ITEM.getKey(boltStack.getItem()).getPath();

        String prefix = "tipped_";
        int idx = boltRegName.indexOf(prefix);
        if (idx != -1) {
            boltRegName = boltRegName.substring(idx + prefix.length());
        }
        return Identifier.fromNamespaceAndPath(ModSpartanWeaponry.ID, "textures/entity/projectiles/" + boltRegName + ".png");
    }
}
