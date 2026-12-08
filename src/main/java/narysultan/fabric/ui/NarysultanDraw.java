package narysultan.fabric.ui;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public final class NarysultanDraw {
    private NarysultanDraw() {}

    public static void roundedRect(DrawContext ctx, float x, float y, float w, float h, float r, int color) {
        if (w <= 0 || h <= 0 || ((color >>> 24) & 0xFF) == 0) return;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x, y);
        ctx.getMatrices().scale(0.5f, 0.5f);

        int iw = Math.max(1, Math.round(w * 2.0f));
        int ih = Math.max(1, Math.round(h * 2.0f));
        int ir = Math.min(Math.round(r * 2.0f), Math.min(iw, ih) / 2);
        if (ir <= 1) {
            ctx.fill(0, 0, iw, ih, color);
        } else {
            ctx.fill(0, ir, iw, ih - ir, color);
            for (int dy = 0; dy < ir; dy++) {
                double dist = ir - dy - 0.5;
                int inset = (int) Math.floor(ir - Math.sqrt(Math.max(0.0, ir * ir - dist * dist)));
                ctx.fill(inset, dy, iw - inset, dy + 1, color);
                ctx.fill(inset, ih - 1 - dy, iw - inset, ih - dy, color);
            }
        }

        ctx.getMatrices().popMatrix();
    }

    public static void roundedRectBorder(DrawContext ctx, float x, float y, float w, float h, float r, float border, int fillColor, int borderColor) {
        if (w <= 0 || h <= 0) return;
        boolean hasFill = ((fillColor >>> 24) & 0xFF) != 0;
        boolean hasBorder = ((borderColor >>> 24) & 0xFF) != 0;

        if (hasFill) {
            roundedRect(ctx, x, y, w, h, r, fillColor);
        }
        if (!hasBorder) return;

        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x, y);
        ctx.getMatrices().scale(0.5f, 0.5f);

        int iw = Math.max(1, Math.round(w * 2.0f));
        int ih = Math.max(1, Math.round(h * 2.0f));
        int ir = Math.min(Math.round(r * 2.0f), Math.min(iw, ih) / 2);
        int b = Math.max(1, Math.round(border * 2.0f));

        if (ir <= 1) {
            ctx.fill(0, 0, iw, b, borderColor);
            ctx.fill(0, ih - b, iw, ih, borderColor);
            ctx.fill(0, b, b, ih - b, borderColor);
            ctx.fill(iw - b, b, iw, ih - b, borderColor);
        } else {
            ctx.fill(0, ir, b, ih - ir, borderColor);
            ctx.fill(iw - b, ir, iw, ih - ir, borderColor);
            for (int dy = 0; dy < ir; dy++) {
                double dist = ir - dy - 0.5;
                int inset = (int) Math.floor(ir - Math.sqrt(Math.max(0.0, ir * ir - dist * dist)));
                if (dy < b) {
                    ctx.fill(inset, dy, iw - inset, dy + 1, borderColor);
                    ctx.fill(inset, ih - 1 - dy, iw - inset, ih - dy, borderColor);
                } else {
                    int innerIr = Math.max(0, ir - b);
                    double innerDist = innerIr - (dy - b) - 0.5;
                    int innerInset = innerDist <= 0 ? inset + b : b + (int) Math.floor(innerIr - Math.sqrt(Math.max(0.0, innerIr * innerIr - innerDist * innerDist)));
                    int span = Math.max(b, innerInset - inset);
                    ctx.fill(inset, dy, inset + span, dy + 1, borderColor);
                    ctx.fill(iw - inset - span, dy, iw - inset, dy + 1, borderColor);
                    ctx.fill(inset, ih - 1 - dy, inset + span, ih - dy, borderColor);
                    ctx.fill(iw - inset - span, ih - 1 - dy, iw - inset, ih - dy, borderColor);
                }
            }
        }

        ctx.getMatrices().popMatrix();
    }

    public static void roundedGradientH(DrawContext ctx, float x, float y, float w, float h, float r, int c1, int c2) {
        if (w <= 0 || h <= 0) return;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x, y);
        ctx.getMatrices().scale(0.5f, 0.5f);

        int iw = Math.max(1, Math.round(w * 2.0f));
        int ih = Math.max(1, Math.round(h * 2.0f));
        int steps = Math.min(iw, 32);
        float stepW = (float) iw / steps;
        for (int i = 0; i < steps; i++) {
            float t = steps <= 1 ? 0.0f : (float) i / (steps - 1);
            int col = lerpColor(c1, c2, t);
            int x0 = Math.round(i * stepW);
            int x1 = Math.round((i + 1) * stepW);
            if (x1 > x0) {
                ctx.fill(x0, 0, x1, ih, col);
            }
        }

        ctx.getMatrices().popMatrix();
    }

    public static void roundedGradient4(DrawContext ctx, float x, float y, float w, float h, float r, int c0, int c1, int c2, int c3) {
        roundedGradientH(ctx, x, y, w, h, r, c0, c2);
    }

    public static void drawTintedTexture(DrawContext ctx, Identifier tex, float x, float y, float w, float h, int argb) {
        int ix = Math.round(x);
        int iy = Math.round(y);
        int iw = Math.max(1, Math.round(w));
        int ih = Math.max(1, Math.round(h));
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, tex, ix, iy, 0.0f, 0.0f, iw, ih, iw, ih, argb);
    }

    public static void drawTextureRegion(DrawContext ctx, Identifier tex, int x, int y, int w, int h, float u, float v, int regionW, int regionH, int texW, int texH) {
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, tex, x, y, u, v, w, h, regionW, regionH, texW, texH);
    }

    public static void scissorStart(DrawContext ctx, double x, double y, double w, double h) {
        int x1 = (int) Math.floor(x);
        int y1 = (int) Math.floor(y);
        int x2 = (int) Math.ceil(x + w);
        int y2 = (int) Math.ceil(y + h);
        ctx.enableScissor(x1, y1, x2, y2);
    }

    public static void scissorEnd(DrawContext ctx) {
        ctx.disableScissor();
    }

    private static int lerpColor(int c1, int c2, float t) {
        int a1 = (c1 >>> 24) & 0xFF, r1 = (c1 >>> 16) & 0xFF, g1 = (c1 >>> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >>> 24) & 0xFF, r2 = (c2 >>> 16) & 0xFF, g2 = (c2 >>> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = Math.round(a1 + (a2 - a1) * t);
        int r = Math.round(r1 + (r2 - r1) * t);
        int g = Math.round(g1 + (g2 - g1) * t);
        int b = Math.round(b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
