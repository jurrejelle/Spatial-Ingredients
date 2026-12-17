package dev.jurrejelle.spatialingredients.client.renderer.machine;

import dev.jurrejelle.spatialingredients.client.BlockParticle;
import dev.jurrejelle.spatialingredients.client.CuttingModelWrapper;
import dev.jurrejelle.spatialingredients.common.machine.multiblock.part.SpatialHatchPartMachine;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class SpatialParticleRender extends DynamicRender<SpatialHatchPartMachine, SpatialParticleRender> {

    public static final Codec<SpatialParticleRender> CODEC = Codec.unit(SpatialParticleRender::new);
    public static final DynamicRenderType<SpatialHatchPartMachine, SpatialParticleRender> TYPE = new DynamicRenderType<>(
            CODEC);

    private static final int ANIMATION_DURATION = 200;

    @Override
    public @NotNull DynamicRenderType<SpatialHatchPartMachine, SpatialParticleRender> getType() {
        return TYPE;
    }

    @Override
    public void render(SpatialHatchPartMachine machine, float partialTick, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource multiBufferSource, int packedLight, int packedOverlay) {
        BoundingBox area = machine.getSpatialHatch().getWorkingArea();
        BlockPos pos = machine.getBlockPos();
        BlockPos.MutableBlockPos pos2 = new BlockPos.MutableBlockPos();
        BlockState[][][] s = machine.getLastStructure();
        BlockPos size = new BlockPos(s.length, s[0].length, s[0][0].length);
        BlockPos origin = new BlockPos(area.minX(), area.minY(), area.minZ());
        Vector3f diag = new Vector3f(area.getXSpan(), area.getYSpan(), area.getZSpan());
        Vector3f center = toVec3(origin).toVector3f().add(diag.div(2));
        ClientLevel level = (ClientLevel) machine.getLevel();
        Quaternionf rotation = machine.getFrontFacing().getRotation();
        Vector3f sizeVec = rotation.transformInverse(toVec3(size).toVector3f());
        float progress = Mth.clamp(
                (level.getGameTime() - machine.getLastActivationTick() + partialTick) / ANIMATION_DURATION, 0, 1);
        if (progress == 1) return;
        poseStack.pushPose();
        poseStack.translate(area.minX() - pos.getX(), area.minY() - pos.getY(), area.minZ() - pos.getZ());
        for (float x = -Mth.abs(sizeVec.x) / 2; x <= Mth.abs(sizeVec.x) / 2; x++) {
            for (float z = -Mth.abs(sizeVec.z) / 2; z <= Mth.abs(sizeVec.z) / 2; z++) {
                poseStack.pushPose();
                for (float y = -Mth.abs(sizeVec.y) / 2 + progress * Mth.abs(sizeVec.y) + 1; y <=
                        Mth.abs(sizeVec.y) / 2; y++) {
                    Vector3f relVec = rotation.transform(new Vector3f(x, y, z));
                    if (relVec.x >= 1) relVec.x--;
                    if (relVec.z >= 1) relVec.z--;
                    Vector3f posVec = new Vector3f(relVec.x, relVec.y, relVec.z).add(center);
                    pos2.set(posVec.x, posVec.y, posVec.z);
                    BlockPos relPos = pos2.subtract(origin);
                    if (relPos.getX() >= size.getX() || relPos.getY() >= size.getY() || relPos.getZ() >= size.getZ()) {
                        continue;
                    }
                    BlockState state = machine.getLastStructure()[relPos.getX()][relPos.getY()][relPos.getZ()];
                    if (state.isAir()) continue;
                    poseStack.pushPose();
                    poseStack.translate(relPos.getX(), relPos.getY(), relPos.getZ());
                    renderBlock(state, poseStack, multiBufferSource, LevelRenderer.getLightColor(level, state, pos2),
                            packedOverlay);
                    poseStack.popPose();
                }
                // relative to center
                Vector3f relVec = rotation
                        .transform(new Vector3f(x, -Mth.abs(sizeVec.y) / 2 + progress * Mth.abs(sizeVec.y), z));
                if (relVec.x >= 1) relVec.x--;
                if (relVec.y >= 1) relVec.y--;
                if (relVec.z >= 1) relVec.z--;
                // actual position
                Vector3f posVec = new Vector3f(relVec.x, relVec.y, relVec.z).add(center);
                pos2.set(posVec.x, posVec.y, posVec.z);
                // relative to origin
                BlockPos relPos = pos2.subtract(origin);
                if (relPos.getX() >= size.getX() || relPos.getY() >= size.getY() || relPos.getZ() >= size.getZ()) {
                    poseStack.popPose();
                    continue;
                }
                poseStack.translate(relPos.getX(), relPos.getY(), relPos.getZ());
                BlockState state = machine.getLastStructure()[relPos.getX()][relPos.getY()][relPos.getZ()];
                if (state.isAir()) {
                    poseStack.popPose();
                    continue;
                }
                RandomSource randomsource = level.getRandom();
                Vector3f randomVec = rotation
                        .transform(new Vector3f(randomsource.nextFloat(), 0, randomsource.nextFloat())).absolute();
                double px = posVec.x + randomVec.x;
                double py = posVec.y + randomVec.y;
                double pz = posVec.z + randomVec.z;
                Vec3 faceCenter = pos.getCenter()
                        .add(toVec3(machine.getFrontFacing().getNormal()).multiply(0.5, 0.5, 0.5));
                Vec3 speed = faceCenter.subtract(px, py, pz).multiply(0.05, 0.05, 0.05);
                Minecraft.getInstance().particleEngine
                        .add(new BlockParticle(level, px, py, pz, speed.x, speed.y, speed.z, state));
                Vector3f blockProg = posVec.sub(pos2.getX(), pos2.getY(), pos2.getZ()).absolute();
                float p = switch (machine.getFrontFacing().getAxis()) {
                    case X -> blockProg.x;
                    case Y -> blockProg.y;
                    case Z -> blockProg.z;
                };

                renderBlock(state, poseStack, machine.getFrontFacing(), p, multiBufferSource,
                        LevelRenderer.getLightColor(level, state, pos2), packedOverlay);
                poseStack.popPose();
            }
        }
        poseStack.popPose();
    }

    private Vec3 toVec3(Vec3i vec) {
        return new Vec3(vec.getX(), vec.getY(), vec.getZ());
    }

    private void renderBlock(BlockState state, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                             int packedOverlay) {
        BlockRenderDispatcher blockRenderer = Minecraft.getInstance().getBlockRenderer();
        BakedModel bakedmodel = blockRenderer.getBlockModel(state);
        renderModel(state, poseStack, bufferSource, packedLight, packedOverlay, blockRenderer, bakedmodel);
    }

    private void renderModel(BlockState state, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                             int packedOverlay, BlockRenderDispatcher blockRenderer, BakedModel bakedmodel) {
        ModelData modelData = ModelData.EMPTY;
        int i = 0xFFFFFF;// TODO blockRenderer.blockColors.getColor(state, null, null, 0);
        float f = (float) (i >> 16 & 255) / 255.0F;
        float f1 = (float) (i >> 8 & 255) / 255.0F;
        float f2 = (float) (i & 255) / 255.0F;
        for (RenderType rt : bakedmodel.getRenderTypes(state, RandomSource.create(42),
                modelData))
            blockRenderer.getModelRenderer().renderModel(poseStack.last(),
                    bufferSource.getBuffer(net.minecraftforge.client.RenderTypeHelper.getEntityRenderType(rt, false)),
                    state, bakedmodel, f, f1, f2, packedLight, packedOverlay, modelData, rt);
    }

    private void renderBlock(BlockState state, PoseStack poseStack, Direction cutNormal, float cutoff,
                             MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockRenderDispatcher blockRenderer = Minecraft.getInstance().getBlockRenderer();
        BakedModel bakedmodel = new CuttingModelWrapper<>(blockRenderer.getBlockModel(state), cutNormal, cutoff);
        renderModel(state, poseStack, bufferSource, packedLight, packedOverlay, blockRenderer, bakedmodel);
    }

    @Override
    public boolean shouldRender(@NotNull SpatialHatchPartMachine machine, @NotNull Vec3 cameraPos) {
        return super.shouldRender(machine, cameraPos) &&
                machine.getLastStructure() != null &&
                machine.getLevel().getGameTime() - machine.getLastActivationTick() <= ANIMATION_DURATION;
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull SpatialHatchPartMachine machine) {
        return true;
    }

    @Override
    public @NotNull AABB getRenderBoundingBox(SpatialHatchPartMachine machine) {
        if (machine.getLevel().getGameTime() - machine.getLastActivationTick() > ANIMATION_DURATION)
            return new AABB(machine.getBlockPos());
        return AABB.of(machine.getSpatialHatch().getWorkingArea());
    }
}
