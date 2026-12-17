package dev.jurrejelle.spatialingredients.gtbridge;

import dev.jurrejelle.spatialingredients.SpatialIngredients;
import dev.jurrejelle.spatialingredients.api.capability.recipe.SpatialRecipeCapability;
import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;
import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredientBuilder;

import com.gregtechceu.gtceu.api.GTValues;

import net.minecraft.core.Vec3i;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Consumer;

import static dev.jurrejelle.spatialingredients.gtbridge.SpatialRecipeTypes.LARGE_SPATIAL_RECIPES;

public class SpatialRecipes {

    public static void init(Consumer<FinishedRecipe> provider) {
        LARGE_SPATIAL_RECIPES.recipeBuilder(
                SpatialIngredients.id("test"))
                .inputItems(Items.STONE)
                .input(SpatialRecipeCapability.CAP, new SpatialIngredient(Blocks.DIRT.defaultBlockState()))
                .outputItems(Items.COBBLESTONE)
                .duration(100)
                .EUt(GTValues.VA[GTValues.LV])
                .save(provider);

        LARGE_SPATIAL_RECIPES.recipeBuilder(
                SpatialIngredients.id("test_cube"))
                .inputItems(Items.STONE)
                .input(SpatialRecipeCapability.CAP,
                        SpatialIngredient.filled(new Vec3i(2, 2, 2), Blocks.OAK_PLANKS.defaultBlockState()))
                .outputItems(Items.DIAMOND)
                .duration(100)
                .EUt(GTValues.VA[GTValues.LV])
                .save(provider);

        LARGE_SPATIAL_RECIPES.recipeBuilder(
                SpatialIngredients.id("test_place"))
                .inputItems(Items.COBBLESTONE)
                .output(SpatialRecipeCapability.CAP,
                        SpatialIngredient.filled(new Vec3i(3, 1, 3), Blocks.STONE.defaultBlockState()))
                .duration(100)
                .EUt(GTValues.VA[GTValues.LV])
                .save(provider);
        LARGE_SPATIAL_RECIPES.recipeBuilder(
                SpatialIngredients.id("test_io"))
                .input(SpatialRecipeCapability.CAP,
                        SpatialIngredient.filled(new Vec3i(2, 2, 2), Blocks.COAL_BLOCK.defaultBlockState()))
                .output(SpatialRecipeCapability.CAP,
                        SpatialIngredient.filled(new Vec3i(2, 2, 2), Blocks.DIAMOND_BLOCK.defaultBlockState()))
                .duration(100)
                .EUt(GTValues.VA[GTValues.LV])
                .save(provider);
        LARGE_SPATIAL_RECIPES.recipeBuilder(
                SpatialIngredients.id("test_furnace"))
                .input(SpatialRecipeCapability.CAP,
                        SpatialIngredient.filled(new Vec3i(2, 2, 2), Blocks.COBBLESTONE.defaultBlockState()))
                .inputItems(Items.COAL)
                .output(SpatialRecipeCapability.CAP,
                        SpatialIngredient.filled(new Vec3i(2, 2, 2), Blocks.STONE.defaultBlockState()))
                .duration(100)
                .EUt(GTValues.VA[GTValues.LV])
                .save(provider);
        LARGE_SPATIAL_RECIPES.recipeBuilder(
                SpatialIngredients.id("test_overlapping_inputs"))
                .input(SpatialRecipeCapability.CAP,
                        SpatialIngredient.filled(new Vec3i(2, 2, 2), Blocks.STONE.defaultBlockState()),
                        SpatialIngredient.filled(new Vec3i(2, 2, 2), Blocks.STONE.defaultBlockState()))
                .outputItems(Items.DIAMOND)
                .duration(100)
                .EUt(GTValues.VA[GTValues.LV])
                .addData(SpatialIngredient.ALLOW_OVERLAP_TAG, true)
                .save(provider);
        LARGE_SPATIAL_RECIPES.recipeBuilder(
                SpatialIngredients.id("test_overlapping_inputs_fail"))
                .input(SpatialRecipeCapability.CAP,
                        SpatialIngredient.filled(new Vec3i(2, 2, 2), Blocks.IRON_BLOCK.defaultBlockState()),
                        SpatialIngredient.filled(new Vec3i(2, 2, 2), Blocks.IRON_BLOCK.defaultBlockState()))
                .outputItems(Items.DIAMOND)
                .duration(100)
                .EUt(GTValues.VA[GTValues.LV])
                .save(provider);
        LARGE_SPATIAL_RECIPES.recipeBuilder(
                SpatialIngredients.id("test_multiple_blocks"))
                .input(SpatialRecipeCapability.CAP, SpatialIngredientBuilder.start()
                        .slice("OS", "SC")
                        .slice("SO", "OC")
                        .where('O', Blocks.OAK_PLANKS)
                        .where('S', Blocks.STONE)
                        .where('C', Blocks.COAL_BLOCK)
                        .build())
                .outputItems(Items.DIAMOND)
                .duration(100)
                .EUt(GTValues.VA[GTValues.LV])
                .save(provider);
        SpatialIngredient reactor = SpatialIngredientBuilder.start()
                .slice("III", "IHI", "III")
                .slice("III", "LPI", "IVI")
                .slice("III", "ISI", "III")
                .where('I', "gtceu:inert_machine_casing")
                .where('H', "spatialingredients:hv_spatial_input_hatch")
                .where('L', "spatialingredients:large_spatial_reactor[facing=west]")
                .where('P', "gtceu:ptfe_pipe_casing")
                .where('V', "gtceu:hv_energy_input_hatch[facing=up]")
                .where('S', "spatialingredients:hv_spatial_output_hatch[facing=south]")
                .build();
        LARGE_SPATIAL_RECIPES.recipeBuilder(
                SpatialIngredients.id("reactor_lmao"))
                .input(SpatialRecipeCapability.CAP, reactor)
                .output(SpatialRecipeCapability.CAP, reactor)
                .duration(200)
                .EUt(0)
                .save(provider);
    }
}
