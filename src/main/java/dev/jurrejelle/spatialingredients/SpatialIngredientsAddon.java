package dev.jurrejelle.spatialingredients;

import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;
import dev.jurrejelle.spatialingredients.api.recipe.lookup.MapSpatialIngredient;
import dev.jurrejelle.spatialingredients.gtbridge.SpatialRecipes;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.MapIngredientTypeManager;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;

import net.minecraft.data.recipes.FinishedRecipe;

import java.util.function.Consumer;

@SuppressWarnings("unused")
@GTAddon
public class SpatialIngredientsAddon implements IGTAddon {

    @Override
    public GTRegistrate getRegistrate() {
        return SpatialIngredients.REGISTRATE;
    }

    @Override
    public void initializeAddon() {
        MapIngredientTypeManager.registerMapIngredient(SpatialIngredient.class,
                MapSpatialIngredient::convertToMapIngredient);
    }

    @Override
    public String addonModId() {
        return SpatialIngredients.MOD_ID;
    }

    @Override
    public void addRecipes(Consumer<FinishedRecipe> provider) {
        if (GTCEu.isDev()) {
            SpatialRecipes.init(provider);
        }
    }
}
