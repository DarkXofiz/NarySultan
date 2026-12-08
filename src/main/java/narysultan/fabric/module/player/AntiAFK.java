package narysultan.fabric.module.player;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "AntiAFK", category = Category.PLAYER)
public class AntiAFK extends Module {
    private int ticks;

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        ticks++;
        if (ticks % 100 == 0 && mc.player.isOnGround()) {
            mc.player.jump();
            mc.player.setYaw(mc.player.getYaw() + 15.0f);
        }
    }
}
