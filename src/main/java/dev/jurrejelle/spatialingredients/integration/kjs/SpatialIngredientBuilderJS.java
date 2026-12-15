package dev.jurrejelle.spatialingredients.integration.kjs;

import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;
import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredientBuilder;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * {@link SpatialIngredientBuilder} for scripts. Rhino can't choose between overloads when given a string, so this has a
 * single {@code where} for everything.
 */
public class SpatialIngredientBuilderJS {

    private final SpatialIngredientBuilder builder = SpatialIngredientBuilder.start();

    private SpatialIngredientBuilderJS() {}

    public static SpatialIngredientBuilderJS start() {
        return new SpatialIngredientBuilderJS();
    }

    public SpatialIngredientBuilderJS slice(String... slice) {
        builder.slice(slice);
        return this;
    }

    public SpatialIngredientBuilderJS where(char symbol, Object block) {
        if (block instanceof BlockState state) {
            builder.where(symbol, state);
        } else if (block instanceof Block b) {
            builder.where(symbol, b);
        } else if (block instanceof CharSequence) {
            builder.where(symbol, block.toString());
        } else {
            throw new IllegalArgumentException("Expected a block or block state, but got " + block);
        }
        return this;
    }

    public SpatialIngredient build() {
        return builder.build();
    }
}
