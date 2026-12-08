package narysultan.fabric.mixin;

import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.module.visual.AspectRatio;
import narysultan.fabric.module.visual.Removals;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void onBobView(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        Removals removals = ModuleManager.getInstance().get(Removals.class);
        if (removals != null && removals.isEnabled() && removals.hurtCam.isEnabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void onProjectionMatrix(float fovDegrees, CallbackInfoReturnable<Matrix4f> cir) {
        AspectRatio ar = ModuleManager.getInstance().get(AspectRatio.class);
        if (ar != null && ar.isEnabled()) {
            Matrix4f mat = new Matrix4f(cir.getReturnValue());
            mat.m00(mat.m00() / ar.ratio.getFloat());
            cir.setReturnValue(mat);
        }
    }
}
