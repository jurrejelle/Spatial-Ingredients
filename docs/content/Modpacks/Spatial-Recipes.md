---
title: Spatial Recipes
---


# Spatial Recipes

A spatial ingredient is a cuboid of block states. It's added to a recipe through `SpatialRecipeCapability.CAP`, and can be
an input, an output, or both.

```java title="AddonRecipes.java"
SpatialRecipeTypes.LARGE_SPATIAL_RECIPES.recipeBuilder(MyAddon.id("compress_cobblestone"))
        .input(SpatialRecipeCapability.CAP,
                SpatialIngredient.filled(new Vec3i(2, 2, 2), Blocks.COBBLESTONE.defaultBlockState())) // (1)
        .outputItems(Items.DIAMOND)
        .duration(100)
        .EUt(GTValues.VA[GTValues.LV])
        .save(provider);
```

1. Use `.output(...)` with the same arguments to place the blocks instead.


## Creating an Ingredient

| Code                                  | Result                                       |
|---------------------------------------|----------------------------------------------|
| `new SpatialIngredient(state)`        | A single block                               |
| `SpatialIngredient.filled(size, state)` | A cuboid filled with one block state       |
| `new SpatialIngredient(blocks)`       | A `BlockState[][][]`, indexed as `[x][y][z]` |

The array must be rectangular and at least 1x1x1. `null` counts as air.

??? example "A log on top of two stone blocks"

    ```java
    BlockState stone = Blocks.STONE.defaultBlockState();
    BlockState log = Blocks.OAK_LOG.defaultBlockState();

    SpatialIngredient pillar = new SpatialIngredient(new BlockState[][][] {
            { // x = 0
                    { stone }, // y = 0
                    { stone }, // y = 1
                    { log }    // y = 2
            }
    });
    ```


## Things to Keep in Mind

- The pattern uses world axes and doesn't rotate with the hatch or the multiblock
- Inputs match exact block states, and air in the pattern must be air in the world
- In outputs, air is skipped, so whatever is there stays in place
- Block entity data isn't checked or placed
- Each hatch handles one spatial ingredient per recipe run
- The tier of a hatch limits its size: up to 1 block per axis for ULV and LV, 2 for MV, 3 for HV, and so on
