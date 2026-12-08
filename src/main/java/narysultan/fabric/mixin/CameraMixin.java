package narysultan.fabric.mixin;

import net.minecraft.client.render.Camera;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.module.visual.ThirdPerson;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class CameraMixin {
    @Inject(method = "clipToSpace", at = @At("HEAD"), cancellable = true)
    private void onClipToSpace(float desiredCameraDistance, CallbackInfoReturnable<Float> cir) {
        ThirdPerson tp = ModuleManager.getInstance().get(ThirdPerson.class);
        if (tp != null && tp.isEnabled()) {
            cir.setReturnValue(tp.distance.getFloat());
        }
    }
}
