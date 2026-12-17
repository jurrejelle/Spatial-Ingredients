package dev.jurrejelle.spatialingredients.client;

import dev.jurrejelle.spatialingredients.SpatialIngredients;
import dev.jurrejelle.spatialingredients.client.renderer.machine.SpatialAreaRender;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderManager;
import dev.jurrejelle.spatialingredients.client.renderer.machine.SpatialParticleRender;

public class SpatialClient {

    public static void init() {
        DynamicRenderManager.register(SpatialIngredients.id("spatial_area"), SpatialAreaRender.TYPE);
        DynamicRenderManager.register(SpatialIngredients.id("spatial_particle"), SpatialParticleRender.TYPE);
    }
}
