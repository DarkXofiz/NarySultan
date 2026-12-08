package narysultan.fabric.module.visual;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.Render3DEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.module.combat.Aura;
import narysultan.fabric.setting.ModeSetting;
import narysultan.fabric.ui.Render3DUtil;
import org.joml.Matrix4f;

@ModuleInfo(name = "TargetESP", category = Category.VISUAL, hidden = true)
public class TargetESP extends Module {
    private static final Identifier TARGET_TEX = Identifier.of("narysultan-client", "icons/world_render/target.png");
    private static final Identifier GLOW_TEX = Identifier.of("narysultan-client", "icons/world_render/glow.png");

    public final ModeSetting mode = addSetting(new ModeSetting("Mode", "Spirits", "Spirits", "Target", "Jello"));

    public TargetESP() {
        setEnabled(true);
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        Aura aura = ModuleManager.getInstance().get(Aura.class);
        if (aura == null || !aura.isEnabled() || aura.getTarget() == null) return;
        if (aura.esp.is("Off")) return;
        LivingEntity t = aura.getTarget();
        if (!t.isAlive()) return;

        MatrixStack matrices = event.getMatrices();
        float td = event.getTickDelta();
        double tx = t.lastX + (t.getX() - t.lastX) * td;
        double ty = t.lastY + (t.getY() - t.lastY) * td;
        double tz = t.lastZ + (t.getZ() - t.lastZ) * td;
        long now = System.currentTimeMillis();

        if (aura.esp.is("NurikZapen")) {
            float angle = (now % 3600L) / 10.0f;
            Vec3d center = new Vec3d(tx, ty + t.getHeight() * 0.55, tz);
            int col = t.hurtTime > 0 ? 0xFFFF4D6D : 0xFFC685FF;
            Render3DUtil.drawBillboardTexture(matrices, TARGET_TEX, center, 1.35f, angle, col);
        } else if (aura.esp.is("ThunderHackV2")) {
            int baseCol = t.hurtTime > 0 ? 0x00FF4D6D : 0x00C685FF;
            double timeSec = now * 0.0045;
            for (int arm = 0; arm < 3; arm++) {
                double armOffset = arm * (Math.PI * 2.0 / 3.0);
                for (int step = 0; step < 14; step++) {
                    double back = step * 0.08;
                    double a = timeSec - back + armOffset;
                    double r = 0.65;
                    double yOff = (Math.sin((timeSec - back) * 1.4 + arm) * 0.45 + 0.5) * t.getHeight();
                    Vec3d p = new Vec3d(tx + Math.cos(a) * r, ty + yOff, tz + Math.sin(a) * r);
                    int alpha = Math.max(15, (int) (240 * (1.0f - step / 14.0f)));
                    float sz = 0.34f * (1.0f - step / 18.0f);
                    Render3DUtil.drawBillboardTexture(matrices, GLOW_TEX, p, sz, 0.0f, (alpha << 24) | baseCol);
                }
            }
        } else {
            Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
            double wave = (Math.sin(now * 0.004) * 0.5 + 0.5) * t.getHeight();
            double tail = wave + Math.cos(now * 0.004) * 0.38;
            float cx = (float) (tx - cam.x);
            float cy1 = (float) (ty - cam.y + wave);
            float cy2 = (float) (ty - cam.y + tail);
            float cz = (float) (tz - cam.z);
            float rad = 0.65f;
            Matrix4f mat = matrices.peek().getPositionMatrix();

            VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
            RenderLayer layer = RenderLayers.debugQuads();
            VertexConsumer buf = immediate.getBuffer(layer);
            for (int i = 0; i < 48; i++) {
                double ang1 = (Math.PI * 2.0 * i) / 48.0;
                double ang2 = (Math.PI * 2.0 * (i + 1)) / 48.0;
                float ox1 = (float) Math.cos(ang1) * rad;
                float oz1 = (float) Math.sin(ang1) * rad;
                float ox2 = (float) Math.cos(ang2) * rad;
                float oz2 = (float) Math.sin(ang2) * rad;
                buf.vertex(mat, cx + ox1, cy1, cz + oz1).color(0.78f, 0.52f, 1.0f, 0.65f);
                buf.vertex(mat, cx + ox1, cy2, cz + oz1).color(0.78f, 0.52f, 1.0f, 0.0f);
                buf.vertex(mat, cx + ox2, cy2, cz + oz2).color(0.78f, 0.52f, 1.0f, 0.0f);
                buf.vertex(mat, cx + ox2, cy1, cz + oz2).color(0.78f, 0.52f, 1.0f, 0.65f);
            }
            immediate.draw(layer);
        }
    }
}
