package narysultan.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import narysultan.fabric.NaryLogo;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the Mojang loading screen with the MerySultan image and draws a real,
 * filling progress bar in the same spot the image designer placed it.
 */
@Mixin(SplashOverlay.class)
public abstract class SplashOverlayMixin {
    // progress bar rectangle inside splash_bg.png (source-image pixels)
    private static final int BAR_X0 = 502, BAR_Y0 = 729, BAR_X1 = 1164, BAR_Y1 = 757;

    @Shadow private float progress;

    /** Alpha of the current frame (vanilla fades the whole overlay out at the end). */
    private static int narysultan$alpha = 255;
    private static boolean narysultan$drewBg;

    @WrapOperation(
        method = "render",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIFFIIIIIII)V")
    )
    private void narysultan$drawLogo(DrawContext ctx, RenderPipeline pipeline, Identifier id,
                                     int x, int y, float u, float v, int w, int h,
                                     int rw, int rh, int tw, int th, int color, Operation<Void> original) {
        if (!NaryLogo.ensureBackground()) {
            narysultan$drewBg = false;
            original.call(ctx, pipeline, id, x, y, u, v, w, h, rw, rh, tw, th, color);
            return;
        }
        if (u > 0.0f) {
            return; // vanilla draws the logo in two halves; we draw our image once on the first call
        }

        narysultan$drewBg = true;
        narysultan$alpha = (color >>> 24) & 0xFF;

        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();
        float[] r = narysultan$cover(sw, sh);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, NaryLogo.BG_ID,
                Math.round(r[0]), Math.round(r[1]), 0.0f, 0.0f,
                Math.round(r[2]), Math.round(r[3]), Math.round(r[2]), Math.round(r[3]),
                (narysultan$alpha << 24) | 0xFFFFFF);
    }

    /** Replaces vanilla's white bar with a lavender one that matches the image. */
    @Inject(method = "renderProgressBar", at = @At("HEAD"), cancellable = true)
    private void narysultan$bar(CallbackInfo ci) {
        if (!narysultan$drewBg) return;
        ci.cancel();

        DrawContext ctx = narysultan$ctx();
        if (ctx == null) return;

        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();
        float[] r = narysultan$cover(sw, sh);
        float k = r[2] / NaryLogo.BG_W;
        int x0 = Math.round(r[0] + BAR_X0 * k);
        int x1 = Math.round(r[0] + BAR_X1 * k);
        int y0 = Math.round(r[1] + BAR_Y0 * k);
        int y1 = Math.round(r[1] + BAR_Y1 * k);

        int a = narysultan$alpha << 24;
        int border = a | 0xC2C5DC;
        ctx.fill(x0, y0, x1, y0 + 1, border);
        ctx.fill(x0, y1 - 1, x1, y1, border);
        ctx.fill(x0, y0, x0 + 1, y1, border);
        ctx.fill(x1 - 1, y0, x1, y1, border);

        int ix0 = x0 + 2, iy0 = y0 + 2, iy1 = y1 - 2;
        int innerW = (x1 - 2) - ix0;
        float p = Math.max(0.0f, Math.min(1.0f, this.progress));
        int fillW = Math.round(innerW * p);
        if (fillW > 0) {
            ctx.fillGradient(ix0, iy0, ix0 + fillW, iy1, a | 0xE9E6FF, a | 0xB4ACF5);
        }
    }

    /** DrawContext is not passed to the injector above, so remember the one used by the last draw call. */
    @Inject(method = "render", at = @At("HEAD"))
    private void narysultan$grab(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        narysultan$lastCtx = context;
    }

    private static DrawContext narysultan$lastCtx;

    private static DrawContext narysultan$ctx() {
        return narysultan$lastCtx;
    }

    /** {x, y, w, h} of the loading image scaled to cover the whole window, centred. */
    private static float[] narysultan$cover(int sw, int sh) {
        float scale = Math.max(sw / (float) NaryLogo.BG_W, sh / (float) NaryLogo.BG_H);
        float w = NaryLogo.BG_W * scale;
        float h = NaryLogo.BG_H * scale;
        return new float[]{(sw - w) / 2.0f, (sh - h) / 2.0f, w, h};
    }
}
