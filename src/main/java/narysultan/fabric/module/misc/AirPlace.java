package narysultan.fabric.module.misc;

import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "AirPlace", category = Category.MISC)
public class AirPlace extends Module {
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.interactionManager == null || mc.crosshairTarget == null) return;
        if (mc.options.useKey.isPressed() && mc.crosshairTarget.getType() == HitResult.Type.MISS) {
            BlockHitResult bhr = (BlockHitResult) mc.player.raycast(4.5, 1.0f, false);
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, bhr);
        }
    }
}
