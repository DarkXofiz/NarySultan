package narysultan.fabric.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.module.visual.SwordAnimations;
import narysultan.fabric.module.visual.ViewModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void onRenderFirstPersonItem(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                         float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                                         OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        ViewModel vm = ModuleManager.getInstance().get(ViewModel.class);
        if (vm != null && vm.isEnabled()) {
            vm.applyTransform(matrices, hand == Hand.MAIN_HAND);
        }
        SwordAnimations sa = ModuleManager.getInstance().get(SwordAnimations.class);
        if (sa != null && sa.isEnabled() && hand == Hand.MAIN_HAND && swingProgress > 0.0f) {
            sa.applySwing(matrices, swingProgress);
        }
    }
}
