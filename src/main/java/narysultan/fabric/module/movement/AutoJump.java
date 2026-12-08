package narysultan.fabric.module.movement;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "AutoJump", category = Category.MOVEMENT)
public class AutoJump extends Module {
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player != null && mc.player.isOnGround() && !mc.options.jumpKey.isPressed()) {
            mc.player.jump();
        }
    }
}
