package narysultan.fabric.module.visual;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.Render3DEvent;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import org.joml.Matrix4f;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@ModuleInfo(name = "JumpCircles", category = Category.VISUAL)
public class JumpCircles extends Module {
    private static final Identifier CIRCLE_TEX = Identifier.of("narysultan-client", "icons/world_render/circle.png");

    private static final class Circle {
        final Vec3d pos;
        final long start = System.currentTimeMillis();
        Circle(Vec3d pos) { this.pos = pos; }
    }

    private final List<Circle> circles = new CopyOnWriteArrayList<>();
    private boolean wasOnGround = true;

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        boolean onGround = mc.player.isOnGround();
        if (wasOnGround && !onGround && mc.player.getVelocity().y > 0.05) {
            circles.add(new Circle(mc.player.getEntityPos()));
        }
        wasOnGround = onGround;
        circles.removeIf(c -> System.currentTimeMillis() - c.start > 1400L);
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (circles.isEmpty()) return;
        MatrixStack matrices = event.getMatrices();
        Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
        long now = System.currentTimeMillis();

        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        RenderLayer layer = RenderLayers.entityTranslucentEmissive(CIRCLE_TEX);

        for (Circle c : circles) {
            float prog = (now - c.start) / 1400.0f;
            float alpha = (float) Math.sin((1.0f - prog) * Math.PI * 0.5);
            float rad = 0.25f + prog * 1.45f;

            matrices.push();
            matrices.translate(c.pos.x - cam.x, c.pos.y - cam.y + 0.03, c.pos.z - cam.z);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(prog * 180.0f));
            Matrix4f mat = matrices.peek().getPositionMatrix();

            VertexConsumer buf = immediate.getBuffer(layer);
            buf.vertex(mat, -rad, 0.0f, rad).color(0.78f, 0.52f, 1.0f, alpha).texture(0.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(0f, 1f, 0f);
            buf.vertex(mat, rad, 0.0f, rad).color(0.78f, 0.52f, 1.0f, alpha).texture(1.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(0f, 1f, 0f);
            buf.vertex(mat, rad, 0.0f, -rad).color(0.78f, 0.52f, 1.0f, alpha).texture(1.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(0f, 1f, 0f);
            buf.vertex(mat, -rad, 0.0f, -rad).color(0.78f, 0.52f, 1.0f, alpha).texture(0.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(0f, 1f, 0f);
            immediate.draw(layer);

            matrices.pop();
        }
    }
}
