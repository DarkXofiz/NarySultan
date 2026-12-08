package narysultan.fabric.mixin;

import net.minecraft.client.MinecraftClient;
import narysultan.fabric.event.EventBus;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.module.misc.FastPlace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Shadow private int itemUseCooldown;

    @Inject(method = "getWindowTitle", at = @At("HEAD"), cancellable = true)
    private void onGetWindowTitle(CallbackInfoReturnable<String> cir) {
        MinecraftClient self = (MinecraftClient) (Object) this;
        String user = self.getSession() != null ? self.getSession().getUsername() : null;
        cir.setReturnValue(user != null && !user.isEmpty() ? "Narysultan client (" + user + ")" : "Narysultan client");
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTickHead(CallbackInfo ci) {
        MinecraftClient self = (MinecraftClient) (Object) this;
        if (self.options != null) {
            double g = self.options.getGamma().getValue();
            if (g > 1.0 || g < 0.0) {
                self.options.getGamma().setValue(1.0);
            }
        }
        FastPlace fp = ModuleManager.getInstance().get(FastPlace.class);
        if (fp != null && fp.isEnabled()) {
            this.itemUseCooldown = 0;
        }
        EventBus.post(new TickEvent());
    }
}
