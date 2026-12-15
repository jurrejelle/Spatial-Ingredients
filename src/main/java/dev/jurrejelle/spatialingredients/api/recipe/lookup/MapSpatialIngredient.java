package dev.jurrejelle.spatialingredients.api.recipe.lookup;

import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;

import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.AbstractMapIngredient;

import java.util.Collections;
import java.util.List;

/** Equal to the same ingredient in any orientation, see {@link SpatialIngredient#getOrientations}. */
public class MapSpatialIngredient extends AbstractMapIngredient {

    public final SpatialIngredient ingredient;

    public MapSpatialIngredient(SpatialIngredient ingredient) {
        this.ingredient = ingredient;
    }

    @Override
    protected int hash() {
        // has to be the same for every orientation
        return MapSpatialIngredient.class.hashCode() * 31 + ingredient.getBlockCounts().hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof MapSpatialIngredient other)) return false;
        return other.ingredient.getOrientations().contains(this.ingredient);
    }

    @Override
    public String toString() {
        return "MapSpatialIngredient{" + "block=" + ingredient + '}';
    }

    public static List<AbstractMapIngredient> convertToMapIngredient(SpatialIngredient ingredient) {
        return Collections.singletonList(new MapSpatialIngredient(ingredient));
    }
}
