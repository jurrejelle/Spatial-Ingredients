package dev.jurrejelle.spatialingredients.api.capability.recipe;

import dev.jurrejelle.spatialingredients.SpatialIngredients;
import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;
import dev.jurrejelle.spatialingredients.api.recipe.lookup.MapSpatialIngredient;

import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.AbstractMapIngredient;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;

public class SpatialRecipeCapability extends RecipeCapability<SpatialIngredient> {

    public final static SpatialRecipeCapability CAP = new SpatialRecipeCapability();

    protected SpatialRecipeCapability() {
        super(SpatialIngredients.id("spatial"), 0x5E2129FF, false, 5, SpatialIngredient.Serializer.INSTANCE);
    }

    @Override
    public SpatialIngredient copyInner(SpatialIngredient content) {
        return content.copy();
    }

    @Override
    public @Nullable List<AbstractMapIngredient> getDefaultMapIngredient(Object ingredient) {
        List<AbstractMapIngredient> ingredients = new ObjectArrayList<>(1);
        if (ingredient instanceof SpatialIngredient spatialIngredient)
            ingredients.add(new MapSpatialIngredient(spatialIngredient));
        return ingredients;
    }

    @Override
    public List<Object> compressIngredients(Collection<Object> ingredients) {
        // TODO: This doesn't make sense, max 1 hatch per machine
        return super.compressIngredients(ingredients);
    }

    /**
     * Not a lookup filter: a hatch can't list its contents up front, since what it holds depends on the size of the
     * recipe's ingredient (any cuboid that fits in its working area). Recipes are found through their other inputs,
     * and the spatial input is then checked by the handler.
     */
    @Override
    public boolean isRecipeSearchFilter() {
        return false;
    }

    // TODO: recipe viewer display
}
