package dev.jurrejelle.spatialingredients.common.machine.misc;

import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialCodeWriter;
import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;
import dev.jurrejelle.spatialingredients.common.machine.multiblock.part.SpatialHatchPartMachine;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;

import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.world.entity.player.Player;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.layout.Flow;

import java.util.function.Function;

/**
 * Has a working area like a spatial hatch, and prints the code for an ingredient with the blocks in it.
 */
public class SpatialStructureWriterMachine extends SpatialHatchPartMachine {

    public SpatialStructureWriterMachine(BlockEntityCreationInfo info) {
        super(info, GTValues.MAX, IO.NONE);
        getSpatialHatch().setAreaSize(new Vec3i(3, 3, 3));
    }

    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        return super.getPanelBuilder(data, syncManager, settings).addDefaultConfigurators(false);
    }

    @Override
    protected Flow buildAreaUI(PosGuiData guiData, PanelSyncManager syncManager) {
        return super.buildAreaUI(guiData, syncManager)
                .child(Flow.row()
                        .widthRel(1f)
                        .coverChildrenHeight()
                        .child(printButton("Java", guiData.getPlayer(), SpatialCodeWriter::toJava))
                        .child(printButton("JavaScript", guiData.getPlayer(), SpatialCodeWriter::toJavaScript)));
    }

    private ButtonWidget<?> printButton(String language, Player player, Function<SpatialIngredient, String> writer) {
        return new ButtonWidget<>()
                .widthRel(0.5f)
                .height(18)
                .overlay(Text.str(language))
                .tooltip(tooltip -> tooltip
                        .addLine(Text.lang("spatialingredients.gui.structure_writer.print", language)))
                .onMousePressed((context, button) -> {
                    printCode(player, language, writer.apply(getSpatialHatch().readWorkingArea()));
                    return true;
                });
    }

    private static void printCode(Player player, String language, String code) {
        player.displayClientMessage(Component.translatable("spatialingredients.gui.structure_writer.code", language)
                .append("\n" + code)
                .withStyle(style -> style
                        .withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, code))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                                Component.translatable("chat.copy.click")))),
                false);
    }
}
