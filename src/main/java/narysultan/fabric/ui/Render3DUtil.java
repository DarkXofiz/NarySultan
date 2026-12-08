package narysultan.fabric.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class Render3DUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private Render3DUtil() {}

    public static void drawBoxOutline(MatrixStack matrices, Box box, int argb) {
        Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
        Box b = box.offset(-cam.x, -cam.y, -cam.z);
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float a = ((argb >>> 24) & 0xFF) / 255.0f;
        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float bl = (argb & 0xFF) / 255.0f;

        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        RenderLayer layer = RenderLayers.lines();
        VertexConsumer buf = immediate.getBuffer(layer);

        line(buf, mat, b.minX, b.minY, b.minZ, b.maxX, b.minY, b.minZ, r, g, bl, a, 1.5f);
        line(buf, mat, b.maxX, b.minY, b.minZ, b.maxX, b.minY, b.maxZ, r, g, bl, a, 1.5f);
        line(buf, mat, b.maxX, b.minY, b.maxZ, b.minX, b.minY, b.maxZ, r, g, bl, a, 1.5f);
        line(buf, mat, b.minX, b.minY, b.maxZ, b.minX, b.minY, b.minZ, r, g, bl, a, 1.5f);

        line(buf, mat, b.minX, b.maxY, b.minZ, b.maxX, b.maxY, b.minZ, r, g, bl, a, 1.5f);
        line(buf, mat, b.maxX, b.maxY, b.minZ, b.maxX, b.maxY, b.maxZ, r, g, bl, a, 1.5f);
        line(buf, mat, b.maxX, b.maxY, b.maxZ, b.minX, b.maxY, b.maxZ, r, g, bl, a, 1.5f);
        line(buf, mat, b.minX, b.maxY, b.maxZ, b.minX, b.maxY, b.minZ, r, g, bl, a, 1.5f);

        line(buf, mat, b.minX, b.minY, b.minZ, b.minX, b.maxY, b.minZ, r, g, bl, a, 1.5f);
        line(buf, mat, b.maxX, b.minY, b.minZ, b.maxX, b.maxY, b.minZ, r, g, bl, a, 1.5f);
        line(buf, mat, b.maxX, b.minY, b.maxZ, b.maxX, b.maxY, b.maxZ, r, g, bl, a, 1.5f);
        line(buf, mat, b.minX, b.minY, b.maxZ, b.minX, b.maxY, b.maxZ, r, g, bl, a, 1.5f);

        immediate.draw(layer);
    }

    public static void drawCircle(MatrixStack matrices, Vec3d worldPos, float radius, int argb) {
        Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float cx = (float) (worldPos.x - cam.x);
        float cy = (float) (worldPos.y - cam.y);
        float cz = (float) (worldPos.z - cam.z);
        float a = ((argb >>> 24) & 0xFF) / 255.0f;
        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float bl = (argb & 0xFF) / 255.0f;

        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        RenderLayer layer = RenderLayers.lines();
        VertexConsumer buf = immediate.getBuffer(layer);

        for (int i = 0; i < 48; i++) {
            double ang1 = (Math.PI * 2.0 * i) / 48.0;
            double ang2 = (Math.PI * 2.0 * (i + 1)) / 48.0;
            line(buf, mat,
                    cx + Math.cos(ang1) * radius, cy, cz + Math.sin(ang1) * radius,
                    cx + Math.cos(ang2) * radius, cy, cz + Math.sin(ang2) * radius,
                    r, g, bl, a, 2.0f);
        }
        immediate.draw(layer);
    }

    public static void drawCircle(Vec3d worldPos, float radius, int argb) {
        drawCircle(new MatrixStack(), worldPos, radius, argb);
    }

    public static void drawLine(MatrixStack matrices, Vec3d aPos, Vec3d bPos, int argb, float width) {
        Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float a = ((argb >>> 24) & 0xFF) / 255.0f;
        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float bl = (argb & 0xFF) / 255.0f;

        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        RenderLayer layer = RenderLayers.lines();
        VertexConsumer buf = immediate.getBuffer(layer);
        line(buf, mat, aPos.x - cam.x, aPos.y - cam.y, aPos.z - cam.z, bPos.x - cam.x, bPos.y - cam.y, bPos.z - cam.z, r, g, bl, a, width);
        immediate.draw(layer);
    }

    public static void drawLine(Vec3d aPos, Vec3d bPos, int argb, float width) {
        drawLine(new MatrixStack(), aPos, bPos, argb, width);
    }

    public static void drawBillboardTexture(MatrixStack matrices, Identifier tex, Vec3d worldPos, float size, float angleDeg, int argb) {
        Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
        float a = ((argb >>> 24) & 0xFF) / 255.0f;
        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;

        matrices.push();
        matrices.translate(worldPos.x - cam.x, worldPos.y - cam.y, worldPos.z - cam.z);
        matrices.multiply(mc.gameRenderer.getCamera().getRotation());
        if (angleDeg != 0.0f) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angleDeg));
        }
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float hs = size * 0.5f;

        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        RenderLayer layer = RenderLayers.entityTranslucentEmissive(tex);
        VertexConsumer buf = immediate.getBuffer(layer);
        buf.vertex(mat, -hs, hs, 0.0f).color(r, g, b, a).texture(0.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(0f, 0f, 1f);
        buf.vertex(mat, hs, hs, 0.0f).color(r, g, b, a).texture(1.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(0f, 0f, 1f);
        buf.vertex(mat, hs, -hs, 0.0f).color(r, g, b, a).texture(1.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(0f, 0f, 1f);
        buf.vertex(mat, -hs, -hs, 0.0f).color(r, g, b, a).texture(0.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(0f, 0f, 1f);
        immediate.draw(layer);

        matrices.pop();
    }

    public static void line(VertexConsumer buf, Matrix4f mat, double x1, double y1, double z1, double x2, double y2, double z2, float r, float g, float b, float a, float width) {
        float dx = (float) (x2 - x1);
        float dy = (float) (y2 - y1);
        float dz = (float) (z2 - z1);
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1e-6f) len = 1.0f;
        float nx = dx / len, ny = dy / len, nz = dz / len;
        buf.vertex(mat, (float) x1, (float) y1, (float) z1).color(r, g, b, a).normal(nx, ny, nz).lineWidth(width);
        buf.vertex(mat, (float) x2, (float) y2, (float) z2).color(r, g, b, a).normal(nx, ny, nz).lineWidth(width);
    }
}
