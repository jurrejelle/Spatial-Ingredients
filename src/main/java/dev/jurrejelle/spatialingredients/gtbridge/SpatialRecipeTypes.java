package dev.jurrejelle.spatialingredients.gtbridge;

import dev.jurrejelle.spatialingredients.SpatialIngredients;
import dev.jurrejelle.spatialingredients.api.capability.recipe.SpatialRecipeCapability;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.MULTIBLOCK;

public class SpatialRecipeTypes {

    public static final GTRecipeType LARGE_SPATIAL_RECIPES = GTRecipeTypes
            .register(SpatialIngredients.id("large_spatial_reactor"), MULTIBLOCK)
            .setMaxIOSize(3, 3, 5, 4)
            // TODO: change this?
            .setMaxSize(IO.IN, SpatialRecipeCapability.CAP, 4)
            .setMaxSize(IO.OUT, SpatialRecipeCapability.CAP, 4)
            .setEUIO(IO.IN);

    public static void init() {}
}
