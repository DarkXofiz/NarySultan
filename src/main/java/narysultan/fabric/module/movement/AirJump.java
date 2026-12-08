package narysultan.fabric.module.movement;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "AirJump", category = Category.MOVEMENT)
public class AirJump extends Module {
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        mc.player.setOnGround(true);
    }
}
