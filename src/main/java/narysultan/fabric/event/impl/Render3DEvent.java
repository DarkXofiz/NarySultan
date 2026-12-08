package narysultan.fabric.event.impl;

import net.minecraft.client.util.math.MatrixStack;
import narysultan.fabric.event.Event;
import org.joml.Matrix4f;

public class Render3DEvent extends Event {
    private final MatrixStack matrices;
    private final float tickDelta;
    private final Matrix4f positionMatrix;

    public Render3DEvent(MatrixStack matrices, float tickDelta) {
        this(matrices, tickDelta, new Matrix4f());
    }

    public Render3DEvent(MatrixStack matrices, float tickDelta, Matrix4f positionMatrix) {
        this.matrices = matrices;
        this.tickDelta = tickDelta;
        this.positionMatrix = positionMatrix;
    }

    public MatrixStack getMatrices() { return matrices; }
    public float getTickDelta() { return tickDelta; }
    public Matrix4f getPositionMatrix() { return positionMatrix; }
}
