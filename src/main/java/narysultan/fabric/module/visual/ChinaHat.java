package narysultan.fabric.module.visual;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.Render3DEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.ui.Render3DUtil;
import org.joml.Matrix4f;

@ModuleInfo(name = "ChinaHat", category = Category.VISUAL)
public class ChinaHat extends Module {
    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (mc.player == null || mc.options.getPerspective().isFirstPerson()) return;
        MatrixStack matrices = event.getMatrices();
        Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
        float td = event.getTickDelta();

        double px = mc.player.lastX + (mc.player.getX() - mc.player.lastX) * td - cam.x;
        double py = mc.player.lastY + (mc.player.getY() - mc.player.lastY) * td - cam.y + mc.player.getHeight() + (mc.player.isSneaking() ? -0.12 : 0.04);
        double pz = mc.player.lastZ + (mc.player.getZ() - mc.player.lastZ) * td - cam.z;

        matrices.push();
        matrices.translate(px, py, pz);
        Matrix4f mat = matrices.peek().getPositionMatrix();

        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        float radius = 0.62f;
        float height = 0.30f;

        RenderLayer fanLayer = RenderLayers.debugTriangleFan();
        VertexConsumer fan = immediate.getBuffer(fanLayer);
        fan.vertex(mat, 0.0f, height, 0.0f).color(0.78f, 0.52f, 1.0f, 0.78f);
        for (int i = 0; i <= 64; i++) {
            double ang = (Math.PI * 2.0 * i) / 64.0;
            float wave = (float) (Math.sin(System.currentTimeMillis() * 0.004 + ang * 2.0) * 0.5 + 0.5);
            float r = 0.68f + wave * 0.30f;
            float g = 0.32f + wave * 0.20f;
            fan.vertex(mat, (float) Math.cos(ang) * radius, 0.0f, (float) Math.sin(ang) * radius).color(r, g, 1.0f, 0.48f);
        }
        immediate.draw(fanLayer);

        RenderLayer lineLayer = RenderLayers.lines();
        VertexConsumer lineBuf = immediate.getBuffer(lineLayer);
        for (int i = 0; i < 64; i++) {
            double ang1 = (Math.PI * 2.0 * i) / 64.0;
            double ang2 = (Math.PI * 2.0 * (i + 1)) / 64.0;
            Render3DUtil.line(lineBuf, mat,
                    Math.cos(ang1) * radius, 0.0, Math.sin(ang1) * radius,
                    Math.cos(ang2) * radius, 0.0, Math.sin(ang2) * radius,
                    0.78f, 0.52f, 1.0f, 0.95f, 2.0f);
        }
        immediate.draw(lineLayer);

        matrices.pop();
    }
}
