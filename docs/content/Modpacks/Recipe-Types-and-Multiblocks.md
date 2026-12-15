---
title: Recipe Types and Multiblocks
---


# Recipe Types and Multiblocks

To use spatial ingredients in your own multiblock, its recipe type must allow them and its structure must accept spatial
hatches.


## Recipe Type

=== "JavaScript"
    ```js title="spatial_press.js"
    GTCEuStartupEvents.registry('gtceu:recipe_type', event => {
        event.create('spatialingredients:spatial_press')
            .category('multiblock')
            .setEUIO('in')
            .setMaxIOSize(1, 1, 0, 0)
            .setMaxSize('in', SpatialRecipeCapability.CAP, 1) // (1)
            .setMaxSize('out', SpatialRecipeCapability.CAP, 1)
    })
    ```
=== "Java"
    ```java title="AddonRecipeTypes.java"
    public static final GTRecipeType SPATIAL_PRESS_RECIPES = GTRecipeTypes
            .register(SpatialIngredients.id("spatial_press"), GTRecipeTypes.MULTIBLOCK)
            .setEUIO(IO.IN)
            .setMaxIOSize(1, 1, 0, 0)
            .setMaxSize(IO.IN, SpatialRecipeCapability.CAP, 1) // (1)
            .setMaxSize(IO.OUT, SpatialRecipeCapability.CAP, 1);
    ```

1. The number of spatial ingredients a recipe can have on this side.

The recipe viewer then shows a button for each spatial ingredient, which opens a view of its blocks.


## Multiblock

Allow spatial hatches in the pattern with `SpatialPartAbility.SPATIAL_HATCH`:

=== "JavaScript"
    ```js title="spatial_press.js"
    GTCEuStartupEvents.registry('gtceu:machine', event => {
        event.create('spatialingredients:spatial_press', 'multiblock')
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType('spatialingredients:spatial_press')
            .appearanceBlock(GTBlocks.CASING_STEEL_SOLID)
            .pattern(definition => MultiblockPatternBuilder.start()
                .slice('CCC', 'CCC', 'CCC')
                .slice('CCC', 'C C', 'CCC')
                .slice('CCC', 'CSC', 'CCC')
                .where('S', Predicates.controller(definition))
                .where('C', Predicates.blocks(GTBlocks.CASING_STEEL_SOLID.get())
                    .and(Predicates.autoAbilities(definition.getRecipeTypes()))
                    .and(Predicates.abilities(SpatialPartAbility.SPATIAL_HATCH)))
                .where(' ', Predicates.any())
                .build())
            .workableCasingModel('gtceu:block/casings/solid/machine_casing_solid_steel',
                'gtceu:block/multiblock/implosion_compressor')
    })
    ```
=== "Java"
    ```java title="AddonMachines.java"
    public static final MultiblockMachineDefinition SPATIAL_PRESS = REGISTRATE
            .multiblock("spatialingredients:spatial_press", WorkableElectricMultiblockMachine::new)
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(AddonRecipeTypes.SPATIAL_PRESS_RECIPES)
            .appearanceBlock(GTBlocks.CASING_STEEL_SOLID)
            .pattern(definition -> MultiblockPatternBuilder.start()
                    .slice("CCC", "CCC", "CCC")
                    .slice("CCC", "C C", "CCC")
                    .slice("CCC", "CSC", "CCC")
                    .where('S', Predicates.controller(definition))
                    .where('C', Predicates.blocks(GTBlocks.CASING_STEEL_SOLID.get())
                            .and(Predicates.autoAbilities(definition.getRecipeTypes()))
                            .and(Predicates.abilities(SpatialPartAbility.SPATIAL_HATCH)))
                    .where(' ', Predicates.any())
                    .build())
            .workableCasingModel(GTCEu.id("block/casings/solid/machine_casing_solid_steel"),
                    GTCEu.id("block/multiblock/implosion_compressor"))
            .register();
    ```

This accepts both input and output hatches. Nothing else is needed: the hatches handle the recipe contents and start the
machine when a block in their area changes.
