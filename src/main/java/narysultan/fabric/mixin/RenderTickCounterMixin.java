package narysultan.fabric.mixin;

import net.minecraft.client.render.RenderTickCounter;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.module.movement.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderTickCounter.Dynamic.class)
public class RenderTickCounterMixin {
    @Shadow private float dynamicDeltaTicks;

    @Inject(method = "beginRenderTick(J)I", at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/RenderTickCounter$Dynamic;dynamicDeltaTicks:F", shift = At.Shift.AFTER, ordinal = 0))
    private void onBeginRenderTick(long timeMillis, CallbackInfoReturnable<Integer> cir) {
        Timer timer = ModuleManager.getInstance().get(Timer.class);
        if (timer != null && timer.isEnabled()) {
            this.dynamicDeltaTicks *= timer.speed.getFloat();
        }
    }
}
