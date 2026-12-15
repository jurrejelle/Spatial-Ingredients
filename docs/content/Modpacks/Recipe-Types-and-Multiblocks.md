---
title: Recipe Types and Multiblocks
---


# Recipe Types and Multiblocks

To use spatial ingredients in your own multiblock, its recipe type must allow them and its structure must accept spatial
hatches.


## Recipe Type

```java title="AddonRecipeTypes.java"
public static final GTRecipeType MY_RECIPES = GTRecipeTypes
        .register(MyAddon.id("my_recipes"), GTRecipeTypes.MULTIBLOCK)
        .setMaxIOSize(1, 1, 0, 0)
        .setMaxSize(IO.IN, SpatialRecipeCapability.CAP, 1) // (1)
        .setMaxSize(IO.OUT, SpatialRecipeCapability.CAP, 1)
        .setEUIO(IO.IN)
        .UI(SpatialRecipeUI::addSpatialSlots); // (2)
```

1. The number of spatial ingredients a recipe can have on this side.
2. Adds the buttons that show the blocks in the recipe viewer. Without this, the recipes work but don't show their spatial
   ingredients.

If you already customize the UI, call `SpatialRecipeUI.addSpatialSlots(builder)` inside your own `.UI(...)`. A second
`.UI(...)` call replaces the first.


## Multiblock

Allow spatial hatches in the pattern with `SpatialPartAbility.SPATIAL_HATCH`:

```java title="AddonMachines.java"
.where('X', Predicates.blocks(MY_CASING.get())
        .and(Predicates.autoAbilities(definition.getRecipeTypes()))
        .and(Predicates.abilities(SpatialPartAbility.SPATIAL_HATCH)))
```

This accepts both input and output hatches. Nothing else is needed: the hatches handle the recipe contents and start the
machine when a block in their area changes.
