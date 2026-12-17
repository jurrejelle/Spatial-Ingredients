package dev.jurrejelle.spatialingredients.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;

import it.unimi.dsi.fastutil.ints.IntIntPair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;

public class CuttingModelWrapper<T extends BakedModel> extends BakedModelWrapper<T> {

    private final float cutoff;
    private final Vector3f cutPlane;
    private final int sign;

    private static final List<IntIntPair> VERTEX_CONNECTIONS = List.of(
            IntIntPair.of(0, 1),
            IntIntPair.of(1, 2),
            IntIntPair.of(2, 3),
            IntIntPair.of(0, 3));

    public CuttingModelWrapper(T originalModel, Direction cutNormal, float cutoff) {
        super(originalModel);
        this.cutoff = cutoff;
        this.cutPlane = cutNormal.step().absolute();
        this.sign = -cutNormal.getAxisDirection().getStep();
    }

    private float planeDist(Vector3f p) {
        return (cutoff - cutPlane.dot(p))*this.sign;
    }

    private Vector3f planeIntersection(Vector3f a, Vector3f d) {
        float t = cutPlane.dot(new Vector3f(cutPlane).mul(cutoff).sub(a)) / cutPlane.dot(d);
        return new Vector3f(d).mul(t).add(a);
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                             @NotNull RandomSource rand) {
        return super.getQuads(state, side, rand).stream().map(this::modifyQuad).toList();
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                             @NotNull RandomSource rand, @NotNull ModelData extraData,
                                             @Nullable RenderType renderType) {
        return super.getQuads(state, side, rand, extraData, renderType).stream().map(this::modifyQuad).toList();
    }

    private BakedQuad modifyQuad(BakedQuad quad) {
        int[] vertices = new int[32];
        int[] newVertices = new int[32];
        System.arraycopy(quad.getVertices(), 0, vertices, 0, 32);
        System.arraycopy(quad.getVertices(), 0, newVertices, 0, 32);
        BakedQuad modifiedQuad = new BakedQuad(newVertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(),
                quad.isShade(), quad.hasAmbientOcclusion());

        for (IntIntPair conn : VERTEX_CONNECTIONS) {
            // vertex format: x, y, z, -1, u, v
            int i = conn.firstInt() * 8;
            int j = conn.secondInt() * 8;
            float x = Float.intBitsToFloat(vertices[i]);
            float y = Float.intBitsToFloat(vertices[i + 1]);
            float z = Float.intBitsToFloat(vertices[i + 2]);
            float u = Float.intBitsToFloat(vertices[i + 4]);
            float v = Float.intBitsToFloat(vertices[i + 5]);
            float origU = toOriginalU(u, quad);
            float origV = toOriginalV(v, quad);
            float x2 = Float.intBitsToFloat(vertices[j]);
            float y2 = Float.intBitsToFloat(vertices[j + 1]);
            float z2 = Float.intBitsToFloat(vertices[j + 2]);
            float u2 = Float.intBitsToFloat(vertices[j + 4]);
            float v2 = Float.intBitsToFloat(vertices[j + 5]);
            float origU2 = toOriginalU(u2, quad);
            float origV2 = toOriginalV(v2, quad);
            Vector3f a = new Vector3f(x, y, z);
            Vector3f b = new Vector3f(x2, y2, z2);
            if (planeDist(a) * planeDist(b) >= 0) continue;
            Vector3f d = new Vector3f(b).sub(a);
            Vector3f intersection = planeIntersection(a, d);
            float k = new Vector3f(intersection).sub(a).length() / d.length();
            float midU = Mth.lerp(k, origU, origU2);
            float midV = Mth.lerp(k, origV, origV2);
            if (planeDist(a) < 0) {
                newVertices[i] = Float.floatToRawIntBits(intersection.x);
                newVertices[i + 1] = Float.floatToRawIntBits(intersection.y);
                newVertices[i + 2] = Float.floatToRawIntBits(intersection.z);
                newVertices[i + 4] = Float.floatToRawIntBits(quad.getSprite().getU(midU));
                newVertices[i + 5] = Float.floatToRawIntBits(quad.getSprite().getV(midV));
            } else {
                newVertices[j] = Float.floatToRawIntBits(intersection.x);
                newVertices[j + 1] = Float.floatToRawIntBits(intersection.y);
                newVertices[j + 2] = Float.floatToRawIntBits(intersection.z);
                newVertices[j + 4] = Float.floatToRawIntBits(quad.getSprite().getU(midU));
                newVertices[j + 5] = Float.floatToRawIntBits(quad.getSprite().getV(midV));
            }
            // if (cutNormal.getAxis() == Direction.Axis.X) {
            // vertices[i] = Float.floatToRawIntBits(Math.min(cutoff, x));
            // }
            // if (cutNormal.getAxis() == Direction.Axis.Y) {
            // vertices[i + 1] = Float.floatToRawIntBits(Math.min(cutoff, y));
            // }
            // if (cutNormal.getAxis() == Direction.Axis.Z) {
            // if (cutoff < z) {
            // vertices[i + 2] = Float.floatToRawIntBits(cutoff);
            // if (origU > cutoff)
            // vertices[i + 4] = Float.floatToRawIntBits(quad.getSprite().getU(cutoff*16));
            // else vertices[i + 4] = Float.floatToRawIntBits(quad.getSprite().getU(16 - cutoff*16));
            // }
            // }
        }
        return modifiedQuad;
    }

    private float toOriginalU(float u, BakedQuad quad) {
        return 16 * (u - quad.getSprite().getU0()) / (quad.getSprite().getU1() - quad.getSprite().getU0());
    }

    private float toOriginalV(float v, BakedQuad quad) {
        return 16 * (v - quad.getSprite().getV0()) / (quad.getSprite().getV1() - quad.getSprite().getV0());
    }
}
