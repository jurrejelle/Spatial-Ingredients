package dev.jurrejelle.spatialingredients.integration.kjs;

import dev.jurrejelle.spatialingredients.api.capability.recipe.SpatialRecipeCapability;
import dev.jurrejelle.spatialingredients.api.machine.part.SpatialPartAbility;
import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;

import com.gregtechceu.gtceu.api.addon.events.KJSRecipeKeyEvent;
import com.gregtechceu.gtceu.integration.kjs.recipe.components.ContentJS;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.JsonOps;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.RecipeExceptionJS;
import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.script.BindingsEvent;

public class SpatialKubeJSPlugin extends KubeJSPlugin {

    public static final RecipeComponent<SpatialIngredient> SPATIAL = new RecipeComponent<>() {

        @Override
        public String componentType() {
            return "spatial_ingredient";
        }

        @Override
        public Class<?> componentClass() {
            return SpatialIngredient.class;
        }

        @Override
        public JsonElement write(RecipeJS recipe, SpatialIngredient value) {
            return SpatialIngredient.CODEC.encodeStart(JsonOps.INSTANCE, value).getOrThrow(false, error -> {
                throw new RecipeExceptionJS("Failed to encode spatial ingredient: " + error);
            });
        }

        @Override
        public SpatialIngredient read(RecipeJS recipe, Object from) {
            if (from instanceof SpatialIngredient ingredient) return ingredient;
            if (from instanceof JsonObject json) {
                return SpatialIngredient.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(false, error -> {
                    throw new RecipeExceptionJS("Failed to read spatial ingredient: " + error);
                });
            }
            throw new RecipeExceptionJS("Expected a spatial ingredient, but got " + from);
        }

        @Override
        public String toString() {
            return componentType();
        }
    };

    @Override
    public void registerBindings(BindingsEvent event) {
        event.add("SpatialIngredientBuilder", SpatialIngredientBuilderJS.class);
        event.add("SpatialRecipeCapability", SpatialRecipeCapability.class);
        event.add("SpatialPartAbility", SpatialPartAbility.class);
    }

    public static void registerRecipeKeys(KJSRecipeKeyEvent event) {
        event.registerKey(SpatialRecipeCapability.CAP, Pair.of(
                new ContentJS<>(SPATIAL, SpatialRecipeCapability.CAP, false),
                new ContentJS<>(SPATIAL, SpatialRecipeCapability.CAP, true)));
    }
}
