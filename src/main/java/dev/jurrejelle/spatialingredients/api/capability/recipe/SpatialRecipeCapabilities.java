package dev.jurrejelle.spatialingredients.api.capability.recipe;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;

import net.minecraft.resources.ResourceLocation;

public class SpatialRecipeCapabilities {

    public static final SpatialRecipeCapability SPATIAL = SpatialRecipeCapability.CAP;

    public static void init(GTCEuAPI.RegisterEvent<ResourceLocation, RecipeCapability<?>> event) {
        event.register(SPATIAL.id, SPATIAL);
        // Potentially update this to let KubeJS understand our inputs/outputs when adding to recipe
        // VALID_CAPS.put(SPATIAL, Pair.of(FLUID_IN, FLUID_OUT));
    }
}
