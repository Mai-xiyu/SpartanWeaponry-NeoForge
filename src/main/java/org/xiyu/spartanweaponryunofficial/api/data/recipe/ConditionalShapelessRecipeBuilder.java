package org.xiyu.spartanweaponryunofficial.api.data.recipe;

import com.google.common.collect.Lists;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.extensions.IRecipeOutputExtension;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Shapeless recipe builder with optional NeoForge conditions.
 */
public class ConditionalShapelessRecipeBuilder {
    private final ItemStackTemplate result;
    private final RecipeCategory category;
    private final List<Ingredient> ingredients = Lists.newArrayList();
    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();
    private String group;
    private final List<ICondition> conditions = new ArrayList<>();

    private ConditionalShapelessRecipeBuilder(RecipeCategory categoryIn, ItemStackTemplate resultIn) {
        this.category = categoryIn;
        this.result = resultIn;
    }

    public static ConditionalShapelessRecipeBuilder shapeless(ItemStack stackIn) {
        return shapeless(RecipeCategory.COMBAT, stackIn, 1);
    }

    public static ConditionalShapelessRecipeBuilder shapeless(ItemStack stackIn, int countIn) {
        return shapeless(RecipeCategory.COMBAT, stackIn, countIn);
    }

    public static ConditionalShapelessRecipeBuilder shapeless(ItemLike itemIn) {
        return shapeless(itemIn, 1);
    }

    public static ConditionalShapelessRecipeBuilder shapeless(ItemLike itemIn, int countIn) {
        return new ConditionalShapelessRecipeBuilder(RecipeCategory.COMBAT, new ItemStackTemplate(itemIn.asItem(), countIn));
    }

    public static ConditionalShapelessRecipeBuilder shapeless(RecipeCategory categoryIn, ItemStack stackIn, int countIn) {
        return new ConditionalShapelessRecipeBuilder(categoryIn, ItemStackTemplate.fromNonEmptyStack(stackIn).withCount(countIn));
    }

    public static ConditionalShapelessRecipeBuilder shapeless(ItemStackTemplate template, int count) {
        return new ConditionalShapelessRecipeBuilder(RecipeCategory.COMBAT, template.withCount(count));
    }

    public ConditionalShapelessRecipeBuilder requires(TagKey<Item> tagIn) {
        return this.requires(Ingredient.of(HolderSet.emptyNamed(BuiltInRegistries.ITEM, tagIn)));
    }

    public ConditionalShapelessRecipeBuilder requires(TagKey<Item> tagIn, int countIn) {
        return this.requires(Ingredient.of(HolderSet.emptyNamed(BuiltInRegistries.ITEM, tagIn)), countIn);
    }

    public ConditionalShapelessRecipeBuilder requires(ItemLike itemIn) {
        return this.requires(Ingredient.of(itemIn));
    }

    public ConditionalShapelessRecipeBuilder requires(ItemLike itemIn, int countIn) {
        return this.requires(Ingredient.of(itemIn), countIn);
    }

    public ConditionalShapelessRecipeBuilder requires(Ingredient ingredientIn) {
        this.ingredients.add(ingredientIn);
        return this;
    }

    public ConditionalShapelessRecipeBuilder requires(Ingredient ingredientIn, int countIn) {
        for (int i = 0; i < countIn; i++)
            this.ingredients.add(ingredientIn);
        return this;
    }

    public ConditionalShapelessRecipeBuilder unlockedBy(String name, Criterion<?> criterionIn) {
        this.criteria.put(name, criterionIn);
        return this;
    }

    public ConditionalShapelessRecipeBuilder group(String groupIn) {
        this.group = groupIn;
        return this;
    }

    public ConditionalShapelessRecipeBuilder condition(ICondition conditionIn) {
        this.conditions.add(conditionIn);
        return this;
    }

    public void save(RecipeOutput output) {
        this.save(output, BuiltInRegistries.ITEM.getKey(this.result.item().value()));
    }

    public void save(RecipeOutput output, String save) {
        Identifier resultLoc = BuiltInRegistries.ITEM.getKey(this.result.item().value());
        Identifier saveLoc = Identifier.parse(save);
        if (saveLoc.equals(resultLoc))
            throw new IllegalStateException("Shapeless recipe " + save + " save argument is redundant as it's the same as the item id!");
        else
            this.save(output, saveLoc);
    }

    public void save(RecipeOutput output, Identifier id) {
        this.validate(id);
        RecipeOutput conditionedOutput = output;
        if (!this.conditions.isEmpty() && output instanceof IRecipeOutputExtension ext)
            conditionedOutput = ext.withConditions(this.conditions.toArray(ICondition[]::new));

        ResourceKey<Recipe<?>> recipeKey = ResourceKey.create(Registries.RECIPE, id);
        ShapelessRecipe recipe = new ShapelessRecipe(
                RecipeBuilder.createCraftingCommonInfo(true),
                RecipeBuilder.createCraftingBookInfo(this.category, this.group == null ? "" : this.group),
                this.result,
                this.ingredients
        );

        Identifier advancementId = id.withPrefix("recipes/" + this.category.getFolderName() + "/");
        var advancement = output.advancement();
        this.criteria.forEach(advancement::addCriterion);
        advancement.parent(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT)
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(recipeKey))
                .rewards(AdvancementRewards.Builder.recipe(recipeKey))
                .requirements(AdvancementRequirements.Strategy.OR);
        AdvancementHolder advancementHolder = advancement.build(advancementId);
        conditionedOutput.accept(recipeKey, recipe, advancementHolder);
    }

    private void validate(Identifier id) {
        if (this.criteria.isEmpty())
            throw new IllegalStateException("Impossible to obtain recipe " + id + "!");
    }
}
