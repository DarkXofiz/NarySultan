package narysultan.fabric.module.movement;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.ModeSetting;
import narysultan.fabric.setting.SliderSetting;
import narysultan.fabric.util.MoveUtil;

@ModuleInfo(name = "Speed", category = Category.MOVEMENT)
public class Speed extends Module {
    public final ModeSetting mode = addSetting(new ModeSetting("Mode", "Strafe", "Strafe", "Vanilla"));
    public final SliderSetting speed = addSetting(new SliderSetting("Speed", 0.35, 0.2, 1.5, 0.05));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || !MoveUtil.isMoving()) return;
        if (mode.is("Vanilla")) {
            MoveUtil.setSpeed(speed.getValue());
        } else {
            if (mc.player.isOnGround()) {
                mc.player.jump();
            }
            MoveUtil.setSpeed(Math.max(MoveUtil.getSpeed(), 0.28));
        }
    }
}
