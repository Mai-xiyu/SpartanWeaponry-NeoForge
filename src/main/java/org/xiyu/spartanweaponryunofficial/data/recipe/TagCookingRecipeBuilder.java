package org.xiyu.spartanweaponryunofficial.data.recipe;

import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import org.xiyu.spartanweaponryunofficial.api.crafting.condition.TypeDisabledCondition;
import org.xiyu.spartanweaponryunofficial.item.crafting.TagBlastingRecipe;
import org.xiyu.spartanweaponryunofficial.item.crafting.TagSmeltingRecipe;
import net.neoforged.neoforge.common.conditions.NotCondition;
import net.neoforged.neoforge.common.conditions.TagEmptyCondition;

public final class TagCookingRecipeBuilder {
    private final ImmutableMap<String, Item> ingredients;
    private final RecipeCategory category;
    private final TagKey<Item> resultTag;
    private final float experience;
    private final int cookingTime;
    private final boolean blasting;
    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();
    private final List<String> disabledTypes = new ArrayList<>();
    private String group = "";

    private TagCookingRecipeBuilder(ImmutableMap<String, Item> ingredients, RecipeCategory category,
            TagKey<Item> resultTag, float experience, int cookingTime, boolean blasting) {
        this.ingredients = ingredients;
        this.category = category;
        this.resultTag = resultTag;
        this.experience = experience;
        this.cookingTime = cookingTime;
        this.blasting = blasting;
    }

    public static TagCookingRecipeBuilder smelting(ImmutableMap<String, Item> ingredients,
            RecipeCategory category, TagKey<Item> resultTag, float experience, int cookingTime) {
        return new TagCookingRecipeBuilder(ingredients, category, resultTag, experience, cookingTime, false);
    }

    public static TagCookingRecipeBuilder blasting(ImmutableMap<String, Item> ingredients,
            RecipeCategory category, TagKey<Item> resultTag, float experience, int cookingTime) {
        return new TagCookingRecipeBuilder(ingredients, category, resultTag, experience, cookingTime, true);
    }

    public TagCookingRecipeBuilder unlockedBy(String name, Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }

    public TagCookingRecipeBuilder group(String group) {
        this.group = group;
        return this;
    }

    public TagCookingRecipeBuilder addDisabledTypes(String... types) {
        this.disabledTypes.addAll(List.of(types));
        return this;
    }

    public Item getResult() {
        return Items.BARRIER;
    }

    public void save(RecipeOutput output, Identifier id) {
        Ingredient ingredient = Ingredient.of(this.ingredients.values().toArray(Item[]::new));
        Recipe<?> recipe = this.blasting
                ? new TagBlastingRecipe(this.group, CookingBookCategory.MISC, ingredient, this.resultTag, this.experience, this.cookingTime)
                : new TagSmeltingRecipe(this.group, CookingBookCategory.MISC, ingredient, this.resultTag, this.experience, this.cookingTime);
        ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, id);
        RecipeUnlockAdvancementBuilder advancement = new RecipeUnlockAdvancementBuilder();
        if (this.criteria.isEmpty()) {
            this.criteria.put("has_weapon", net.minecraft.advancements.criterion.InventoryChangeTrigger.TriggerInstance.hasItems(
                    net.minecraft.advancements.criterion.ItemPredicate.Builder.item().of(
                            net.minecraft.core.registries.BuiltInRegistries.ITEM, this.ingredients.values().toArray(Item[]::new))));
        }
        this.criteria.forEach(advancement::unlockedBy);
        output.withConditions(new NotCondition(new TagEmptyCondition<>(this.resultTag)),
                        new TypeDisabledCondition(this.disabledTypes))
                .accept(key, recipe, advancement.build(output, key, this.category));
    }
}
