package dev.jurrejelle.spatialingredients.common.machine.multiblock.part;

import dev.jurrejelle.spatialingredients.api.machine.trait.NotifiableSpatialHandler;
import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;
import dev.jurrejelle.spatialingredients.client.renderer.machine.SpatialAreaRender;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.drawable.SchemaRenderer;
import brachy.modularui.drawable.schema.ArraySchema;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.DynamicSyncHandler;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.EmptyWidget;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.SchemaWidget;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.dynamic.DynamicWidget;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Getter;
import lombok.Setter;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import static com.gregtechceu.gtceu.api.machine.mui.MachineUIPanel.DEFAULT_CONTENT_HEIGHT;

public class SpatialHatchPartMachine extends TieredIOPartMachine implements IMuiMachine {

    @Getter
    private final NotifiableSpatialHandler spatialHatch;

    /** Whether the working area is outlined in the world. */
    @Getter
    @SaveField
    @SyncToClient
    private boolean showArea = false;

    @Getter
    @Setter
    @SaveField
    @SyncToClient
    private long lastActivationTick = 0;

    @Getter
    @Setter
    @SaveField
    @SyncToClient
    private BlockState[][][] lastStructure = null;

    public SpatialHatchPartMachine(BlockEntityCreationInfo info, int tier, IO io) {
        super(info, tier, io);
        this.spatialHatch = new NotifiableSpatialHandler(io, getMaxSize(tier), getMaxOffset(tier));
        attachPersistentTrait("spatial_handler", spatialHatch);
    }

    public static int getMaxOffset(int tier) {
        return (int) Math.pow(2, tier / 2d);
    }

    public static int getMaxSize(int tier) {
        return Math.max(1, tier);
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        spatialHatch.scheduleUpdate();
    }

    public void setShowArea(boolean showArea) {
        this.showArea = showArea;
        syncDataHolder.markClientSyncFieldDirty("showArea");
    }

    // GUI
    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        BooleanSyncValue showAreaValue = new BooleanSyncValue(this::isShowArea, this::setShowArea).allowC2S();
        return MachineUIPanelBuilder.panelBuilder(this)
                .rightConfigurators(configurators -> configurators.child(new ToggleButton()
                        .value(showAreaValue)
                        .overlay(new ItemDrawable(Items.ENDER_EYE))
                        .tooltipAutoUpdate(true)
                        .tooltipBuilder(tooltip -> tooltip.addLine(Text.lang(showAreaValue.getBoolValue() ?
                                "spatialingredients.gui.spatial_hatch.show_area.enabled" :
                                "spatialingredients.gui.spatial_hatch.show_area.disabled")))));
    }

    @Override
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
                            UISettings settings) {
        mainWidget.child(buildAreaUI(guiData, syncManager));
    }

    protected Flow buildAreaUI(PosGuiData guiData, PanelSyncManager syncManager) {
        var schemaWidgetSyncHandler = new DynamicSyncHandler().widgetProvider((psm, buf) -> {
            if (!psm.isClient()) {
                return new EmptyWidget();
            }
            return new SchemaWidget(new SpatialAreaRenderer(spatialHatch.readWorkingArea()))
                    .yaw(Mth.PI / 6)
                    .pitch(Mth.PI / 6)
                    .scale(3.5f * spatialHatch.readWorkingArea().getMaxDimension() / 2)
                    .full();
        });
        schemaWidgetSyncHandler.notifyUpdate(buf -> {});
        return Flow.column()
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
                        .padding(2));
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

    public static class SpatialAreaRenderer extends SchemaRenderer {

        private final BoundingBox area;

        public SpatialAreaRenderer(SpatialIngredient blocks) {
            super(new AreaSchema(blocks));
            this.area = BoundingBox.fromCorners(BlockPos.ZERO, blocks.getSize().offset(-1, -1, -1));
        }

        @Override
        protected void drawAdditional(PoseStack pose) {
            super.drawAdditional(pose);
            MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
            SpatialAreaRender.renderOutline(pose, buffers, area);
            buffers.endBatch(RenderType.lines());
        }
    }

    private static class AreaSchema extends ArraySchema {

        private final Vector3f center;

        private AreaSchema(SpatialIngredient blocks) {
            super(blocks.toArray());
            Vec3i size = blocks.getSize();
            this.center = new Vector3f(size.getX(), size.getY(), size.getZ()).div(2);
        }

        @Override
        public Vector3fc getFocus() {
            return center;
        }
    }
}
