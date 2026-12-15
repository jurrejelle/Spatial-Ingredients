package dev.jurrejelle.spatialingredients.api.recipe.ingredient;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import it.unimi.dsi.fastutil.chars.Char2ObjectMap;
import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Builds a {@link SpatialIngredient} from text, like a multiblock pattern but in world axes: each slice is one block
 * further south (+Z), the strings in a slice go up (+Y), and the characters in a string go east (+X).
 * A space is air.
 */
public class SpatialIngredientBuilder {

    private final List<String[]> slices = new ArrayList<>();
    private final Char2ObjectMap<BlockState> symbols = new Char2ObjectOpenHashMap<>();

    private SpatialIngredientBuilder() {
        where(' ', Blocks.AIR);
    }

    public static SpatialIngredientBuilder start() {
        return new SpatialIngredientBuilder();
    }

    public SpatialIngredientBuilder slice(String... slice) {
        if (slice.length == 0 || slice[0].isEmpty()) {
            throw new IllegalArgumentException("Empty slice");
        }
        String[] first = slices.isEmpty() ? slice : slices.get(0);
        if (slice.length != first.length) {
            throw new IllegalArgumentException(
                    "Expected a slice with a height of " + first.length + ", but got " + slice.length);
        }
        for (String row : slice) {
            if (row.length() != first[0].length()) {
                throw new IllegalArgumentException("Expected rows with a width of " + first[0].length() +
                        ", but \"" + row + "\" has " + row.length());
            }
        }
        slices.add(slice.clone());
        return this;
    }

    /** Uses the default state of the block. */
    public SpatialIngredientBuilder where(char symbol, Block block) {
        return where(symbol, block.defaultBlockState());
    }

    public SpatialIngredientBuilder where(char symbol, BlockState state) {
        symbols.put(symbol, Objects.requireNonNull(state));
        return this;
    }

    /** Takes a block state like in commands, for example {@code minecraft:oak_log[axis=x]}. */
    public SpatialIngredientBuilder where(char symbol, String state) {
        try {
            return where(symbol,
                    BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), state, false).blockState());
        } catch (CommandSyntaxException e) {
            throw new IllegalArgumentException("Invalid block \"" + state + "\": " + e.getMessage());
        }
    }

    public SpatialIngredient build() {
        if (slices.isEmpty()) throw new IllegalStateException("The pattern has no slices");

        String[] first = slices.get(0);
        BlockState[][][] blocks = new BlockState[first[0].length()][first.length][slices.size()];
        for (int z = 0; z < slices.size(); z++) {
            for (int y = 0; y < first.length; y++) {
                for (int x = 0; x < first[0].length(); x++) {
                    char symbol = slices.get(z)[y].charAt(x);
                    BlockState state = symbols.get(symbol);
                    if (state == null) throw new IllegalStateException("No block given for '" + symbol + "'");
                    blocks[x][y][z] = state;
                }
            }
        }
        return new SpatialIngredient(blocks);
    }
}
