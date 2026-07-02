package net.byAqua3.avaritia.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.byAqua3.avaritia.inventory.ContainerExtremeCrafting;
import net.byAqua3.avaritia.loader.AvaritiaRecipes;
import net.byAqua3.avaritia.recipe.RecipeCollector;
import net.byAqua3.avaritia.recipe.RecipeCompressor;
import net.byAqua3.avaritia.recipe.RecipeExtremeCrafting;
import net.byAqua3.avaritia.recipe.RecipeExtremeShaped;
import net.byAqua3.avaritia.recipe.RecipeExtremeShapeless;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;

public class RecipeUtils {
    public static List<RecipeHolder<RecipeExtremeCrafting>> getExtremeCraftingRecipes(RecipeManager recipeManager) {
        List<RecipeHolder<RecipeExtremeCrafting>> recipes = new ArrayList<>(recipeManager.getAllRecipesFor(AvaritiaRecipes.EXTREME_CRAFTING.get()));
        recipes.sort(AvaritiaComparator.INSTANCE);
        return recipes;
    }

    public static List<RecipeHolder<RecipeExtremeCrafting>> getExtremeCraftingRecipes(Level level) {
        return getExtremeCraftingRecipes(level.getRecipeManager());
    }
    public static List<RecipeHolder<RecipeCompressor>> getCompressorRecipes(RecipeManager recipeManager) {
        List<RecipeHolder<RecipeCompressor>> recipes = new ArrayList<>(recipeManager.getAllRecipesFor(AvaritiaRecipes.COMPRESSOR.get()));
        recipes.sort(AvaritiaComparator.INSTANCE);
        return recipes;
    }

    public static List<RecipeHolder<RecipeCompressor>> getCompressorRecipes(Level level) {
        return getCompressorRecipes(level.getRecipeManager());
    }



    public static RecipeHolder<RecipeCompressor> getCompressorRecipe(Level level, ItemStack input) {
        SimpleContainer matrix = new SimpleContainer(1);
        matrix.addItem(input);
        ContainerExtremeCrafting crafting = new ContainerExtremeCrafting(null, 1, 1, matrix);

        return level.getRecipeManager().getRecipeFor(AvaritiaRecipes.COMPRESSOR.get(), crafting.asCraftInput(),level).orElse(null);
    }


    public static RecipeHolder<RecipeCompressor> getCompressorRecipeFromResult(RecipeManager recipeManager, ItemStack result) {
        return recipeManager.getAllRecipesFor(AvaritiaRecipes.COMPRESSOR.get())
                .stream().filter(x -> ItemStack.isSameItemSameComponents(x.value().getResultItem(RegistryAccess.EMPTY), result))
                .findFirst().orElse(null);
    }

    public static RecipeHolder<RecipeCompressor> getCompressorRecipeFromResult(Level level, ItemStack result) {
        return getCompressorRecipeFromResult(level.getRecipeManager(), result);
    }

    public static RecipeCompressor getCompressorRecipeFromResult(List<RecipeHolder<?>> recipes, ItemStack result, DataComponentType<?> dataComponentType) {
        for (RecipeHolder<?> recipeHolder : recipes) {
            Recipe<?> recipe = recipeHolder.value();
            if (recipe instanceof RecipeCompressor) {
                RecipeCompressor recipeCompressor = (RecipeCompressor) recipe;
                ItemStack itemStack = recipeCompressor.getResultItem(RegistryAccess.EMPTY);
                if (ItemStack.isSameItem(itemStack, result) && itemStack.has(dataComponentType) && result.has(dataComponentType) && itemStack.get(dataComponentType).equals(result.get(dataComponentType))) {
                    return recipeCompressor;
                }
            }
        }
        return null;
    }

    public static RecipeCompressor getCompressorRecipeFromResult(RecipeManager recipeManager, ItemStack result, DataComponentType<?> dataComponentType) {
        return getCompressorRecipeFromResult(new ArrayList<>(recipeManager.getRecipes()), result, dataComponentType);
    }

    public static RecipeCompressor getCompressorRecipeFromResult(Level level, ItemStack result, DataComponentType<?> dataComponentType) {
        return getCompressorRecipeFromResult(level.getRecipeManager(), result, dataComponentType);
    }

    public static List<RecipeCollector> getCollectorRecipes() {
        List<RecipeCollector> recipeList = new ArrayList<>();
        recipeList.add(new RecipeCollector());
        return recipeList;
    }

    public static ResourceLocation getRecipeId(List<RecipeHolder<?>> recipes, Recipe<?> recipe) {
        for (RecipeHolder<?> recipeHolder : recipes) {
            if (recipe.equals(recipeHolder.value())) {
                return recipeHolder.id();
            }
        }
        return null;
    }

    public static ResourceLocation getRecipeId(RecipeManager recipeManager, Recipe<?> recipe) {
        return getRecipeId(new ArrayList<>(recipeManager.getRecipes()), recipe);
    }

    public static ResourceLocation getRecipeId(Level level, Recipe<?> recipe) {
        return getRecipeId(level.getRecipeManager(), recipe);
    }

    private static class AvaritiaComparator implements Comparator<RecipeHolder<?>> {
        public static AvaritiaComparator INSTANCE = new AvaritiaComparator();
        @Override
        public int compare(RecipeHolder<?> recipe1, RecipeHolder<?> recipe2) {
            int itemId1 = BuiltInRegistries.ITEM.getId(recipe1.value().getResultItem(RegistryAccess.EMPTY).getItem());
            int itemId2 = BuiltInRegistries.ITEM.getId(recipe2.value().getResultItem(RegistryAccess.EMPTY).getItem());
            return Integer.compare(itemId1, itemId2);
        }
    }
}
