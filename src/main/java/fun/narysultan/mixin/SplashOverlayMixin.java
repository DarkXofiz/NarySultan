package fun.narysultan.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fun.narysultan.NaryLogo;
import java.util.function.Function;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SplashOverlay.class)
public abstract class SplashOverlayMixin {
    // {x, y, phase}: star positions relative to the logo centre, in source-image pixels
    private static final double[][] NARY_STARS = {{120.0, -152.0, 0.0}, {-170.0, -6.0, 2.1}, {104.0, 81.0, 4.2}};

    @WrapOperation(
        method = "render",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Ljava/util/function/Function;Lnet/minecraft/util/Identifier;IIFFIIIIIII)V")
    )
    private void narysultan$drawLogo(DrawContext ctx, Function<Identifier, RenderLayer> layers, Identifier id,
                                     int x, int y, float u, float v, int w, int h,
                                     int rw, int rh, int tw, int th, int color, Operation<Void> original) {
        if (!NaryLogo.ensure()) {
            original.call(ctx, layers, id, x, y, u, v, w, h, rw, rh, tw, th, color);
            return;
        }
        if (u > 0.0f) {
            return; // vanilla draws the logo in two halves; we draw it whole on the first call
        }

        double pulse = 0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 520.0);
        float scale = (float) (1.0 + 0.035 * pulse);
        int nw = Math.round(w * 2 * scale);
        int nh = Math.round(h * scale);
        int cx = x + w;
        int cy = y + h / 2;
        int nx = cx - nw / 2;
        int ny = cy - nh / 2;

        int baseAlpha = (color >>> 24) & 0xFF;
        int alpha = Math.round(baseAlpha * (float) (0.86 + 0.14 * pulse));
        original.call(ctx, layers, NaryLogo.ID, nx, ny, 0.0f, 0.0f, nw, nh, 1024, 256, 1024, 256,
                (alpha << 24) | 0xFFFFFF);

        long now = System.currentTimeMillis();
        for (double[] star : NARY_STARS) {
            double tw2 = 0.5 + 0.5 * Math.sin(now / 330.0 + star[2]);
            int sx = cx + (int) Math.round(star[0] * nh * 0.0021144);
            int sy = cy + (int) Math.round(star[1] * nh * 0.0021144);
            int arm = 2 + (int) Math.round(tw2 * (nh / 22.0));
            int sa = (int) Math.round(baseAlpha * tw2);
            int col = (sa << 24) | (225 << 16) | (232 << 8) | 255;
            ctx.fill(sx - arm, sy, sx + arm + 1, sy + 1, col);
            ctx.fill(sx, sy - arm, sx + 1, sy + arm + 1, col);
        }
    }
}
