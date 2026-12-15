package dev.jurrejelle.spatialingredients.common.machine.multiblock.part;

import dev.jurrejelle.spatialingredients.api.machine.trait.NotifiableSpatialHandler;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.SchemaRenderer;
import brachy.modularui.drawable.schema.ArraySchema;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.DynamicSyncHandler;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.EmptyWidget;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.SchemaWidget;
import brachy.modularui.widgets.dynamic.DynamicWidget;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Getter;

import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import static com.gregtechceu.gtceu.api.machine.mui.MachineUIPanel.DEFAULT_CONTENT_HEIGHT;

public class SpatialHatchPartMachine extends TieredIOPartMachine implements IMuiMachine {

    @Getter
    private final NotifiableSpatialHandler spatialHatch;

    public SpatialHatchPartMachine(BlockEntityCreationInfo info, int tier, IO io) {
        super(info, tier, io);
        this.spatialHatch = new NotifiableSpatialHandler(io, getMaxSize(), getMaxOffset());
        attachPersistentTrait("spatial_handler", spatialHatch);
    }

    public int getMaxOffset() {
        return (int) Math.pow(2, getTier() / 2d);
    }

    public int getMaxSize() {
        return Math.max(1, getTier());
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        spatialHatch.scheduleUpdate();
    }

    // GUI
    @Override
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
                            UISettings settings) {
        var schemaWidgetSyncHandler = new DynamicSyncHandler().widgetProvider((psm, buf) -> {
            if (!psm.isClient()) {
                return new EmptyWidget();
            }
            return new SchemaWidget(new SpatialAreaRenderer(getLevel(), spatialHatch.getWorkingArea())).full();
        });
        schemaWidgetSyncHandler.notifyUpdate(buf -> {});
        mainWidget.child(Flow.column()
                .widthRel(1f)
                .coverChildrenHeight()
                .padding(5)
                .childPadding(2)
                .child(Text.lang("spatialingredients.gui.spatial_hatch.offset").asWidget())
                .child(vecInput("offset", syncManager, spatialHatch::getTargetOffset, spatialHatch::setTargetOffset,
                        () -> -spatialHatch.getMaxOffset(), spatialHatch::getMaxOffset, schemaWidgetSyncHandler))
                .child(Text.lang("spatialingredients.gui.spatial_hatch.size").asWidget())
                .child(vecInput("size", syncManager, spatialHatch::getAreaSize, spatialHatch::setAreaSize,
                        () -> 1, spatialHatch::getMaxSize, schemaWidgetSyncHandler))
                .child(new DynamicWidget<>().syncHandler(schemaWidgetSyncHandler)
                        .widthRel(1f)
                        .height(DEFAULT_CONTENT_HEIGHT)
                        .background(GuiTextures.DISPLAY)
                        .padding(2)));
    }

    private IWidget vecInput(String name, PanelSyncManager syncManager, Supplier<Vec3i> getter,
                             Consumer<Vec3i> setter, IntSupplier min, IntSupplier max,
                             DynamicSyncHandler schemaWidgetSyncHandler) {
        Flow row = Flow.row().widthRel(1f).coverChildrenHeight();
        for (Direction.Axis axis : Direction.Axis.values()) {
            IntSyncValue value = new IntSyncValue(
                    () -> getter.get().get(axis),
                    v -> setter.accept(with(getter.get(), axis, v))).allowC2S();
            syncManager.syncValue(name + "_" + axis.getName(), value);
            value.changeListener(() -> schemaWidgetSyncHandler.notifyUpdate(buf -> {}));
            row.child(GTMuiWidgets.createIntInputWithButtons(value, min, max).widthRel(1f / 3));
        }
        return row;
    }

    private static Vec3i with(Vec3i vec, Direction.Axis axis, int value) {
        return switch (axis) {
            case X -> new Vec3i(value, vec.getY(), vec.getZ());
            case Y -> new Vec3i(vec.getX(), value, vec.getZ());
            case Z -> new Vec3i(vec.getX(), vec.getY(), value);
        };
    }

    private static class SpatialAreaRenderer extends SchemaRenderer {

        private static final double OUTLINE_MARGIN = 0.01;

        private final BoundingBox area;

        private SpatialAreaRenderer(Level level, BoundingBox area) {
            super(ArraySchema.of(level,
                    new BlockPos(area.minX(), area.minY(), area.minZ()),
                    new BlockPos(area.maxX(), area.maxY(), area.maxZ())));
            this.area = area;
        }

        @Override
        protected void drawAdditional(PoseStack pose) {
            super.drawAdditional(pose);
            MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
            double e = OUTLINE_MARGIN;
            LevelRenderer.renderLineBox(pose, buffers.getBuffer(RenderType.lines()),
                    -e, -e, -e, area.getXSpan() + e, area.getYSpan() + e, area.getZSpan() + e,
                    1f, 0f, 0f, 1f);
            buffers.endBatch(RenderType.lines());
        }
    }
}
