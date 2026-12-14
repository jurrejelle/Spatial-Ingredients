package dev.jurrejelle.spatialingredients.common.machine.multiblock.part;

import dev.jurrejelle.spatialingredients.api.machine.trait.NotifiableSpatialHandler;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.layout.Flow;
import lombok.Getter;

import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class SpatialHatchPartMachine extends TieredIOPartMachine implements IMuiMachine {

    @Getter
    private final NotifiableSpatialHandler spatialHatch;

    @Getter
    @SaveField
    @SyncToClient
    private BlockPos targetOffset = BlockPos.ZERO;

    @Getter
    @SaveField
    @SyncToClient
    private BlockPos size;

    public SpatialHatchPartMachine(BlockEntityCreationInfo info, int tier, IO io) {
        super(info, tier, io);
        this.size = new BlockPos(getMaxSize(), getMaxSize(), getMaxSize());
        this.spatialHatch = attachTrait(new NotifiableSpatialHandler(io));
    }

    public int getMaxOffset() {
        return (int) Math.pow(2, getTier() / 2d);
    }

    public int getMaxSize() {
        return getTier();
    }

    public void setTargetOffset(Vec3i newOffset) {
        targetOffset = new BlockPos(clamp(newOffset, -getMaxOffset(), getMaxOffset()));
        syncDataHolder.markClientSyncFieldDirty("targetOffset");
    }

    public void setSize(Vec3i newSize) {
        size = new BlockPos(clamp(newSize, 1, getMaxSize()));
        syncDataHolder.markClientSyncFieldDirty("size");
    }

    private static Vec3i clamp(Vec3i vec, int min, int max) {
        return new Vec3i(
                Mth.clamp(vec.getX(), min, max),
                Mth.clamp(vec.getY(), min, max),
                Mth.clamp(vec.getZ(), min, max));
    }

    // GUI
    @Override
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
                            UISettings settings) {
        mainWidget.child(Flow.column()
                .widthRel(1f)
                .coverChildrenHeight()
                .padding(5)
                .childPadding(2)
                .child(Text.lang("spatialingredients.gui.spatial_hatch").asWidget())
                .child(Text.lang("spatialingredients.gui.spatial_hatch.offset").asWidget())
                .child(vecInput("offset", syncManager, this::getTargetOffset, this::setTargetOffset,
                        () -> -getMaxOffset(), this::getMaxOffset))
                .child(Text.lang("spatialingredients.gui.spatial_hatch.size").asWidget())
                .child(vecInput("size", syncManager, this::getSize, this::setSize,
                        () -> 1, this::getMaxSize)));
    }

    private IWidget vecInput(String name, PanelSyncManager syncManager, Supplier<Vec3i> getter,
                             Consumer<Vec3i> setter, IntSupplier min, IntSupplier max) {
        Flow row = Flow.row().widthRel(1f).coverChildrenHeight();
        for (Direction.Axis axis : Direction.Axis.values()) {
            IntSyncValue value = new IntSyncValue(
                    () -> getter.get().get(axis),
                    v -> setter.accept(with(getter.get(), axis, v))).allowC2S();
            syncManager.syncValue(name + "_" + axis.getName(), value);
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
}
