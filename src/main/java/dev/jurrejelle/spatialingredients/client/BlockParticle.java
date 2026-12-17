package dev.jurrejelle.spatialingredients.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.world.level.block.state.BlockState;

public class BlockParticle extends TerrainParticle {

    public BlockParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
                         BlockState state) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, state);
        this.hasPhysics = false;
        this.gravity = 0;
        this.lifetime = 20;
        this.friction = 1;
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
    }

    @Override
    public void move(double x, double y, double z) {
        super.move(x, y, z);
        this.onGround = false;
    }
}
