package org.xiyu.spartanweaponryunofficial.api;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.xiyu.spartanweaponryunofficial.api.tags.ModItemTags;
import org.xiyu.spartanweaponryunofficial.util.Log;
import org.xiyu.spartanweaponryunofficial.util.WeaponType;
import org.xiyu.spartanweaponryunofficial.util.WeaponFactory;

/**
 * Main addon-facing entry point for Spartan Weaponry Unofficial.
 *
 * <p>Addons should use {@code registerItem} and pass its registered properties through
 * {@link #createWeapon(WeaponItemType, WeaponMaterial, Item.Properties)} or the corresponding
 * {@code createXxx(material, properties)} wrapper. Classification and tag helper methods are metadata helpers;
 * they do not register game content or write data files by themselves.
 *
 * <p>The internal handler bridge is initialized by Spartan Weaponry during mod construction and is
 * not part of the addon extension surface.
 */
public class SpartanWeaponryAPI {
    public static final int API_VERSION = 15;
    public static final String MOD_ID = "spartan_weaponry_unofficial";

    private static IInternalMethodHandler internalHandler = null;
    private static final Map<Item, WeaponClassification> weaponClassifications =
            Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * Addon-facing weapon descriptors for the built-in Spartan Weaponry weapon factories.
     *
     * <p>These descriptors are a stable API layer over the existing {@code
     * createXxx(WeaponMaterial)} methods. They do not register items and they do not replace the
     * existing methods.
     */
    public enum WeaponItemType {
        DAGGER("dagger", "daggers", WeaponType.MELEE, WeaponFactory.DAGGER::create),
        PARRYING_DAGGER(
                "parrying_dagger",
                "parrying_daggers",
                WeaponType.MELEE,
                WeaponFactory.PARRYING_DAGGER::create),
        LONGSWORD(
                "longsword", "longswords", WeaponType.MELEE, WeaponFactory.LONGSWORD::create),
        KATANA("katana", "katanas", WeaponType.MELEE, WeaponFactory.KATANA::create),
        SABER("saber", "sabers", WeaponType.MELEE, WeaponFactory.SABER::create),
        RAPIER("rapier", "rapiers", WeaponType.MELEE, WeaponFactory.RAPIER::create),
        GREATSWORD(
                "greatsword",
                "greatswords",
                WeaponType.MELEE,
                WeaponFactory.GREATSWORD::create),
        BATTLE_HAMMER(
                "battle_hammer",
                "battle_hammers",
                WeaponType.MELEE,
                WeaponFactory.BATTLE_HAMMER::create),
        WARHAMMER(
                "warhammer", "warhammers", WeaponType.MELEE, WeaponFactory.WARHAMMER::create),
        SPEAR("spear", "spears", WeaponType.MELEE, WeaponFactory.SPEAR::create),
        HALBERD("halberd", "halberds", WeaponType.MELEE, WeaponFactory.HALBERD::create),
        PIKE("pike", "pikes", WeaponType.MELEE, WeaponFactory.PIKE::create),
        LANCE("lance", "lances", WeaponType.MELEE, WeaponFactory.LANCE::create),
        LONGBOW("longbow", "longbows", WeaponType.RANGED, WeaponFactory.LONGBOW::create),
        HEAVY_CROSSBOW(
                "heavy_crossbow",
                "heavy_crossbows",
                WeaponType.RANGED,
                WeaponFactory.HEAVY_CROSSBOW::create),
        THROWING_KNIFE(
                "throwing_knife",
                "throwing_knives",
                WeaponType.THROWING,
                WeaponFactory.THROWING_KNIFE::create),
        TOMAHAWK("tomahawk", "tomahawks", WeaponType.THROWING, WeaponFactory.TOMAHAWK::create),
        JAVELIN("javelin", "javelins", WeaponType.THROWING, WeaponFactory.JAVELIN::create),
        BOOMERANG(
                "boomerang",
                "boomerangs",
                WeaponType.THROWING,
                WeaponFactory.BOOMERANG::create),
        BATTLEAXE(
                "battleaxe", "battleaxes", WeaponType.MELEE, WeaponFactory.BATTLEAXE::create),
        FLANGED_MACE(
                "flanged_mace",
                "flanged_maces",
                WeaponType.MELEE,
                WeaponFactory.FLANGED_MACE::create),
        GLAIVE("glaive", "glaives", WeaponType.MELEE, WeaponFactory.GLAIVE::create),
        QUARTERSTAFF(
                "quarterstaff",
                "quarterstaves",
                WeaponType.MELEE,
                WeaponFactory.QUARTERSTAFF::create),
        SCYTHE("scythe", "scythes", WeaponType.MELEE, WeaponFactory.SCYTHE::create);

        private final String serializedName;
        private final String pluralName;
        private final WeaponType weaponType;
        private final BiFunction<WeaponMaterial, Item.Properties, Item> factory;

        WeaponItemType(
                String serializedName,
                String pluralName,
                WeaponType weaponType,
                BiFunction<WeaponMaterial, Item.Properties, Item> factory) {
            this.serializedName = serializedName;
            this.pluralName = pluralName;
            this.weaponType = weaponType;
            this.factory = factory;
        }

        /**
         * Returns the stable lowercase id segment used by this weapon type, for example {@code
         * longsword} or {@code heavy_crossbow}.
         */
        public String getSerializedName() {
            return this.serializedName;
        }

        /**
         * Returns the plural id segment used for grouped weapon item tags, for example {@code
         * longswords}, {@code heavy_crossbows}, or {@code throwing_knives}.
         */
        public String getPluralName() {
            return this.pluralName;
        }

        /**
         * Returns the item tag path used for this weapon type under the Spartan Weaponry namespace.
         */
        public String getTagPath() {
            return "weapons/" + this.pluralName;
        }

        /** Returns the broad trait category used by this weapon type. */
        public WeaponType getWeaponType() {
            return this.weaponType;
        }

        private Item create(WeaponMaterial material, Item.Properties properties) {
            return this.factory.apply(material, properties);
        }
    }

    /**
     * Use this method in your addon mod to ensure that the API is of the correct version. Use in
     * your mod class constructor. This will throw an exception if the loaded Spartan Weaponry API
     * is older than the requested version.
     *
     * @param modId The addon mod id requesting the API version
     * @param version The minimum expected version
     */
    public static void assertAPIVersion(String modId, int version) {
        if (version > API_VERSION) {
            throw new IllegalStateException(
                    "Spartan Weaponry API version mismatch for addon \""
                            + modId
                            + "\": expected at least "
                            + version
                            + ", but loaded "
                            + API_VERSION
                            + ".");
        }
    }

    /**
     * Legacy factory signature retained for source migration.
     *
     * @deprecated Use {@link #createWeapon(WeaponItemType, WeaponMaterial, Item.Properties)}
     * inside {@code DeferredRegister.Items.registerItem}; 26.1 requires the real item ID during construction.
     *
     * @param weaponType The built-in Spartan Weaponry weapon type to create
     * @param material The material that the weapon is made of
     * @throws IllegalStateException always, with the required registration migration
     */
    @Deprecated
    public static Item createWeapon(WeaponItemType weaponType, WeaponMaterial material) {
        throw new IllegalStateException(
                "Minecraft 26.1 requires Item.Properties with a registered item ID. "
                        + "Use registerItem(name, properties -> "
                        + "SpartanWeaponryAPI.createWeapon(type, material, properties)).");
    }

    public static Item createWeapon(
            WeaponItemType weaponType, WeaponMaterial material, Item.Properties properties) {
        requireInternalHandler();
        WeaponItemType type = Objects.requireNonNull(weaponType, "weaponType");
        WeaponMaterial weaponMaterial = Objects.requireNonNull(material, "material");
        return classifyWeapon(
                type.create(weaponMaterial, Objects.requireNonNull(properties, "properties")),
                type, weaponMaterial);
    }

    /**
     * Records weapon classification metadata on an item and returns the same item.
     *
     * <p>This is called automatically by {@link #createWeapon(WeaponItemType, WeaponMaterial, Item.Properties)} and
     * the corresponding {@code createXxx(material, properties)} methods. Addons that create compatible items
     * without these factories can call this method to opt into classification queries and
     * data-generation tag helpers.
     *
     * @param item The item to classify
     * @param weaponType The weapon type represented by the item
     * @param material The material represented by the item
     * @return The same item instance, for convenient use in registration lambdas
     */
    public static <T extends Item> T classifyWeapon(
            T item, WeaponItemType weaponType, WeaponMaterial material) {
        T weapon = Objects.requireNonNull(item, "item");
        weaponClassifications.put(weapon, new WeaponClassification(weaponType, material));
        return weapon;
    }

    /**
     * Returns classification metadata for an item if it was created or classified through this API.
     */
    public static Optional<WeaponClassification> getWeaponClassification(Item item) {
        return Optional.ofNullable(weaponClassifications.get(Objects.requireNonNull(item, "item")));
    }

    /**
     * Returns classification metadata for a registered item id if it was created or classified
     * through this API.
     */
    public static Optional<WeaponClassification> getWeaponClassification(Identifier itemId) {
        Item item = BuiltInRegistries.ITEM.getValue(Objects.requireNonNull(itemId, "itemId"));
        return item != null && itemId.equals(BuiltInRegistries.ITEM.getKey(item))
                ? getWeaponClassification(item)
                : Optional.empty();
    }

    /**
     * Returns a snapshot of the item classifications known to the API.
     *
     * <p>The map only contains items created through this API or manually passed to {@link
     * #classifyWeapon(Item, WeaponItemType, WeaponMaterial)}. Datapacks can still add items to the
     * same tags without appearing in this runtime metadata snapshot.
     */
    public static Map<Item, WeaponClassification> getKnownWeaponClassifications() {
        synchronized (weaponClassifications) {
            return Map.copyOf(weaponClassifications);
        }
    }

    /**
     * Emits standard item tag assignments for every classified weapon.
     *
     * <p>This is intended for data providers. A typical provider can call {@code
     * SpartanWeaponryAPI.forEachKnownWeaponTag((tag, item) -> this.tag(tag).add(item));}. Runtime
     * tag membership is still controlled by generated datapack JSON, not this method.
     */
    public static void forEachKnownWeaponTag(BiConsumer<TagKey<Item>, Item> consumer) {
        getKnownWeaponClassifications()
                .forEach((item, classification) -> emitWeaponTags(item, classification, consumer));
    }

    /**
     * Emits standard item tag assignments only for classified weapons whose registered id uses the
     * given namespace.
     */
    public static void forEachKnownWeaponTag(
            String namespace, BiConsumer<TagKey<Item>, Item> consumer) {
        Objects.requireNonNull(namespace, "namespace");
        getKnownWeaponClassifications()
                .forEach(
                        (item, classification) -> {
                            Identifier itemId = BuiltInRegistries.ITEM.getKey(item);
                            if (namespace.equals(itemId.getNamespace())) {
                                emitWeaponTags(item, classification, consumer);
                            }
                        });
    }

    public static TagKey<Item> getWeaponTag(WeaponItemType weaponType) {
        return ModItemTags.weaponType(weaponType);
    }

    public static TagKey<Item> getMaterialTag(WeaponMaterial material) {
        return ModItemTags.material(Objects.requireNonNull(material, "material"));
    }

    public static TagKey<Item> getMaterialTag(String materialName) {
        return ModItemTags.material(materialName);
    }

    public static TagKey<Item> getNamespaceTag(String namespace) {
        return ModItemTags.namespace(namespace);
    }

    public static TagKey<Item> getNamespaceTag(Item item) {
        Identifier itemId =
                BuiltInRegistries.ITEM.getKey(Objects.requireNonNull(item, "item"));
        return getNamespaceTag(itemId.getNamespace());
    }

    private static void emitWeaponTags(
            Item item,
            WeaponClassification classification,
            BiConsumer<TagKey<Item>, Item> consumer) {
        Objects.requireNonNull(consumer, "consumer");
        consumer.accept(ModItemTags.WEAPONS, item);
        consumer.accept(classification.weaponTag(), item);
        consumer.accept(classification.materialTag(), item);
        consumer.accept(getNamespaceTag(item), item);
    }

    // ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ----
    // Weapon Creation methods
    // ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ----

    /**
     * Creates a new dagger using the specified material. The caller is responsible for registering
     * the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createDagger(WeaponMaterial material) {
        return createWeapon(WeaponItemType.DAGGER, material);
    }

    public static Item createDagger(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.DAGGER, material, properties);
    }

    /**
     * Creates a new parrying dagger using the specified material. The caller is responsible for
     * registering the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createParryingDagger(WeaponMaterial material) {
        return createWeapon(WeaponItemType.PARRYING_DAGGER, material);
    }

    public static Item createParryingDagger(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.PARRYING_DAGGER, material, properties);
    }

    /**
     * Creates a new longsword using the specified material. The caller is responsible for
     * registering the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createLongsword(WeaponMaterial material) {
        return createWeapon(WeaponItemType.LONGSWORD, material);
    }

    public static Item createLongsword(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.LONGSWORD, material, properties);
    }

    /**
     * Creates a new katana using the specified material. The caller is responsible for registering
     * the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createKatana(WeaponMaterial material) {
        return createWeapon(WeaponItemType.KATANA, material);
    }

    public static Item createKatana(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.KATANA, material, properties);
    }

    /**
     * Creates a new saber using the specified material. The caller is responsible for registering
     * the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createSaber(WeaponMaterial material) {
        return createWeapon(WeaponItemType.SABER, material);
    }

    public static Item createSaber(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.SABER, material, properties);
    }

    /**
     * Creates a new rapier using the specified material. The caller is responsible for registering
     * the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createRapier(WeaponMaterial material) {
        return createWeapon(WeaponItemType.RAPIER, material);
    }

    public static Item createRapier(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.RAPIER, material, properties);
    }

    /**
     * Creates a new greatsword using the specified material. The caller is responsible for
     * registering the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createGreatsword(WeaponMaterial material) {
        return createWeapon(WeaponItemType.GREATSWORD, material);
    }

    public static Item createGreatsword(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.GREATSWORD, material, properties);
    }

    /**
     * Creates a new battle hammer using the specified material. The caller is responsible for
     * registering the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createBattleHammer(WeaponMaterial material) {
        return createWeapon(WeaponItemType.BATTLE_HAMMER, material);
    }

    public static Item createBattleHammer(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.BATTLE_HAMMER, material, properties);
    }

    /**
     * Creates a new warhammer using the specified material. The caller is responsible for
     * registering the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createWarhammer(WeaponMaterial material) {
        return createWeapon(WeaponItemType.WARHAMMER, material);
    }

    public static Item createWarhammer(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.WARHAMMER, material, properties);
    }

    /**
     * Creates a new spear using the specified material. The caller is responsible for registering
     * the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createSpear(WeaponMaterial material) {
        return createWeapon(WeaponItemType.SPEAR, material);
    }

    public static Item createSpear(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.SPEAR, material, properties);
    }

    /**
     * Creates a new halberd using the specified material. The caller is responsible for registering
     * the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createHalberd(WeaponMaterial material) {
        return createWeapon(WeaponItemType.HALBERD, material);
    }

    public static Item createHalberd(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.HALBERD, material, properties);
    }

    /**
     * Creates a new pike using the specified material. The caller is responsible for registering
     * the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createPike(WeaponMaterial material) {
        return createWeapon(WeaponItemType.PIKE, material);
    }

    public static Item createPike(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.PIKE, material, properties);
    }

    /**
     * Creates a new lance using the specified material. The caller is responsible for registering
     * the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createLance(WeaponMaterial material) {
        return createWeapon(WeaponItemType.LANCE, material);
    }

    public static Item createLance(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.LANCE, material, properties);
    }

    /**
     * Creates a new longbow using the specified material. The caller is responsible for registering
     * the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createLongbow(WeaponMaterial material) {
        return createWeapon(WeaponItemType.LONGBOW, material);
    }

    public static Item createLongbow(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.LONGBOW, material, properties);
    }

    /**
     * Creates a new heavy crossbow using the specified material. The caller is responsible for
     * registering the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createHeavyCrossbow(WeaponMaterial material) {
        return createWeapon(WeaponItemType.HEAVY_CROSSBOW, material);
    }

    public static Item createHeavyCrossbow(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.HEAVY_CROSSBOW, material, properties);
    }

    /**
     * Creates a new throwing knife using the specified material. The caller is responsible for
     * registering the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createThrowingKnife(WeaponMaterial material) {
        return createWeapon(WeaponItemType.THROWING_KNIFE, material);
    }

    public static Item createThrowingKnife(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.THROWING_KNIFE, material, properties);
    }

    /**
     * Creates a new tomahawk using the specified material. The caller is responsible for
     * registering the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createTomahawk(WeaponMaterial material) {
        return createWeapon(WeaponItemType.TOMAHAWK, material);
    }

    public static Item createTomahawk(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.TOMAHAWK, material, properties);
    }

    /**
     * Creates a new javelin using the specified material. The caller is responsible for registering
     * the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createJavelin(WeaponMaterial material) {
        return createWeapon(WeaponItemType.JAVELIN, material);
    }

    public static Item createJavelin(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.JAVELIN, material, properties);
    }

    /**
     * Creates a new boomerang using the specified material. The caller is responsible for
     * registering the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createBoomerang(WeaponMaterial material) {
        return createWeapon(WeaponItemType.BOOMERANG, material);
    }

    public static Item createBoomerang(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.BOOMERANG, material, properties);
    }

    /**
     * Creates a new battleaxe using the specified material. The caller is responsible for
     * registering the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createBattleaxe(WeaponMaterial material) {
        return createWeapon(WeaponItemType.BATTLEAXE, material);
    }

    public static Item createBattleaxe(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.BATTLEAXE, material, properties);
    }

    /**
     * Creates a new flanged mace using the specified material. The caller is responsible for
     * registering the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createFlangedMace(WeaponMaterial material) {
        return createWeapon(WeaponItemType.FLANGED_MACE, material);
    }

    public static Item createFlangedMace(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.FLANGED_MACE, material, properties);
    }

    /**
     * Creates a new glaive using the specified material. The caller is responsible for registering
     * the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createGlaive(WeaponMaterial material) {
        return createWeapon(WeaponItemType.GLAIVE, material);
    }

    public static Item createGlaive(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.GLAIVE, material, properties);
    }

    /**
     * Creates a new quarterstaff using the specified material. The caller is responsible for
     * registering the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createQuarterstaff(WeaponMaterial material) {
        return createWeapon(WeaponItemType.QUARTERSTAFF, material);
    }

    public static Item createQuarterstaff(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.QUARTERSTAFF, material, properties);
    }

    /**
     * Creates a new scythe using the specified material. The caller is responsible for registering
     * the weapon item and recipe.
     *
     * @param material The material that the weapon is made of
     * @return The newly created weapon
     */
    @Deprecated
    public static Item createScythe(WeaponMaterial material) {
        return createWeapon(WeaponItemType.SCYTHE, material);
    }

    public static Item createScythe(WeaponMaterial material, Item.Properties properties) {
        return createWeapon(WeaponItemType.SCYTHE, material, properties);
    }

    // ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ----
    // Internal methods. DO NOT USE!
    // ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ---- ----

    /**
     * This is used to initialize the API and its internal handler and should only be called once
     * during execution.<br>
     * This is already called during Spartan Weaponry's mod construction. Calling it a second time
     * will cause a crash.
     */
    @org.jetbrains.annotations.ApiStatus.Internal
    public static void init(IInternalMethodHandler handler) {
        if (internalHandler != null) {
            throw new IllegalStateException(
                    "Something attempted to replace the Spartan Weaponry API internal handler.\n"
                            + "Remove the mod that has tampered with that handler.");
        }

        internalHandler = Objects.requireNonNull(handler, "handler");
        Log.info("Spartan Weaponry API version " + API_VERSION + " has been initialized!");
    }

    private static IInternalMethodHandler requireInternalHandler() {
        if (internalHandler == null) {
            throw new IllegalStateException(
                    "Spartan Weaponry API has not been initialized yet. "
                            + "Weapon creation is only available after Spartan Weaponry finishes mod construction.");
        }
        return internalHandler;
    }
}
