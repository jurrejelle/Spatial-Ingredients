package dev.jurrejelle.spatialingredients.integration.kjs;

import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;
import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredientBuilder;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

/**
 * {@link SpatialIngredientBuilder} for scripts. Rhino can't choose between overloads when given a string, so this has a
 * single {@code where} that also accepts strings like {@code minecraft:oak_log[axis=x]}.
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
        builder.where(symbol, parseState(block));
        return this;
    }

    public SpatialIngredient build() {
        return builder.build();
    }

    private static BlockState parseState(Object from) {
        if (from instanceof BlockState state) return state;
        if (from instanceof Block block) return block.defaultBlockState();
        if (from instanceof CharSequence) {
            try {
                return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), from.toString(), false)
                        .blockState();
            } catch (CommandSyntaxException e) {
                throw new IllegalArgumentException("Invalid block \"" + from + "\": " + e.getMessage());
            }
        }
        throw new IllegalArgumentException("Expected a block or block state, but got " + from);
    }
}
