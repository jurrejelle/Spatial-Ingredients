package dev.jurrejelle.spatialingredients.api.machine.trait;

import dev.jurrejelle.spatialingredients.api.capability.recipe.SpatialRecipeCapability;
import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;
import dev.jurrejelle.spatialingredients.common.machine.multiblock.part.SpatialHatchPartMachine;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.ICapabilityTrait;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableRecipeHandlerTrait;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class NotifiableSpatialHandler extends NotifiableRecipeHandlerTrait<SpatialIngredient>
                                      implements ICapabilityTrait {

    @Getter
    public final IO handlerIO;
    @Getter
    public final IO capabilityIO;

    /** Largest allowed size along each axis. */
    @Getter
    private final int maxSize;
    /** Largest allowed offset (in either direction) along each axis. */
    @Getter
    private final int maxOffset;

    /** Offset of the working area from the block in front of the machine, in world axes. */
    @Getter
    @SaveField
    @SyncToClient
    private BlockPos targetOffset = BlockPos.ZERO;

    /** Size of the working area, in world axes. */
    @Getter
    @SaveField
    @SyncToClient
    private BlockPos areaSize;

    private boolean updateScheduled = false;

    public NotifiableSpatialHandler(IO io, int maxSize, int maxOffset) {
        this(io, io, maxSize, maxOffset);
    }

    public NotifiableSpatialHandler(IO handlerIO, IO capabilityIO, int maxSize, int maxOffset) {
        super();
        this.handlerIO = handlerIO;
        this.capabilityIO = capabilityIO;
        this.maxSize = maxSize;
        this.maxOffset = maxOffset;
        this.areaSize = new BlockPos(maxSize, maxSize, maxSize);
    }

    public void setTargetOffset(Vec3i newOffset) {
        targetOffset = new BlockPos(clamp(newOffset, -maxOffset, maxOffset));
        syncDataHolder.markClientSyncFieldDirty("targetOffset");
        scheduleUpdate();
    }

    public void setAreaSize(Vec3i newSize) {
        areaSize = new BlockPos(clamp(newSize, 1, maxSize));
        syncDataHolder.markClientSyncFieldDirty("areaSize");
        scheduleUpdate();
    }

    @Override
    public void onMachineLoad() {
        super.onMachineLoad();
        if (getLevel() instanceof ServerLevel serverLevel) {
            SpatialHandlerTracker.get(serverLevel).track(this);
        }
    }

    @Override
    public void onMachineUnload() {
        super.onMachineUnload();
        if (getLevel() instanceof ServerLevel serverLevel) {
            SpatialHandlerTracker.get(serverLevel).untrack(this);
        }
    }

    public void scheduleUpdate() {
        if (updateScheduled || !(getLevel() instanceof ServerLevel serverLevel)) return;
        updateScheduled = true;
        getMachine().scheduleForNextServerTick(() -> {
            updateScheduled = false;
            if (getMachine().isRemoved()) return;
            SpatialHandlerTracker.get(serverLevel).track(this);
            notifyListeners();
        });
    }

    private static Vec3i clamp(Vec3i vec, int min, int max) {
        return new Vec3i(
                Mth.clamp(vec.getX(), min, max),
                Mth.clamp(vec.getY(), min, max),
                Mth.clamp(vec.getZ(), min, max));
    }

    /**
     * The block this handler looks at: directly in front of the machine, shifted by {@link #targetOffset}.
     */
    public BlockPos getAnchorPos() {
        return getBlockPos().relative(getMachine().getFrontFacing()).offset(targetOffset);
    }

    /**
     * The inclusive world area this handler works on. {@link #areaSize} is in world axes; along the axis the machine
     * faces the area extends away from the machine, on the other two axes it is centered on {@link #getAnchorPos()}.
     */
    public BoundingBox getWorkingArea() {
        return getArea(areaSize);
    }

    /**
     * Where a cuboid of {@code size} sits inside the working area, positioned the same way the working area is:
     * extending away from the machine along its facing axis, centered on {@link #getAnchorPos()} on the other two.
     * For any size that {@link #supports} it is contained in {@link #getWorkingArea()}.
     */
    public BoundingBox getArea(Vec3i size) {
        BlockPos anchor = getAnchorPos();
        Direction facing = getMachine().getFrontFacing();
        int[] min = new int[3];
        int[] max = new int[3];
        for (Direction.Axis axis : Direction.Axis.values()) {
            int start = anchor.get(axis);
            int extent = size.get(axis) - 1;
            int i = axis.ordinal();
            if (axis == facing.getAxis()) {
                // grow away from the machine
                int step = facing.getAxisDirection().getStep();
                min[i] = Math.min(start, start + step * extent);
                max[i] = Math.max(start, start + step * extent);
            } else {
                // center on the anchor; even sizes get the extra block on the positive side
                min[i] = start - extent / 2;
                max[i] = min[i] + extent;
            }
        }
        return new BoundingBox(min[0], min[1], min[2], max[0], max[1], max[2]);
    }

    private BlockPos getOrigin(Vec3i size) {
        BoundingBox box = getArea(size);
        return new BlockPos(box.minX(), box.minY(), box.minZ());
    }

    @Override
    public List<SpatialIngredient> handleRecipeInner(IO io, @Nullable GTRecipe recipe, List<SpatialIngredient> left,
                                                     boolean simulate) {
        Level level = getLevel();
        if (level == null) {
            return left;
        }
        boolean allowOverlap = !simulate && recipe != null &&
                recipe.data.getBoolean(SpatialIngredient.ALLOW_OVERLAP_TAG);

        // one ingredient per hatch per recipe run
        for (int i = 0; i < left.size(); i++) {
            SpatialIngredient ingredient = left.get(i);
            if (io == IO.IN) {
                SpatialIngredient oriented = findMatchingOrientation(level, ingredient);
                if (oriented == null && !allowOverlap) continue;
                if (!simulate) {
                    if (oriented == null) readWorkingArea().remove(level, getOrigin(areaSize));
                    else oriented.remove(level, getOrigin(areaSize));
                    if (getMachine() instanceof SpatialHatchPartMachine hatch) {
                        hatch.setLastActivationTick(level.getGameTime());
                        if (oriented != null)
                            hatch.setLastStructure(oriented.toArray());
                        hatch.getSyncDataHolder().resyncAllFields();
                    }
                }
                left.remove(i);
                break;
            }
            if (!supports(io, ingredient.getSize())) continue;
            BlockPos origin = getOrigin(ingredient.getSize());
            if (io == IO.OUT && ingredient.canPlace(level, origin)) {
                if (!simulate) ingredient.place(level, origin);
                left.remove(i);
                break;
            }
        }
        return left;
    }

    private @Nullable SpatialIngredient findMatchingOrientation(Level level, SpatialIngredient ingredient) {
        BlockPos origin = getOrigin(areaSize);
        for (SpatialIngredient oriented : ingredient.getOrientations()) {
            if (supports(IO.IN, oriented.getSize()) && oriented.matches(level, origin)) return oriented;
        }
        return null;
    }

    @Override
    public @NotNull List<Object> getContents() {
        Level level = getLevel();
        if (level == null) {
            return List.of();
        }
        return List.of(readWorkingArea());
    }

    /** The blocks that are in the working area right now. */
    public SpatialIngredient readWorkingArea() {
        return SpatialIngredient.fromLevel(getLevel(), getOrigin(areaSize), areaSize);
    }

    @Override
    public double getTotalContentAmount() {
        return 1;
    }

    @Override
    public RecipeCapability<SpatialIngredient> getCapability() {
        return SpatialRecipeCapability.CAP;
    }

    public boolean supports(IO io, Vec3i size) {
        if (io == IO.IN) return areaSize.equals(size);
        return areaSize.getX() >= size.getX() && areaSize.getY() >= size.getY() &&
                areaSize.getZ() >= size.getZ();
    }
}
