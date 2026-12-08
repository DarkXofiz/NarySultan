package narysultan.fabric.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.module.visual.ShulkerPreview;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public class HandledScreenMixin {
    @Shadow @Nullable protected Slot focusedSlot;

    @Inject(method = "render", at = @At("TAIL"))
    private void onRenderTail(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ShulkerPreview sp = ModuleManager.getInstance().get(ShulkerPreview.class);
        if (sp != null && sp.isEnabled() && focusedSlot != null && focusedSlot.hasStack()) {
            sp.renderPreview(context, focusedSlot.getStack(), mouseX, mouseY);
        }
    }
}
