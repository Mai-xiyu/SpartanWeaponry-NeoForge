package org.xiyu.spartanweaponryunofficial.api.data.model;

import com.google.gson.JsonObject;
import net.minecraft.client.color.item.Potion;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import org.xiyu.spartanweaponryunofficial.client.color.OilTintSource;
import org.xiyu.spartanweaponryunofficial.client.model.WeaponModelProperty;
import org.xiyu.spartanweaponryunofficial.client.model.WeaponModelProperty.Kind;

/** Helpers for 26.1 client item definitions and geometry models, usable by addons. */
public class ModelGenerator {
    protected final ItemModelGenerators generators;
    public ModelGenerator(ItemModelGenerators generators) { this.generators = generators; }
    private Identifier id(Item item) { return BuiltInRegistries.ITEM.getKey(item); }

    private String textureName(Item item) {
        String path = id(item).getPath();
        if (path.startsWith("heavy_crossbow_") && path.endsWith("_strengthened"))
            return path.substring(15, path.length() - 13) + "_heavy_crossbow";
        if (path.startsWith("longbow_") && path.endsWith("_strengthened"))
            return path.substring(8, path.length() - 13) + "_longbow";
        for (String material : new String[] {"wooden", "stone", "leather", "copper", "iron", "golden",
                "diamond", "netherite", "tin", "bronze", "steel", "silver", "electrum", "lead",
                "nickel", "invar", "constantan", "platinum", "aluminum"})
            if (path.endsWith("_" + material))
                return material + "_" + path.substring(0, path.length() - material.length() - 1);
        return path;
    }
    protected Identifier texture(Item item, String folder, String suffix) {
        return Identifier.fromNamespaceAndPath(id(item).getNamespace(), "item/"
                + (folder.isEmpty() ? "" : folder + "/") + textureName(item) + suffix);
    }
    /** Texture values are complete resource IDs. */
    public Identifier model(Item item, String suffix, Identifier parent, Identifier... layers) {
        Identifier model = id(item).withPath(path -> "item/" + path + suffix);
        generators.modelOutput.accept(model, () -> {
            JsonObject json = new JsonObject();
            json.addProperty("parent", parent.toString());
            JsonObject textures = new JsonObject();
            for (int i = 0; i < layers.length; i++) textures.addProperty("layer" + i, layers[i].toString());
            json.add("textures", textures);
            return json;
        });
        return model;
    }
    private ItemModel.Unbaked state(Kind kind, ItemModel.Unbaked yes, ItemModel.Unbaked no) {
        return ItemModelUtils.rangeSelect(new WeaponModelProperty(kind), no, ItemModelUtils.override(yes, 1));
    }
    private ItemModel.Unbaked meleeState(Item item, String suffix, Identifier parent, Identifier texture, Identifier coating) {
        Identifier plain = model(item, suffix, parent, texture);
        if (coating == null) return ItemModelUtils.plainModel(plain);
        Identifier coated = model(item, suffix + "_coated", parent, texture, coating);
        return state(Kind.COATED, ItemModelUtils.tintedModel(coated,
                ItemModelUtils.constantTint(-1), new OilTintSource()), ItemModelUtils.plainModel(plain));
    }
    public Identifier createSimpleModel(Item item) { return createSimpleModel(item, null, ""); }
    public Identifier createVanillaSwordModels(Item item) {
        var model = meleeState(item, "", Identifier.withDefaultNamespace("item/handheld"), texture(item, "", ""),
                Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/vanilla_sword"));
        generators.itemModelOutput.accept(item, model);
        return id(item).withPrefix("item/");
    }
    public Identifier createSimpleModel(Item item, String folder) { return createSimpleModel(item, null, folder); }
    public Identifier createSimpleModel(Item item, Identifier parent) { return createSimpleModel(item, parent, ""); }
    public Identifier createSimpleModel(Item item, Identifier parent, String folder) {
        Identifier model = model(item, "", parent == null ? Identifier.withDefaultNamespace("item/generated") : parent, texture(item, folder, ""));
        generators.itemModelOutput.accept(item, ItemModelUtils.plainModel(model));
        return model;
    }
    public Identifier createMeleeWeaponModels(Item item, Identifier base, Identifier coating) {
        return createMeleeWeaponModels(item, base, coating, "");
    }
    public Identifier createMeleeWeaponModels(Item item, Identifier base, Identifier coating, String folder) {
        Identifier texture = texture(item, folder, "");
        var normal = meleeState(item, "", base, texture, coating);
        var blocking = meleeState(item, "_blocking", base.withSuffix("_blocking"), texture, coating);
        var throwing = meleeState(item, "_throwing", base.withSuffix("_throwing"), texture, coating);
        generators.itemModelOutput.accept(item, state(Kind.THROWING, throwing, state(Kind.BLOCKING, blocking, normal)));
        return id(item).withPrefix("item/");
    }
    public Identifier createCestusModels(Item item, Identifier base, Identifier coating) {
        return createCestusModels(item, base, coating, "");
    }
    public Identifier createCestusModels(Item item, Identifier base, Identifier coating, String folder) {
        // Explicit Cestus elements do not support generated coating layers.
        return createMeleeWeaponModels(item, base, null, folder);
    }
    public Identifier createThrowingWeaponModels(Item item, Identifier base, Identifier throwing, Identifier empty) {
        return createThrowingWeaponModels(item, base, throwing, empty, "");
    }
    public Identifier createThrowingWeaponModels(Item item, Identifier base, Identifier throwing, Identifier empty, String folder) {
        var normal = ItemModelUtils.plainModel(model(item, "", base, texture(item, folder, "")));
        var held = ItemModelUtils.plainModel(model(item, "_throwing", throwing, texture(item, folder, "")));
        generators.itemModelOutput.accept(item, state(Kind.EMPTY, ItemModelUtils.plainModel(empty), state(Kind.THROWING, held, normal)));
        return id(item).withPrefix("item/");
    }
    public Identifier createLongbowModels(Item item) { return createLongbowModels(item, ""); }
    public Identifier createLongbowModels(Item item, String folder) { return bow(item, folder, false); }
    public Identifier createHeavyCrossbowModels(Item item) { return createHeavyCrossbowModels(item, ""); }
    public Identifier createHeavyCrossbowModels(Item item, String folder) { return bow(item, folder, true); }
    private Identifier bow(Item item, String folder, boolean crossbow) {
        Identifier base = crossbow ? BaseModels.HEAVY_CROSSBOW : BaseModels.LONGBOW;
        var normal = ItemModelUtils.plainModel(model(item, "", base, texture(item, folder, "_standby")));
        ItemModel.Unbaked[] pulling = new ItemModel.Unbaked[3];
        for (int i = 0; i < 3; i++)
            pulling[i] = ItemModelUtils.plainModel(model(item, "_pulling_" + i, base.withSuffix("_pulling"), texture(item, folder, "_pulling_" + i)));
        var draw = ItemModelUtils.rangeSelect(new WeaponModelProperty(Kind.PULL), pulling[0],
                ItemModelUtils.override(pulling[1], 0.65f), ItemModelUtils.override(pulling[2], crossbow ? 1 : 0.9f));
        ItemModel.Unbaked result = ItemModelUtils.conditional(ItemModelUtils.isUsingItem(), draw, normal);
        if (crossbow) {
            var loaded = ItemModelUtils.plainModel(model(item, "_loaded", BaseModels.HEAVY_CROSSBOW_LOADED, texture(item, folder, "_loaded")));
            var firing = ItemModelUtils.plainModel(model(item, "_firing", BaseModels.HEAVY_CROSSBOW_FIRING, texture(item, folder, "_loaded")));
            result = state(Kind.LOADED, ItemModelUtils.conditional(ItemModelUtils.isUsingItem(), firing, loaded), result);
        }
        generators.itemModelOutput.accept(item, result);
        return id(item).withPrefix("item/");
    }
    public void createTippedProjectile(Item item, boolean bolt) {
        Identifier model = model(item, "", Identifier.withDefaultNamespace("item/generated"), texture(item, "", "_base"),
                Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/tipped_" + (bolt ? "bolt" : "arrow") + "_head"));
        generators.itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, ItemModelUtils.constantTint(-1), new Potion(-1)));
    }
    public void createQuiverModels(Item item, int variants) {
        Identifier base = Identifier.withDefaultNamespace("item/generated");
        var fallback = ItemModelUtils.plainModel(model(item, "", base, texture(item, "", "_base")));
        var entries = new java.util.ArrayList<net.minecraft.client.renderer.item.RangeSelectItemModel.Entry>();
        for (int i = 1; i <= variants; i++)
            entries.add(ItemModelUtils.override(ItemModelUtils.plainModel(model(item, "_" + i, base, texture(item, "", "_" + i))), i));
        generators.itemModelOutput.accept(item, ItemModelUtils.rangeSelect(new WeaponModelProperty(Kind.QUIVER), fallback, entries));
    }
    public void createWeaponOilModel(Item item) {
        Identifier model = model(item, "", Identifier.withDefaultNamespace("item/generated"), texture(item, "", "_bottle"), texture(item, "", "_bottle_overlay"));
        generators.itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, ItemModelUtils.constantTint(-1), new OilTintSource()));
    }

    public Identifier createDaggerModels(Item item) { return createDaggerModels(item, ""); }
    public Identifier createDaggerModels(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.DAGGER, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/dagger"), folder);
    }

    public Identifier createParryingDaggerModels(Item item) { return createParryingDaggerModels(item, ""); }
    public Identifier createParryingDaggerModels(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.PARRYING_DAGGER, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/parrying_dagger"), folder);
    }

    public Identifier createLongswordModel(Item item) { return createLongswordModel(item, ""); }
    public Identifier createLongswordModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.LONGSWORD, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/longsword"), folder);
    }

    public Identifier createKatanaModel(Item item) { return createKatanaModel(item, ""); }
    public Identifier createKatanaModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.KATANA, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/katana"), folder);
    }

    public Identifier createSaberModel(Item item) { return createSaberModel(item, ""); }
    public Identifier createSaberModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.SABER, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/saber"), folder);
    }

    public Identifier createRapierModel(Item item) { return createRapierModel(item, ""); }
    public Identifier createRapierModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.RAPIER, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/rapier"), folder);
    }

    public Identifier createGreatswordModel(Item item) { return createGreatswordModel(item, ""); }
    public Identifier createGreatswordModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.GREATSWORD, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/greatsword"), folder);
    }

    public Identifier createClubModel(Item item) { return createClubModel(item, ""); }
    public Identifier createClubModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.CLUB, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/club"), folder);
    }

    public Identifier createCestusModel(Item item) { return createCestusModel(item, ""); }
    public Identifier createCestusModel(Item item, String folder) {
        return createCestusModels(item, BaseModels.CESTUS, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/cestus"), folder);
    }

    public Identifier createBattleHammerModel(Item item) { return createBattleHammerModel(item, ""); }
    public Identifier createBattleHammerModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.BATTLE_HAMMER, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/battle_hammer"), folder);
    }

    public Identifier createWarhammerModel(Item item) { return createWarhammerModel(item, ""); }
    public Identifier createWarhammerModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.WARHAMMER, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/warhammer"), folder);
    }

    public Identifier createSpearModel(Item item) { return createSpearModel(item, ""); }
    public Identifier createSpearModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.SPEAR, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/spear"), folder);
    }

    public Identifier createHalberdModel(Item item) { return createHalberdModel(item, ""); }
    public Identifier createHalberdModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.HALBERD, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/halberd"), folder);
    }

    public Identifier createPikeModel(Item item) { return createPikeModel(item, ""); }
    public Identifier createPikeModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.PIKE, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/pike"), folder);
    }

    public Identifier createLanceModel(Item item) { return createLanceModel(item, ""); }
    public Identifier createLanceModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.LANCE, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/lance"), folder);
    }

    public Identifier createBattleaxeModel(Item item) { return createBattleaxeModel(item, ""); }
    public Identifier createBattleaxeModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.BATTLEAXE, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/battleaxe"), folder);
    }

    public Identifier createFlangedMaceModel(Item item) { return createFlangedMaceModel(item, ""); }
    public Identifier createFlangedMaceModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.FLANGED_MACE, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/flanged_mace"), folder);
    }

    public Identifier createGlaiveModel(Item item) { return createGlaiveModel(item, ""); }
    public Identifier createGlaiveModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.GLAIVE, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/glaive"), folder);
    }

    public Identifier createQuarterstaffModel(Item item) { return createQuarterstaffModel(item, ""); }
    public Identifier createQuarterstaffModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.QUARTERSTAFF, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/quarterstaff"), folder);
    }

    public Identifier createScytheModel(Item item) { return createScytheModel(item, ""); }
    public Identifier createScytheModel(Item item, String folder) {
        return createMeleeWeaponModels(item, BaseModels.SCYTHE, Identifier.fromNamespaceAndPath("spartan_weaponry_unofficial", "item/coating/scythe"), folder);
    }

    public Identifier createThrowingKnifeModels(Item item) { return createThrowingKnifeModels(item, ""); }
    public Identifier createThrowingKnifeModels(Item item, String folder) {
        return createThrowingWeaponModels(item, BaseModels.THROWING_KNIFE, BaseModels.THROWING_KNIFE_THROWING, BaseModels.THROWING_KNIFE_EMPTY, folder);
    }

    public Identifier createTomahawkModels(Item item) { return createTomahawkModels(item, ""); }
    public Identifier createTomahawkModels(Item item, String folder) {
        return createThrowingWeaponModels(item, BaseModels.TOMAHAWK, BaseModels.TOMAHAWK_THROWING, BaseModels.TOMAHAWK_EMPTY, folder);
    }

    public Identifier createJavelinModels(Item item) { return createJavelinModels(item, ""); }
    public Identifier createJavelinModels(Item item, String folder) {
        return createThrowingWeaponModels(item, BaseModels.JAVELIN, BaseModels.JAVELIN_THROWING, BaseModels.JAVELIN_EMPTY, folder);
    }

    public Identifier createBoomerangModels(Item item) { return createBoomerangModels(item, ""); }
    public Identifier createBoomerangModels(Item item, String folder) {
        return createThrowingWeaponModels(item, BaseModels.BOOMERANG, BaseModels.BOOMERANG_THROWING, BaseModels.BOOMERANG_EMPTY, folder);
    }
}
