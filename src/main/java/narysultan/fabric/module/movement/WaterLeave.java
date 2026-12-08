package narysultan.fabric.module.movement;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "WaterLeave", category = Category.MOVEMENT)
public class WaterLeave extends Module {
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player != null && (mc.player.isTouchingWater() || mc.player.isInLava())) {
            mc.player.setVelocity(mc.player.getVelocity().x, 0.42, mc.player.getVelocity().z);
        }
    }
}
