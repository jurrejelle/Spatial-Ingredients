package dev.jurrejelle.spatialingredients.api.recipe.ingredient;

import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * Writes the {@link SpatialIngredientBuilder} code that makes a given {@link SpatialIngredient}.
 */
public class SpatialCodeWriter {

    private static final String SYMBOLS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int MAX_LINE_LENGTH = 100;

    public static String toJava(SpatialIngredient ingredient) {
        return "SpatialIngredient ingredient = " + write(ingredient, '"', "        ", SpatialCodeWriter::javaState) +
                ";";
    }

    public static String toJavaScript(SpatialIngredient ingredient) {
        return "const ingredient = " + write(ingredient, '\'', "    ", state -> "'" + stateString(state) + "'");
    }

    private static String write(SpatialIngredient ingredient, char quote, String indent,
                                Function<BlockState, String> stateWriter) {
        Map<BlockState, Character> symbols = chooseSymbols(ingredient);
        StringBuilder code = new StringBuilder("SpatialIngredientBuilder.start()");
        Vec3i size = ingredient.getSize();
        for (int z = 0; z < size.getZ(); z++) {
            List<String> rows = new ArrayList<>();
            for (int y = 0; y < size.getY(); y++) {
                StringBuilder row = new StringBuilder().append(quote);
                for (int x = 0; x < size.getX(); x++) {
                    row.append(symbols.get(ingredient.get(x, y, z)));
                }
                rows.add(row.append(quote).toString());
            }
            String separator = rows.size() * (rows.get(0).length() + 2) > MAX_LINE_LENGTH ?
                    ",\n" + indent + indent : ", ";
            code.append('\n').append(indent).append(".slice(").append(String.join(separator, rows)).append(')');
        }
        symbols.forEach((state, symbol) -> {
            if (symbol == ' ') return;
            code.append('\n').append(indent).append(".where('").append(symbol).append("', ")
                    .append(stateWriter.apply(state)).append(')');
        });
        return code.append('\n').append(indent).append(".build()").toString();
    }

    /** Uses a letter from the block's name if there is one left. */
    private static Map<BlockState, Character> chooseSymbols(SpatialIngredient ingredient) {
        Map<BlockState, Character> symbols = new LinkedHashMap<>();
        symbols.put(Blocks.AIR.defaultBlockState(), ' ');
        Set<Character> used = new HashSet<>();
        Vec3i size = ingredient.getSize();
        for (int z = 0; z < size.getZ(); z++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int x = 0; x < size.getX(); x++) {
                    symbols.computeIfAbsent(ingredient.get(x, y, z), state -> chooseSymbol(state, used));
                }
            }
        }
        return symbols;
    }

    private static char chooseSymbol(BlockState state, Set<Character> used) {
        String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().toUpperCase(Locale.ROOT);
        for (char symbol : (name + SYMBOLS).toCharArray()) {
            if (SYMBOLS.indexOf(symbol) >= 0 && used.add(symbol)) return symbol;
        }
        // out of normal characters, continue with Chinese ones since there are thousands of those
        char symbol = '一';
        while (!used.add(symbol)) symbol++;
        return symbol;
    }

    private static String javaState(BlockState state) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (id.getNamespace().equals("minecraft") && state == state.getBlock().defaultBlockState()) {
            return "Blocks." + id.getPath().toUpperCase(Locale.ROOT);
        }
        return "\"" + stateString(state) + "\"";
    }

    /** The state like in commands, without the properties that have their default value. */
    private static String stateString(BlockState state) {
        BlockState defaultState = state.getBlock().defaultBlockState();
        List<String> properties = new ArrayList<>();
        for (Property<?> property : state.getProperties()) {
            if (!state.getValue(property).equals(defaultState.getValue(property))) {
                properties.add(property.getName() + "=" + valueName(state, property));
            }
        }
        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        return properties.isEmpty() ? id : id + "[" + String.join(",", properties) + "]";
    }

    private static <T extends Comparable<T>> String valueName(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }
}
