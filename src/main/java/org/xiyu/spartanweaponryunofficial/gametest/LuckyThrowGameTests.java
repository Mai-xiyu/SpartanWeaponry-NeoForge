package org.xiyu.spartanweaponryunofficial.gametest;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import org.xiyu.spartanweaponryunofficial.entity.projectile.ThrowingWeaponEntity;
import org.xiyu.spartanweaponryunofficial.init.ModEnchantments;
import org.xiyu.spartanweaponryunofficial.init.ModEntities;
import org.xiyu.spartanweaponryunofficial.init.ModItems;

/**
 * What a kill with a thrown Lucky Throw weapon drops: the loot grows, while anything the victim carried does not.
 * The enchantment level is 255, so the roll is as good as certain. Each case logs its own line.
 */
public final class LuckyThrowGameTests {
    private LuckyThrowGameTests() {}

    /** Set only while a case runs. */
    private static LivingEntity watched;
    private static Collection<ItemEntity> dropped;
    private static boolean listening;

    public static void lucky_throw_only_grows_loot(GameTestHelper helper) {
        if (!listening) {
            // The last listener sees what really reaches the world.
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (LivingDropsEvent e) -> {
                // A player who is not a ServerPlayer drops twice on death, so add up every event.
                if (e.getEntity() != watched) return;
                if (dropped == null) dropped = new ArrayList<>();
                dropped.addAll(e.getDrops());
            });
            listening = true;
        }
        ServerLevel level = helper.getLevel();
        Vec3 at = Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 2, 1)));
        Player killer = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack plain = new ItemStack(ModItems.THROWING_KNIVES.iron.get());
        ItemStack lucky = plain.copy();
        lucky.enchant(ModEnchantments.getHolder(level.registryAccess(), ModEnchantments.LUCKY_THROW).orElseThrow(), 255);
        List<String> fails = new ArrayList<>();
        all(fails, level, at, killer, "lucky throw", lucky);
        golem(fails, level, at, killer, "plain knife", plain, false);
        helper.assertTrue(fails.isEmpty(), "Wrong drops: " + String.join("; ", fails));
        helper.succeed();
    }

    private static void all(List<String> fails, ServerLevel level, Vec3 at, Player killer, String trait, ItemStack weapon) {
        for (String type : new String[] {"donkey", "llama"}) {
            LivingEntity mob = mob(level, at, type);
            slot(mob, 499, new ItemStack(Items.CHEST));
            slot(mob, 500, new ItemStack(Items.DIAMOND, 7));
            slot(mob, 501, new ItemStack(Items.NETHER_STAR));
            kill(level, mob, killer, weapon);
            check(fails, trait, type + " cargo stack", Items.DIAMOND, 7);
            check(fails, trait, type + " cargo single", Items.NETHER_STAR, 1);
            check(fails, trait, type + " chest", Items.CHEST, 1);
        }

        AbstractHorse horse = (AbstractHorse) mob(level, at, "horse");
        horse.setTamed(true);
        horse.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
        horse.setGuaranteedDrop(EquipmentSlot.SADDLE);
        horse.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.DIAMOND_HORSE_ARMOR));
        horse.setGuaranteedDrop(EquipmentSlot.BODY);
        kill(level, horse, killer, weapon);
        check(fails, trait, "horse saddle", Items.SADDLE, 1);
        check(fails, trait, "horse armor", Items.DIAMOND_HORSE_ARMOR, 1);

        Mob zombie = (Mob) mob(level, at, "zombie");
        zombie.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        zombie.setGuaranteedDrop(EquipmentSlot.CHEST);
        zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
        zombie.setGuaranteedDrop(EquipmentSlot.MAINHAND);
        kill(level, zombie, killer, weapon);
        check(fails, trait, "picked up armor", Items.DIAMOND_CHESTPLATE, 1);
        check(fails, trait, "picked up weapon", Items.NETHERITE_SWORD, 1);

        Player victim = victim(level);
        victim.setPos(at.x, at.y, at.z);
        victim.getInventory().add(new ItemStack(Items.DIAMOND_BLOCK, 5));
        victim.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
        kill(level, victim, killer, weapon);
        check(fails, trait, "player inventory", Items.DIAMOND_BLOCK, 5);
        check(fails, trait, "player armor", Items.NETHERITE_HELMET, 1);

        golem(fails, level, at, killer, trait, weapon, true);
    }

    /** An iron golem drops 3 to 5 ingots, all from its loot table. */
    private static void golem(List<String> fails, ServerLevel level, Vec3 at, Player killer, String trait, ItemStack weapon, boolean grows) {
        int most = 0;
        for (int i = 0; i < 5; i++) {
            kill(level, mob(level, at, "iron_golem"), killer, weapon);
            int n = count(Items.IRON_INGOT);
            report(fails, n >= 3, trait + ", golem ingots: " + n);
            most = Math.max(most, n);
        }
        report(fails, grows == most > 5, trait + ", loot table drops " + (grows ? "grow" : "stay as they are") + ", most ingots: " + most);
    }

    private static void check(List<String> fails, String trait, String what, Item item, int want) {
        int n = count(item);
        report(fails, n == want, trait + ", " + what + ": " + n + ", should be " + want);
    }

    private static void report(List<String> fails, boolean ok, String line) {
        com.mojang.logging.LogUtils.getLogger().info("Lucky Throw drops {}: {}", ok ? "ok" : "WRONG", line);
        if (!ok) fails.add(line);
    }

    private static int count(Item item) {
        int n = 0;
        if (dropped == null) return -1;
        for (ItemEntity e : dropped) if (e.getItem().is(item)) n += e.getItem().getCount();
        return n;
    }

    private static void kill(ServerLevel level, LivingEntity victim, Player killer, ItemStack weapon) {
        ThrowingWeaponEntity knife = new ThrowingWeaponEntity(ModEntities.THROWING_WEAPON.get(), killer, level, weapon.copy());
        knife.setWeapon(weapon);
        dropped = null;
        watched = victim;
        try {
            victim.die(level.damageSources().thrown(knife, killer));
        } finally {
            watched = null;
            if (dropped != null) dropped.forEach(ItemEntity::discard);
            victim.discard();
        }
    }

    private static LivingEntity mob(ServerLevel level, Vec3 at, String type) {
        LivingEntity e = (LivingEntity) BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(type)).create(level, EntitySpawnReason.COMMAND);
        // A llama only gets its strength, and so its cargo slots, from a real spawn.
        if ("llama".equals(type)) {
            ((Mob) e).finalizeSpawn(level, level.getCurrentDifficultyAt(e.blockPosition()), EntitySpawnReason.COMMAND, null);
        }
        e.setPos(at.x, at.y, at.z);
        return e;
    }

    private static void slot(LivingEntity mob, int slot, ItemStack stack) {
        if (!mob.getSlot(slot).set(stack)) throw new IllegalStateException("no slot " + slot + " on " + mob);
    }

    private static Player victim(ServerLevel level) {
        return new Player(level, new GameProfile(UUID.randomUUID(), "swu_victim")) {
            @Override
            public GameType gameMode() {
                return GameType.SURVIVAL;
            }

            @Override
            public boolean isSpectator() {
                return false;
            }

            @Override
            public boolean isCreative() {
                return false;
            }
        };
    }
}
