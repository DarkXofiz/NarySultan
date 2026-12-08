package narysultan.fabric.module.visual;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.Render3DEvent;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.ui.Render3DUtil;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

@ModuleInfo(name = "Trails", category = Category.VISUAL)
public class Trails extends Module {
    private static final class TrailPoint {
        final Vec3d pos;
        final float height;
        final long time = System.currentTimeMillis();
        TrailPoint(Vec3d pos, float height) {
            this.pos = pos;
            this.height = height;
        }
    }

    private final List<TrailPoint> points = new ArrayList<>();

    @Override
    protected void onDisable() {
        points.clear();
    }

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        Vec3d cur = mc.player.getEntityPos();
        if (points.isEmpty() || points.get(points.size() - 1).pos.squaredDistanceTo(cur) > 0.002) {
            points.add(new TrailPoint(cur, mc.player.getHeight()));
        }
        long now = System.currentTimeMillis();
        points.removeIf(p -> now - p.time > 650L);
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (points.size() < 2 || mc.player == null) return;
        MatrixStack matrices = event.getMatrices();
        Matrix4f mat = matrices.peek().getPositionMatrix();
        Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
        long now = System.currentTimeMillis();

        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();

        RenderLayer quadLayer = RenderLayers.debugQuads();
        VertexConsumer qBuf = immediate.getBuffer(quadLayer);
        for (int i = 0; i < points.size() - 1; i++) {
            TrailPoint p1 = points.get(i);
            TrailPoint p2 = points.get(i + 1);
            float l1 = 1.0f - Math.min(1.0f, (now - p1.time) / 650.0f);
            float l2 = 1.0f - Math.min(1.0f, (now - p2.time) / 650.0f);
            float x1 = (float) (p1.pos.x - cam.x), y1 = (float) (p1.pos.y - cam.y), z1 = (float) (p1.pos.z - cam.z);
            float x2 = (float) (p2.pos.x - cam.x), y2 = (float) (p2.pos.y - cam.y), z2 = (float) (p2.pos.z - cam.z);

            qBuf.vertex(mat, x1, y1 + p1.height, z1).color(0.78f, 0.52f, 1.0f, l1 * 0.25f);
            qBuf.vertex(mat, x1, y1 + 0.02f, z1).color(0.95f, 0.35f, 0.75f, l1 * 0.52f);
            qBuf.vertex(mat, x2, y2 + 0.02f, z2).color(0.95f, 0.35f, 0.75f, l2 * 0.52f);
            qBuf.vertex(mat, x2, y2 + p2.height, z2).color(0.78f, 0.52f, 1.0f, l2 * 0.25f);
        }
        immediate.draw(quadLayer);

        RenderLayer lineLayer = RenderLayers.lines();
        VertexConsumer lBuf = immediate.getBuffer(lineLayer);
        for (int i = 0; i < points.size() - 1; i++) {
            TrailPoint p1 = points.get(i);
            TrailPoint p2 = points.get(i + 1);
            float life = 1.0f - Math.min(1.0f, (now - p1.time) / 650.0f);
            Render3DUtil.line(lBuf, mat,
                    p1.pos.x - cam.x, p1.pos.y - cam.y + 0.02f, p1.pos.z - cam.z,
                    p2.pos.x - cam.x, p2.pos.y - cam.y + 0.02f, p2.pos.z - cam.z,
                    0.95f, 0.35f, 0.75f, life * 0.95f, 2.0f);
        }
        immediate.draw(lineLayer);
    }
}
