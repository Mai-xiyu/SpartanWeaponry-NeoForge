package org.xiyu.spartanweaponryunofficial.util;

import net.minecraft.world.item.Item;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.api.WeaponMaterial;
import org.xiyu.spartanweaponryunofficial.api.SpartanWeaponryAPI;
import org.xiyu.spartanweaponryunofficial.api.SpartanWeaponryAPI.WeaponItemType;
import org.xiyu.spartanweaponryunofficial.item.*;

public class WeaponFactory {
    /**
     * A special functional interface to create Spartan Weaponry weapons with using the same parameters for each one
     *
     * @param <T> An item type to be created using this function
     * @author ObliviousSpartan
     */
    @FunctionalInterface
    public interface WeaponFunction<T extends Item> {
        T create(WeaponMaterial material, Item.Properties property);
    }

    public static final WeaponFunction<SwordBaseItem> DAGGER = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.DAGGER, Defaults.DamageBaseDagger, Defaults.DamageMultiplierDagger, Defaults.SpeedDagger, "item." + ModSpartanWeaponry.ID + ".custom_dagger"), WeaponItemType.DAGGER, material);

    public static final WeaponFunction<SwordBaseItem> PARRYING_DAGGER = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.PARRYING_DAGGER, Defaults.DamageBaseParryingDagger, Defaults.DamageMultiplierParryingDagger, Defaults.SpeedParryingDagger, "item." + ModSpartanWeaponry.ID + ".custom_parrying_dagger"), WeaponItemType.PARRYING_DAGGER, material);

    public static final WeaponFunction<SwordBaseItem> LONGSWORD = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.LONGSWORD, Defaults.DamageBaseLongsword, Defaults.DamageMultiplierLongsword, Defaults.SpeedLongsword, "item." + ModSpartanWeaponry.ID + ".custom_longsword"), WeaponItemType.LONGSWORD, material);

    public static final WeaponFunction<SwordBaseItem> KATANA = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.KATANA, Defaults.DamageBaseKatana, Defaults.DamageMultiplierKatana, Defaults.SpeedKatana, "item." + ModSpartanWeaponry.ID + ".custom_katana"), WeaponItemType.KATANA, material);

    public static final WeaponFunction<SwordBaseItem> SABER = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.SABER, Defaults.DamageBaseSaber, Defaults.DamageMultiplierSaber, Defaults.SpeedSaber, "item." + ModSpartanWeaponry.ID + ".custom_saber"), WeaponItemType.SABER, material);

    public static final WeaponFunction<SwordBaseItem> RAPIER = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.RAPIER, Defaults.DamageBaseRapier, Defaults.DamageMultiplierRapier, Defaults.SpeedRapier, "item." + ModSpartanWeaponry.ID + ".custom_rapier"), WeaponItemType.RAPIER, material);

    public static final WeaponFunction<SwordBaseItem> GREATSWORD = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.GREATSWORD, Defaults.DamageBaseGreatsword, Defaults.DamageMultiplierGreatsword, Defaults.SpeedGreatsword, "item." + ModSpartanWeaponry.ID + ".custom_greatsword"), WeaponItemType.GREATSWORD, material);

    public static final WeaponFunction<SwordBaseItem> BATTLE_HAMMER = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.BATTLE_HAMMER, Defaults.DamageBaseBattleHammer, Defaults.DamageMultiplierBattleHammer, Defaults.SpeedBattleHammer, "item." + ModSpartanWeaponry.ID + ".custom_hammer"), WeaponItemType.BATTLE_HAMMER, material);

    public static final WeaponFunction<SwordBaseItem> WARHAMMER = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.WARHAMMER, Defaults.DamageBaseWarhammer, Defaults.DamageMultiplierWarhammer, Defaults.SpeedWarhammer, "item." + ModSpartanWeaponry.ID + ".custom_warhammer"), WeaponItemType.WARHAMMER, material);

    public static final WeaponFunction<SwordBaseItem> SPEAR = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.SPEAR, Defaults.DamageBaseSpear, Defaults.DamageMultiplierSpear, Defaults.SpeedSpear, "item." + ModSpartanWeaponry.ID + ".custom_spear"), WeaponItemType.SPEAR, material);

    public static final WeaponFunction<SwordBaseItem> HALBERD = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.HALBERD, Defaults.DamageBaseHalberd, Defaults.DamageMultiplierHalberd, Defaults.SpeedHalberd, "item." + ModSpartanWeaponry.ID + ".custom_halberd"), WeaponItemType.HALBERD, material);

    public static final WeaponFunction<SwordBaseItem> PIKE = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.PIKE, Defaults.DamageBasePike, Defaults.DamageMultiplierPike, Defaults.SpeedPike, "item." + ModSpartanWeaponry.ID + ".custom_pike"), WeaponItemType.PIKE, material);

    public static final WeaponFunction<SwordBaseItem> LANCE = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.LANCE, Defaults.DamageBaseLance, Defaults.DamageMultiplierLance, Defaults.SpeedLance, "item." + ModSpartanWeaponry.ID + ".custom_lance"), WeaponItemType.LANCE, material);

    public static final WeaponFunction<LongbowItem> LONGBOW = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new LongbowItem(prop, material, "item." + ModSpartanWeaponry.ID + ".custom_longbow"), WeaponItemType.LONGBOW, material);

    public static final WeaponFunction<HeavyCrossbowItem> HEAVY_CROSSBOW = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new HeavyCrossbowItem(prop, material, "item." + ModSpartanWeaponry.ID + ".custom_heavy_crossbow"), WeaponItemType.HEAVY_CROSSBOW, material);

    public static final WeaponFunction<ThrowingWeaponItem> THROWING_KNIFE = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new ThrowingKnifeItem(prop, material, WeaponArchetype.THROWING_KNIFE, "item." + ModSpartanWeaponry.ID + ".custom_throwing_knife"), WeaponItemType.THROWING_KNIFE, material);

    public static final WeaponFunction<ThrowingWeaponItem> TOMAHAWK = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new TomahawkItem(prop, material, WeaponArchetype.TOMAHAWK, "item." + ModSpartanWeaponry.ID + ".custom_tomahawk"), WeaponItemType.TOMAHAWK, material);

    public static final WeaponFunction<ThrowingWeaponItem> JAVELIN = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new JavelinItem(prop, material, WeaponArchetype.JAVELIN, "item." + ModSpartanWeaponry.ID + ".custom_javelin"), WeaponItemType.JAVELIN, material);

    public static final WeaponFunction<ThrowingWeaponItem> BOOMERANG = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new BoomerangItem(prop, material, WeaponArchetype.BOOMERANG, "item." + ModSpartanWeaponry.ID + ".custom_boomerang"), WeaponItemType.BOOMERANG, material);

    public static final WeaponFunction<SwordBaseItem> BATTLEAXE = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.BATTLEAXE, Defaults.DamageBaseBattleaxe, Defaults.DamageMultiplierBattleaxe, Defaults.SpeedBattleaxe, "item." + ModSpartanWeaponry.ID + ".custom_battleaxe"), WeaponItemType.BATTLEAXE, material);

    public static final WeaponFunction<SwordBaseItem> FLANGED_MACE = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.FLANGED_MACE, Defaults.DamageBaseFlangedMace, Defaults.DamageMultiplierFlangedMace, Defaults.SpeedFlangedMace, "item." + ModSpartanWeaponry.ID + ".custom_flanged_mace"), WeaponItemType.FLANGED_MACE, material);

    public static final WeaponFunction<SwordBaseItem> GLAIVE = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.GLAIVE, Defaults.DamageBaseGlaive, Defaults.DamageMultiplierGlaive, Defaults.SpeedGlaive, "item." + ModSpartanWeaponry.ID + ".custom_glaive"), WeaponItemType.GLAIVE, material);

    public static final WeaponFunction<SwordBaseItem> QUARTERSTAFF = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.QUARTERSTAFF, Defaults.DamageBaseQuarterstaff, Defaults.DamageMultiplierQuarterstaff, Defaults.SpeedQuarterstaff, "item." + ModSpartanWeaponry.ID + ".custom_quarterstaff"), WeaponItemType.QUARTERSTAFF, material);

    public static final WeaponFunction<SwordBaseItem> SCYTHE = (material, prop) -> SpartanWeaponryAPI.classifyWeapon(new SwordBaseItem(prop, material, WeaponArchetype.SCYTHE, Defaults.DamageBaseScythe, Defaults.DamageMultiplierScythe, Defaults.SpeedScythe, "item." + ModSpartanWeaponry.ID + ".custom_scythe"), WeaponItemType.SCYTHE, material);
}
