package narysultan.fabric.mixin;

import net.minecraft.client.Keyboard;
import net.minecraft.client.input.KeyInput;
import narysultan.fabric.event.EventBus;
import narysultan.fabric.event.impl.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardMixin {
    @Inject(method = "onKey", at = @At("HEAD"))
    private void onKeyPress(long window, int action, KeyInput input, CallbackInfo ci) {
        if (input != null) {
            EventBus.post(new KeyEvent(input.key(), input.scancode(), action, input.modifiers()));
        }
    }
}
