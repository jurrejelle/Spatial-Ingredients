package dev.jurrejelle.spatialingredients.mixin;

import dev.jurrejelle.spatialingredients.api.machine.trait.SpatialHandlerTracker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Level.class)
public abstract class LevelMixin {

    // Same injection point GTM uses to recheck multiblock structures
    @SuppressWarnings("ConstantValue")
    @Inject(method = "markAndNotifyBlock",
            at = @At(value = "INVOKE",
                     target = "Lnet/minecraft/world/level/Level;setBlocksDirty(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)V",
                     remap = true),
            remap = false)
    private void spatialingredients$notifySpatialHandlers(BlockPos pos, LevelChunk chunk, BlockState oldState,
                                                          BlockState newState, int flags, int recursionLeft,
                                                          CallbackInfo ci) {
        if ((Object) this instanceof ServerLevel serverLevel) {
            SpatialHandlerTracker.get(serverLevel).onBlockChanged(pos);
        }
    }
}
