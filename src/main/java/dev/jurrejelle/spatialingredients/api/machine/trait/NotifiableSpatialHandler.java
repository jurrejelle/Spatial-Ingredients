package dev.jurrejelle.spatialingredients.api.machine.trait;

import dev.jurrejelle.spatialingredients.api.capability.recipe.SpatialRecipeCapability;
import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.ICapabilityTrait;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableRecipeHandlerTrait;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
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
    private BlockPos targetOffset = BlockPos.ZERO;

    /** Size of the working area, in world axes. */
    @Getter
    @SaveField
    private BlockPos areaSize;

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
    }

    public void setAreaSize(Vec3i newSize) {
        areaSize = new BlockPos(clamp(newSize, 1, maxSize));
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
        BlockPos anchor = getAnchorPos();
        Direction facing = getMachine().getFrontFacing();
        int[] min = new int[3];
        int[] max = new int[3];
        for (Direction.Axis axis : Direction.Axis.values()) {
            int start = anchor.get(axis);
            int extent = areaSize.get(axis) - 1;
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

    private BlockPos getTargetPos() {
        return getAnchorPos();
    }

    private SpatialIngredient getBlock() {
        Level level = getLevel();
        if (level == null) {
            return SpatialIngredient.EMPTY;
        }
        return new SpatialIngredient(level.getBlockState(getTargetPos()));
    }

    private boolean consume() {
        Level level = getLevel();
        if (level == null) {
            return false;
        }
        return level.setBlockAndUpdate(getTargetPos(), Blocks.AIR.defaultBlockState());
    }

    private boolean place(SpatialIngredient ingredient) {
        Level level = getLevel();
        if (level == null) {
            return false;
        }
        return ingredient.place(level, getTargetPos());
    }

    private boolean canPlace() {
        Level level = getLevel();
        if (level == null) {
            return false;
        }
        BoundingBox area = getWorkingArea();
        for (BlockPos pos : BlockPos.betweenClosed(area.minX(), area.minY(), area.minZ(),
                area.maxX(), area.maxY(), area.maxZ())) {
            if (!level.getBlockState(pos).canBeReplaced()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public List<SpatialIngredient> handleRecipeInner(IO io, @Nullable GTRecipe recipe, List<SpatialIngredient> left,
                                                     boolean simulate) {
        if (io.support(IO.IN)) {
            SpatialIngredient block = getBlock();
            for (int i = 0; i < left.size(); i++) {
                SpatialIngredient recipeBlock = left.get(i);
                if (recipeBlock.equals(block)) {
                    if (simulate || consume()) {
                        left.remove(i);
                        break;
                    }
                }
            }
        }
        if (io.support(IO.OUT) && canPlace()) {
            for (int i = 0; i < left.size(); i++) {
                SpatialIngredient recipeBlock = left.get(i);
                if (supports(recipeBlock.getSize())) {
                    if (simulate || place(recipeBlock)) {
                        left.remove(i);
                        break;
                    }
                }
            }
        }
        return left;
    }

    @Override
    public @NotNull List<Object> getContents() {
        return List.of(getBlock());
    }

    @Override
    public double getTotalContentAmount() {
        return 1;
    }

    @Override
    public RecipeCapability<SpatialIngredient> getCapability() {
        return SpatialRecipeCapability.CAP;
    }

    public boolean supports(Vec3i size) {
        return areaSize.getX() >= size.getX() && areaSize.getY() >= size.getY() &&
                areaSize.getZ() >= size.getZ();
    }
}
