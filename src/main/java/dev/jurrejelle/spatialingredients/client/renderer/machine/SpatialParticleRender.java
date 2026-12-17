package dev.jurrejelle.spatialingredients.client.renderer.machine;

import dev.jurrejelle.spatialingredients.client.BlockParticle;
import dev.jurrejelle.spatialingredients.common.machine.multiblock.part.SpatialHatchPartMachine;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

public class SpatialParticleRender extends DynamicRender<SpatialHatchPartMachine, SpatialParticleRender> {

    public static final Codec<SpatialParticleRender> CODEC = Codec.unit(SpatialParticleRender::new);
    public static final DynamicRenderType<SpatialHatchPartMachine, SpatialParticleRender> TYPE = new DynamicRenderType<>(
            CODEC);

    @Override
    public @NotNull DynamicRenderType<SpatialHatchPartMachine, SpatialParticleRender> getType() {
        return TYPE;
    }

    @Override
    public void render(SpatialHatchPartMachine machine, float v, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource multiBufferSource, int i, int i1) {
        BoundingBox area = machine.getSpatialHatch().getWorkingArea();
        BlockPos pos = machine.getBlockPos();
        BlockPos.MutableBlockPos pos2 = new BlockPos.MutableBlockPos();
        BlockPos size = machine.getSpatialHatch().getAreaSize();
        BlockPos origin = new BlockPos(area.minX(), area.minY(), area.minZ());
        Vector3f diag = new Vector3f(area.getXSpan(), area.getYSpan(), area.getZSpan());
        Vector3f center = toVec3(origin).toVector3f().add(diag.div(2));
        ClientLevel level = (ClientLevel) machine.getLevel();
        Vector3f sizeVec = machine.getFrontFacing().getRotation().transformInverse(toVec3(size).toVector3f());
        float progress = ((level.getGameTime() - machine.getLastActivationTick()) % 20) / 20f;
        for (float x = -Mth.abs(sizeVec.x) / 2; x <= Mth.abs(sizeVec.x) / 2; x++) {
            for (float z = -Mth.abs(sizeVec.z) / 2; z <= Mth.abs(sizeVec.z) / 2; z++) {
                Vector3f relVec = machine.getFrontFacing().getRotation()
                        .transform(new Vector3f(x, -Mth.abs(sizeVec.y) / 2 + progress * Mth.abs(sizeVec.y), z));
                if (relVec.x > 0) relVec.x--;
                if (relVec.y > 0) relVec.y--;
                if (relVec.z > 0) relVec.z--;
                Vector3f posVec = new Vector3f(relVec.x, relVec.y, relVec.z).add(center);
                pos2.set(posVec.x, posVec.y, posVec.z);
                BlockPos relPos = pos2.subtract(origin);
                BlockState state = machine.getLastStructure()[relPos.getX()][relPos.getY()][relPos.getZ()];
                if (state.isAir()) continue;
                RandomSource randomsource = level.getRandom();
                double px = posVec.x + randomsource.nextDouble();
                double py = posVec.y + randomsource.nextDouble();
                double pz = posVec.z + randomsource.nextDouble();
                Vec3 faceCenter = pos.getCenter()
                        .add(toVec3(machine.getFrontFacing().getNormal()).multiply(0.5, 0.5, 0.5));
                Vec3 speed = faceCenter.subtract(px, py, pz).multiply(0.05, 0.05, 0.05);
                Minecraft.getInstance().particleEngine
                        .add(new BlockParticle(level, px, py, pz, speed.x, speed.y, speed.z, state));
            }
        }
    }

    private Vec3 toVec3(Vec3i vec) {
        return new Vec3(vec.getX(), vec.getY(), vec.getZ());
    }

    @Override
    public boolean shouldRender(@NotNull SpatialHatchPartMachine machine, @NotNull Vec3 cameraPos) {
        return super.shouldRender(machine, cameraPos) &&
                machine.getLevel().getGameTime() - machine.getLastActivationTick() <= 20;
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull SpatialHatchPartMachine machine) {
        return true;
    }

    @Override
    public @NotNull AABB getRenderBoundingBox(SpatialHatchPartMachine machine) {
        if (machine.getLevel().getGameTime() - machine.getLastActivationTick() > 20)
            return new AABB(machine.getBlockPos());
        return AABB.of(machine.getSpatialHatch().getWorkingArea());
    }
}
