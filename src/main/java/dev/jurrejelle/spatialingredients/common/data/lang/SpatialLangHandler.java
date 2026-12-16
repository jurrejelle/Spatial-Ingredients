package dev.jurrejelle.spatialingredients.common.data.lang;

import com.tterrag.registrate.providers.RegistrateLangProvider;

public class SpatialLangHandler {

    public static void init(RegistrateLangProvider provider) {
        provider.add("spatialingredients.gui.spatial_hatch", "Spatial Hatch");
        provider.add("spatialingredients.gui.spatial_hatch.offset", "Offset:");
        provider.add("spatialingredients.gui.spatial_hatch.size", "Size:");
        provider.add("spatialingredients.gui.spatial_hatch.show_area.enabled", "Showing area in world");
        provider.add("spatialingredients.gui.spatial_hatch.show_area.disabled", "Not showing area in world");
        provider.add("spatialingredients.gui.recipe.spatial_input", "Required blocks (%sx%sx%s)");
        provider.add("spatialingredients.gui.recipe.spatial_output", "Produced blocks (%sx%sx%s)");
        provider.add("spatialingredients.gui.recipe.any_orientation", "Can be rotated and mirrored");
        provider.add("spatialingredients.gui.recipe.show_blocks", "Click to show");
        provider.add("spatialingredients.gui.recipe.allows_overlap", "Allows spatial overlap");
        provider.add("spatialingredients.gui.structure_writer.print", "Print the %s code for these blocks");
        provider.add("spatialingredients.gui.structure_writer.code", "%s code (click to copy):");
        provider.add("spatialingredients.machine.structure_writer.tooltip",
                "Writes the code for a spatial ingredient from blocks in the world");
        provider.add("spatialingredients.machine.spatial_hatch.in.tooltip", """
                Allows machines to consume in-world structures.
                Max structure size: %sx%sx%s
                Max structure offset: %s""");
        provider.add("spatialingredients.machine.spatial_hatch.out.tooltip", """
                Allows machines to output structures.
                Max structure size: %sx%sx%s
                Max structure offset: %s""");
        provider.add("recipe_capability.spatialingredients.spatial", "Spatial");
    }
}
