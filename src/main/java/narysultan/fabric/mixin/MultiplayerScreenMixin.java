package narysultan.fabric.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import narysultan.fabric.manager.ProxyManager;
import narysultan.fabric.ui.NarysultanProxyScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiplayerScreen.class)
public abstract class MultiplayerScreenMixin extends Screen {
    protected MultiplayerScreenMixin() {
        super(Text.literal("Multiplayer"));
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void onInitTail(CallbackInfo ci) {
        this.addDrawableChild(ButtonWidget.builder(
                        Text.literal("Proxy: " + ProxyManager.getDisplayStatus()),
                        btn -> MinecraftClient.getInstance().setScreen(new NarysultanProxyScreen((MultiplayerScreen) (Object) this)))
                .dimensions(this.width - 116, 6, 110, 20)
                .build());
    }
}
