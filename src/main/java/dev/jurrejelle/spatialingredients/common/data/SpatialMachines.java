package dev.jurrejelle.spatialingredients.common.data;

import dev.jurrejelle.spatialingredients.api.machine.part.SpatialPartAbility;
import dev.jurrejelle.spatialingredients.client.renderer.machine.SpatialAreaRender;
import dev.jurrejelle.spatialingredients.client.renderer.machine.SpatialParticleRender;
import dev.jurrejelle.spatialingredients.common.machine.misc.SpatialStructureWriterMachine;
import dev.jurrejelle.spatialingredients.common.machine.multiblock.part.SpatialHatchPartMachine;
import dev.jurrejelle.spatialingredients.gtbridge.SpatialRecipeTypes;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.multiblock.pattern.MultiblockPatternBuilder;

import net.minecraft.network.chat.Component;

import static com.gregtechceu.gtceu.api.GTValues.MAX;
import static com.gregtechceu.gtceu.api.GTValues.VNF;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.blocks;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE;
import static com.gregtechceu.gtceu.common.data.GTBlocks.CASING_PTFE_INERT;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.BATCH_MODE;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.OC_PERFECT_SUBTICK;
import static com.gregtechceu.gtceu.common.data.machines.GTMachineUtils.ALL_TIERS;
import static com.gregtechceu.gtceu.common.data.machines.GTMachineUtils.registerTieredMachines;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.OVERLAY_ITEM_HATCH_INPUT;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.OVERLAY_ITEM_HATCH_OUTPUT;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createColorOverlayTieredHullMachineModel;
import static dev.jurrejelle.spatialingredients.SpatialIngredients.REGISTRATE;

public class SpatialMachines {

    public static final MachineDefinition[] SPATIAL_INPUT_HATCH = registerSpatialHatches("spatial_input_hatch",
            "Spatial Input Hatch", IO.IN, OVERLAY_ITEM_HATCH_INPUT, "overlay_pipe_in_emissive");

    public static final MachineDefinition[] SPATIAL_OUTPUT_HATCH = registerSpatialHatches("spatial_output_hatch",
            "Spatial Output Hatch", IO.OUT, OVERLAY_ITEM_HATCH_OUTPUT, "overlay_pipe_out_emissive");

    private static MachineDefinition[] registerSpatialHatches(String name, String displayName, IO io, String overlay,
                                                              String emissiveOverlay) {
        return registerTieredMachines(REGISTRATE, name,
                (info, tier) -> new SpatialHatchPartMachine(info, tier, io),
                (tier, builder) -> builder
                        .langValue(VNF[tier] + " " + displayName)
                        .rotationState(RotationState.ALL)
                        .modelProperty(GTMachineModelProperties.IS_FORMED, false)
                        .modelProperty(GTMachineModelProperties.IS_PAINTED, false)
                        .model(createColorOverlayTieredHullMachineModel(
                                GTCEu.id("block/overlay/machine/" + overlay),
                                GTCEu.id("block/overlay/machine/overlay_pipe"),
                                GTCEu.id("block/overlay/machine/" + emissiveOverlay))
                                .andThen(b -> b.addDynamicRenderer(SpatialAreaRender::new)
                                        .addDynamicRenderer(SpatialParticleRender::new)))
                        .hasBER(true)
                        .abilities(SpatialPartAbility.SPATIAL_HATCH)
                        .tooltips(io.support(IO.IN) ?
                                Component.translatable("spatialingredients.machine.spatial_hatch.in.tooltip",
                                        SpatialHatchPartMachine.getMaxSize(tier),
                                        SpatialHatchPartMachine.getMaxSize(tier),
                                        SpatialHatchPartMachine.getMaxSize(tier),
                                        SpatialHatchPartMachine.getMaxOffset(tier)) :
                                Component.translatable("spatialingredients.machine.spatial_hatch.out.tooltip",
                                        SpatialHatchPartMachine.getMaxSize(tier),
                                        SpatialHatchPartMachine.getMaxSize(tier),
                                        SpatialHatchPartMachine.getMaxSize(tier),
                                        SpatialHatchPartMachine.getMaxOffset(tier)))
                        .register(),
                ALL_TIERS);
    }

    public static final MultiblockMachineDefinition LARGE_SPATIAL_REACTOR = REGISTRATE
            .multiblock("large_spatial_reactor", WorkableElectricMultiblockMachine::new)
            .rotationState(RotationState.ALL)
            .recipeType(SpatialRecipeTypes.LARGE_SPATIAL_RECIPES)
            .recipeModifiers(OC_PERFECT_SUBTICK, BATCH_MODE)
            .appearanceBlock(CASING_PTFE_INERT)
            .pattern(definition -> {
                var casing = blocks(CASING_PTFE_INERT.get()).setMinGlobalLimited(10);
                var abilities = Predicates.autoAbilities(definition.getRecipeTypes())
                        .and(Predicates.autoAbilities(true, false, false))
                        .and(Predicates.abilities(SpatialPartAbility.SPATIAL_HATCH));
                return MultiblockPatternBuilder.start(FRONT, UP, LEFT)
                        .slice("XXX", "XXX", "XXX")
                        .slice("XXX", "XPX", "XXX")
                        .slice("XXX", "XSX", "XXX")
                        .where('S', Predicates.controller(definition))
                        .where('X', casing.and(abilities))
                        .where('P', blocks(CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                        .build();
            })
            .workableCasingModel(GTCEu.id("block/casings/solid/machine_casing_inert_ptfe"),
                    GTCEu.id("block/multiblock/large_chemical_reactor"))
            .register();

    public static final MachineDefinition SPATIAL_STRUCTURE_WRITER = REGISTRATE
            .machine("spatial_structure_writer", SpatialStructureWriterMachine::new)
            .langValue("Spatial Structure Writer")
            .rotationState(RotationState.ALL)
            .tier(MAX)
            .modelProperty(GTMachineModelProperties.IS_FORMED, false)
            .modelProperty(GTMachineModelProperties.IS_PAINTED, false)
            .model(createColorOverlayTieredHullMachineModel(GTCEu.id("block/overlay/machine/overlay_screen"), null,
                    null)
                    .andThen(b -> b.addDynamicRenderer(SpatialAreaRender::new)))
            .hasBER(true)
            .tooltips(Component.translatable("spatialingredients.machine.structure_writer.tooltip"))
            .register();

    public static void init() {}
}
