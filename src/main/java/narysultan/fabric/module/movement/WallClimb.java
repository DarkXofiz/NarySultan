package narysultan.fabric.module.movement;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "WallClimb", category = Category.MOVEMENT)
public class WallClimb extends Module {
    public final SliderSetting speed = addSetting(new SliderSetting("Speed", 0.25, 0.1, 0.6, 0.05));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player != null && mc.player.horizontalCollision) {
            mc.player.setVelocity(mc.player.getVelocity().x, speed.getValue(), mc.player.getVelocity().z);
        }
    }
}
