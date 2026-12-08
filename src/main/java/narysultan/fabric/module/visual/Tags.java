package narysultan.fabric.module.visual;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.Render3DEvent;
import narysultan.fabric.manager.FriendManager;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;
import narysultan.fabric.setting.SliderSetting;
import narysultan.fabric.ui.NarysultanFont;
import org.joml.Matrix4f;

@ModuleInfo(name = "Tags", category = Category.VISUAL)
public class Tags extends Module {
    public final SliderSetting scale = register(new SliderSetting("Scale", 1.0, 0.5, 2.5, 0.1));
    public final BooleanSetting showHealth = register(new BooleanSetting("Health", true));
    public final BooleanSetting showDistance = register(new BooleanSetting("Distance", true));
    public final BooleanSetting showArmor = register(new BooleanSetting("Show armor", true));

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (mc.world == null || mc.player == null) return;
        Camera cam = mc.gameRenderer.getCamera();
        Vec3d camPos = cam.getCameraPos();
        MatrixStack matrices = event.getMatrices();
        float td = event.getTickDelta();

        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            double x = p.lastX + (p.getX() - p.lastX) * td - camPos.x;
            double y = p.lastY + (p.getY() - p.lastY) * td - camPos.y + p.getHeight() + 0.45;
            double z = p.lastZ + (p.getZ() - p.lastZ) * td - camPos.z;

            boolean isFriend = FriendManager.getInstance().isFriend(p.getName().getString());
            StringBuilder sb = new StringBuilder();
            if (isFriend) sb.append("[F] ");
            sb.append(p.getName().getString());
            if (showHealth.isEnabled()) {
                sb.append(String.format(" %.1f HP", p.getHealth() + p.getAbsorptionAmount()));
            }
            if (showDistance.isEnabled()) {
                sb.append(String.format(" [%.0fm]", mc.player.distanceTo(p)));
            }
            String tag = sb.toString();
            float dist = Math.max(2.0f, mc.player.distanceTo(p));
            float s = 0.0028f * dist * scale.getFloat();

            matrices.push();
            matrices.translate(x, y, z);
            matrices.multiply(cam.getRotation());
            matrices.scale(-s, -s, s);

            int tw = mc.textRenderer.getWidth(tag);
            float bx = -tw * 0.5f - 5.0f;
            float by = -12.0f;
            float bw = tw + 10.0f;
            float bh = 15.0f;

            Matrix4f mat = matrices.peek().getPositionMatrix();
            VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
            RenderLayer layer = RenderLayers.debugQuads();
            VertexConsumer buf = immediate.getBuffer(layer);
            float r = 0.075f, g = 0.047f, b = 0.098f, a = 0.82f;
            buf.vertex(mat, bx, by + bh, 0.0f).color(r, g, b, a);
            buf.vertex(mat, bx + bw, by + bh, 0.0f).color(r, g, b, a);
            buf.vertex(mat, bx + bw, by, 0.0f).color(r, g, b, a);
            buf.vertex(mat, bx, by, 0.0f).color(r, g, b, a);
            immediate.draw(layer);

            int col = isFriend ? 0xFF55FF55 : 0xFFFFFFFF;
            NarysultanFont.draw3D(matrices, NarysultanFont.medium(), tag, -tw * 0.5f, -8.5f, col);

            matrices.pop();
        }
    }
}
