package dev.jurrejelle.spatialingredients.api.capability.recipe;

import dev.jurrejelle.spatialingredients.SpatialIngredients;
import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;
import dev.jurrejelle.spatialingredients.api.recipe.lookup.MapSpatialIngredient;

import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.AbstractMapIngredient;

import net.minecraft.world.item.ItemStack;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.jetbrains.annotations.Nullable;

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
    public boolean isRecipeSearchFilter() {
        return true;
    }

    @Override
    protected List<ItemStack> getRecipeViewerStacks(SpatialIngredient content) {
        return content.getBlockCounts().entrySet().stream()
                .map(e -> new ItemStack(e.getKey(), e.getValue()))
                .toList();
    }
}
