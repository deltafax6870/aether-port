package com.aetherteam.aether.recipe.recipes.item;

import com.aetherteam.aether.recipe.book.AetherBookCategory;
import com.aetherteam.aether.recipe.book.AetherRecipeBookCategories;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;

public abstract class AbstractAetherCookingRecipe extends AbstractCookingRecipe {
    private final AetherBookCategory category;

    public AbstractAetherCookingRecipe(Recipe.CommonInfo commonInfo, CookingBookInfo bookInfo, AetherBookCategory category, Ingredient ingredient, ItemStackTemplate result, float experience, int cookingTime) {
        super(commonInfo, bookInfo, ingredient, result, experience, cookingTime);
        this.category = category;
    }

    public AbstractAetherCookingRecipe(String group, AetherBookCategory category, Ingredient ingredient, ItemStackTemplate result, float experience, int cookingTime) {
        this(new Recipe.CommonInfo(true), new CookingBookInfo(CookingBookCategory.MISC, group), category, ingredient, result, experience, cookingTime);
    }

    @Override
    public ItemStackTemplate result() {
        return super.result();
    }

    public AetherBookCategory aetherCategory() {
        return this.category;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        if (this.category == null) {
            return AetherRecipeBookCategories.ENCHANTING_MISC.get();
        }
        return switch (this.category) {
            case ENCHANTING_FOOD -> AetherRecipeBookCategories.ENCHANTING_FOOD.get();
            case ENCHANTING_BLOCKS -> AetherRecipeBookCategories.ENCHANTING_BLOCKS.get();
            case ENCHANTING_MISC -> AetherRecipeBookCategories.ENCHANTING_MISC.get();
            case ENCHANTING_REPAIR -> AetherRecipeBookCategories.ENCHANTING_REPAIR.get();
            case FREEZABLE_BLOCKS -> AetherRecipeBookCategories.FREEZABLE_BLOCKS.get();
            case FREEZABLE_MISC -> AetherRecipeBookCategories.FREEZABLE_MISC.get();
            default -> AetherRecipeBookCategories.ENCHANTING_MISC.get();
        };
    }
}
