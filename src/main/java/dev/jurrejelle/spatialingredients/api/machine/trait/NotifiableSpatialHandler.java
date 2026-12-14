package dev.jurrejelle.spatialingredients.api.machine.trait;

import dev.jurrejelle.spatialingredients.api.capability.recipe.SpatialRecipeCapability;
import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;
import dev.jurrejelle.spatialingredients.common.machine.multiblock.part.SpatialHatchPartMachine;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.ICapabilityTrait;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableRecipeHandlerTrait;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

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

    public NotifiableSpatialHandler(IO io) {
        this(io, io);
    }

    public NotifiableSpatialHandler(IO handlerIO, IO capabilityIO) {
        super();
        this.handlerIO = handlerIO;
        this.capabilityIO = capabilityIO;
    }

    @Override
    protected List<Class<?>> validMachineClasses() {
        return List.of(SpatialHatchPartMachine.class);
    }

    @Override
    public SpatialHatchPartMachine getMachine() {
        return (SpatialHatchPartMachine) super.getMachine();
    }

    private BlockPos getTargetPos() {
        return getBlockPos().relative(getMachine().getFrontFacing()).offset(getMachine().getTargetOffset());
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
        BlockPos target = getTargetPos();
        Vec3i size = getMachine().getSize();
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    if (!level.getBlockState(target.offset(x, y, z)).canBeReplaced()) {
                        return false;
                    }
                }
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
        Vec3i thisSize = this.getMachine().getSize();
        return thisSize.getX() >= size.getX() && thisSize.getY() >= size.getY() && thisSize.getZ() >= size.getZ();
    }
}
