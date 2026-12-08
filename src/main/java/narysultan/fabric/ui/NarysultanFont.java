package narysultan.fabric.ui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;

public final class NarysultanFont {
    private static final int ATLAS_SIZE = 1024;
    private static final int FIRST_CHAR = 32;
    private static final int LAST_CHAR = 255;
    private static final float SUPERSAMPLE = 3.0f;

    private static NarysultanFont sfRegular6;
    private static NarysultanFont sfRegular7;
    private static NarysultanFont sfRegular85;
    private static NarysultanFont sfMedium65;
    private static NarysultanFont sfMedium75;
    private static NarysultanFont sfMedium9;
    private static NarysultanFont sfMedium12;
    private static NarysultanFont sfSemibold85;
    private static NarysultanFont icons8;
    private static NarysultanFont icons18;

    private final Identifier textureId;
    private final int[] charX = new int[256];
    private final int[] charY = new int[256];
    private final int[] charW = new int[256];
    private final int charH;
    private final float scale = 1.0f / SUPERSAMPLE;

    private NarysultanFont(String resourcePath, float sizePx) throws Exception {
        InputStream is = NarysultanFont.class.getClassLoader().getResourceAsStream(resourcePath);
        if (is == null) throw new IllegalStateException("Missing font: " + resourcePath);
        Font base = Font.createFont(Font.TRUETYPE_FONT, is).deriveFont(Font.PLAIN, sizePx * SUPERSAMPLE);

        BufferedImage img = new BufferedImage(ATLAS_SIZE, ATLAS_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setFont(base);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setColor(Color.WHITE);

        FontMetrics fm = g.getFontMetrics();
        int ascent = fm.getAscent();
        int descent = fm.getDescent();
        this.charH = ascent + descent + 4;
        int x = 6, y = 6;
        for (int c = FIRST_CHAR; c <= LAST_CHAR; c++) {
            String s = String.valueOf((char) c);
            int w = Math.max(1, fm.stringWidth(s));
            if (x + w + 12 >= ATLAS_SIZE) {
                x = 6;
                y += charH + 10;
            }
            if (y + charH + 6 >= ATLAS_SIZE) break;
            g.drawString(s, x, y + ascent);
            charX[c] = x;
            charY[c] = y;
            charW[c] = w;
            x += w + 12;
        }
        g.dispose();

        NativeImage nativeImg = new NativeImage(ATLAS_SIZE, ATLAS_SIZE, false);
        for (int py = 0; py < ATLAS_SIZE; py++) {
            for (int px = 0; px < ATLAS_SIZE; px++) {
                nativeImg.setColorArgb(px, py, img.getRGB(px, py));
            }
        }
        String texName = "dynamic_font_" + Math.abs((resourcePath + "_" + sizePx).hashCode());
        NativeImageBackedTexture tex = new NativeImageBackedTexture(() -> texName, nativeImg) {
            @Override
            public GpuSampler getSampler() {
                return RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            }
        };
        this.textureId = Identifier.of("narysultan-client", texName);
        MinecraftClient.getInstance().getTextureManager().registerTexture(this.textureId, tex);
    }

    private static NarysultanFont load(String path, float size) {
        try { return new NarysultanFont(path, size); }
        catch (Throwable ignored) { return null; }
    }

    public static NarysultanFont regular6() {
        if (sfRegular6 == null) sfRegular6 = load("assets/narysultan-client/fonts/sf_regular.ttf", 6.0f);
        return sfRegular6;
    }

    public static NarysultanFont regular7() {
        if (sfRegular7 == null) sfRegular7 = load("assets/narysultan-client/fonts/sf_regular.ttf", 7.0f);
        return sfRegular7;
    }

    public static NarysultanFont regular85() {
        if (sfRegular85 == null) sfRegular85 = load("assets/narysultan-client/fonts/sf_regular.ttf", 8.5f);
        return sfRegular85;
    }

    public static NarysultanFont medium65() {
        if (sfMedium65 == null) sfMedium65 = load("assets/narysultan-client/fonts/sf_medium.ttf", 6.5f);
        return sfMedium65;
    }

    public static NarysultanFont medium75() {
        if (sfMedium75 == null) sfMedium75 = load("assets/narysultan-client/fonts/sf_medium.ttf", 7.5f);
        return sfMedium75;
    }

    public static NarysultanFont medium() {
        if (sfMedium9 == null) sfMedium9 = load("assets/narysultan-client/fonts/sf_medium.ttf", 8.5f);
        return sfMedium9;
    }

    public static NarysultanFont medium12() {
        if (sfMedium12 == null) sfMedium12 = load("assets/narysultan-client/fonts/sf_medium.ttf", 12.0f);
        return sfMedium12;
    }

    public static NarysultanFont semibold() {
        if (sfSemibold85 == null) sfSemibold85 = load("assets/narysultan-client/fonts/sf_semibold.ttf", 9.0f);
        return sfSemibold85;
    }

    public static NarysultanFont icons8() {
        if (icons8 == null) icons8 = load("assets/narysultan-client/fonts/icons.ttf", 8.0f);
        return icons8;
    }

    public static NarysultanFont icons18() {
        if (icons18 == null) icons18 = load("assets/narysultan-client/fonts/icons.ttf", 18.0f);
        return icons18;
    }

    public static void draw(DrawContext ctx, NarysultanFont font, String text, float x, float y, int color) {
        if (text == null || text.isEmpty()) return;
        if (font == null) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null && mc.textRenderer != null) {
                ctx.drawText(mc.textRenderer, text, Math.round(x), Math.round(y), color, false);
            }
            return;
        }
        font.renderString(ctx, text, x, y, color);
    }

    public static void draw3D(MatrixStack matrices, NarysultanFont font, String text, float x, float y, int color) {
        if (text == null || text.isEmpty()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.textRenderer == null) return;
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        mc.textRenderer.draw(text, x, y, color, false, matrices.peek().getPositionMatrix(), immediate, TextRenderer.TextLayerType.SEE_THROUGH, 0, 0xF000F0);
        immediate.draw();
    }

    public static void drawCentered(DrawContext ctx, NarysultanFont font, String text, float centerX, float y, int color) {
        if (text == null || text.isEmpty()) return;
        int w = width(font, text);
        draw(ctx, font, text, centerX - w * 0.5f, y, color);
    }

    public static int width(NarysultanFont font, String text) {
        if (text == null || text.isEmpty()) return 0;
        if (font == null) {
            MinecraftClient mc = MinecraftClient.getInstance();
            return (mc != null && mc.textRenderer != null) ? mc.textRenderer.getWidth(text) : text.length() * 5;
        }
        return font.getStringWidth(text);
    }

    public int getStringWidth(String text) {
        float w = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\u00a7' && i + 1 < text.length()) { i++; continue; }
            if (c >= FIRST_CHAR && c <= LAST_CHAR) w += charW[c] * scale;
        }
        return Math.round(w);
    }

    private void renderString(DrawContext ctx, String text, float x, float y, int color) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x, y - 1.0f);
        ctx.getMatrices().scale(scale, scale);

        int cx = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\u00a7' && i + 1 < text.length()) { i++; continue; }
            if (c < FIRST_CHAR || c > LAST_CHAR) continue;
            int w = charW[c];
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED, textureId, cx, 0,
                    (float) charX[c], (float) charY[c], w, charH, w, charH, ATLAS_SIZE, ATLAS_SIZE, color);
            cx += w;
        }

        ctx.getMatrices().popMatrix();
    }
}
