---
title: Spatial Recipes
---


# Spatial Recipes

A spatial ingredient is a cuboid of block states. It's added to a recipe through `SpatialRecipeCapability.CAP`, and can be
an input, an output, or both.

=== "JavaScript"
    ```js title="compress_gate.js"
    ServerEvents.recipes(event => {
        const gate = SpatialIngredientBuilder.start()
            .slice('S S', 'S S', 'LLL')
            .slice('S S', 'SGS', 'LLL')
            .where('S', 'minecraft:stone_bricks')
            .where('G', 'minecraft:glowstone')
            .where('L', 'minecraft:oak_log[axis=x]')
            .build()

        event.recipes.spatialingredients.large_spatial_reactor('kubejs:compress_gate')
            .input(SpatialRecipeCapability.CAP, gate) // (1)
            .itemOutputs('minecraft:diamond')
            .duration(100)
            .EUt(GTValues.VA[GTValues.LV])
    })
    ```
=== "Java"
    ```java title="AddonRecipes.java"
    SpatialIngredient gate = SpatialIngredientBuilder.start()
            .slice("S S", "S S", "LLL")
            .slice("S S", "SGS", "LLL")
            .where('S', Blocks.STONE_BRICKS)
            .where('G', Blocks.GLOWSTONE)
            .where('L', Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X))
            .build();

    SpatialRecipeTypes.LARGE_SPATIAL_RECIPES.recipeBuilder(MyAddon.id("compress_gate"))
            .input(SpatialRecipeCapability.CAP, gate) // (1)
            .outputItems(Items.DIAMOND)
            .duration(100)
            .EUt(GTValues.VA[GTValues.LV])
            .save(provider);
    ```

1. Use `.output(...)` with the same arguments to place the blocks instead.


## Building an Ingredient

`SpatialIngredientBuilder` works like the pattern of a multiblock, but with directions in the world:

- Each `.slice(...)` is one block further south (+Z)
- The strings in a slice go from bottom to top (+Y)
- The characters in a string go from west to east (+X)

All slices must have the same size. Every character needs a `.where(...)`, except for the space, which is air.

`.where(...)` takes one exact block or block state. Tags and lists of blocks don't work. It can be:

| Value                                        | Result                         |
|----------------------------------------------|--------------------------------|
| `'minecraft:oak_log'`                        | The default state of the block |
| `'minecraft:oak_log[axis=x]'`                | A specific block state         |
| `Blocks.OAK_LOG`                             | The default state of the block |
| `Blocks.OAK_LOG.defaultBlockState()`         | A `BlockState`                 |

!!! warning "Block states must match exactly"

    Leaves change their `distance` near logs, and fences, stairs and walls change when they connect to other blocks. Look
    at the block in the F3 screen to see its state.

In Java, `SpatialIngredient.filled(size, state)` makes a cuboid of a single block state.


## Copying Blocks From the World

The Spatial Structure Writer writes the code for you:

1. Place it in front of your structure, and set its offset and size like those of a spatial hatch
2. Press **Java** or **JavaScript** to print the code in chat
3. Click the message to copy the code


## Things to Keep in Mind

- Inputs can face north, east, south or west and can be mirrored, and their block states turn with them. They can't be
  upside down. If a structure isn't square, the size of the hatch has to be turned too: a 3x2x5 pattern also matches as
  5x2x3
- Two recipes with inputs that are rotated or mirrored versions of each other match the same structure
- Outputs are always placed in the direction of the pattern
- Inputs match exact block states apart from being rotated or mirrored, and air in the pattern must be air in the world
- In outputs, air is skipped, so whatever is there stays in place
- Block entity data isn't checked or placed
- Each hatch handles one spatial ingredient per recipe run
- The tier of a hatch limits its size: up to 1 block per axis for ULV and LV, 2 for MV, 3 for HV, and so on
