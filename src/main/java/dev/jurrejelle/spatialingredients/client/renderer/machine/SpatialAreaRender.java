package dev.jurrejelle.spatialingredients.client.renderer.machine;

import dev.jurrejelle.spatialingredients.common.machine.multiblock.part.SpatialHatchPartMachine;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;

/**
 * Outlines the working area of a spatial hatch in the world.
 */
public class SpatialAreaRender extends DynamicRender<SpatialHatchPartMachine, SpatialAreaRender> {

    public static final Codec<SpatialAreaRender> CODEC = Codec.unit(SpatialAreaRender::new);
    public static final DynamicRenderType<SpatialHatchPartMachine, SpatialAreaRender> TYPE = new DynamicRenderType<>(
            CODEC);

    private static final double OUTLINE_MARGIN = 0.01;

    /**
     * Draws the outline of an area, with the pose's origin at the area's minimum corner.
     */
    public static void renderOutline(PoseStack pose, MultiBufferSource buffer, BoundingBox area) {
        double e = OUTLINE_MARGIN;
        LevelRenderer.renderLineBox(pose, buffer.getBuffer(RenderType.lines()),
                -e, -e, -e, area.getXSpan() + e, area.getYSpan() + e, area.getZSpan() + e,
                1f, 0f, 0f, 1f);
    }

    @Override
    public DynamicRenderType<SpatialHatchPartMachine, SpatialAreaRender> getType() {
        return TYPE;
    }

    @Override
    public void render(SpatialHatchPartMachine machine, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BoundingBox area = machine.getSpatialHatch().getWorkingArea();
        BlockPos pos = machine.getBlockPos();
        poseStack.pushPose();
        poseStack.translate(area.minX() - pos.getX(), area.minY() - pos.getY(), area.minZ() - pos.getZ());
        renderOutline(poseStack, buffer, area);
        poseStack.popPose();
    }

    @Override
    public boolean shouldRender(SpatialHatchPartMachine machine, Vec3 cameraPos) {
        if (!machine.isShowArea()) return false;
        // the area can be far away from the hatch, so being close to either is enough
        return super.shouldRender(machine, cameraPos) ||
                AABB.of(machine.getSpatialHatch().getWorkingArea()).distanceToSqr(cameraPos) <
                        Mth.square(getViewDistance());
    }

    @Override
    public boolean shouldRenderOffScreen(SpatialHatchPartMachine machine) {
        // the area can be in view while the hatch isn't
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(SpatialHatchPartMachine machine) {
        if (!machine.isShowArea()) return new AABB(machine.getBlockPos());
        return AABB.of(machine.getSpatialHatch().getWorkingArea()).inflate(OUTLINE_MARGIN);
    }
}
