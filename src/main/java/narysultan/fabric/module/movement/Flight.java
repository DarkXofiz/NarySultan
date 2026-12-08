package narysultan.fabric.module.movement;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.ModeSetting;
import narysultan.fabric.setting.SliderSetting;
import narysultan.fabric.util.MoveUtil;

@ModuleInfo(name = "Flight", category = Category.MOVEMENT)
public class Flight extends Module {
    public final ModeSetting mode = addSetting(new ModeSetting("Mode", "Vanilla", "Vanilla", "Glide"));
    public final SliderSetting speed = addSetting(new SliderSetting("Speed", 3.0, 0.1, 12.0, 0.1));

    @Override
    protected void onDisable() {
        if (mc.player != null && !mc.player.isCreative() && !mc.player.isSpectator()) {
            mc.player.getAbilities().flying = false;
        }
    }

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        if (mode.is("Glide")) {
            mc.player.setVelocity(mc.player.getVelocity().x, -0.03, mc.player.getVelocity().z);
            if (MoveUtil.isMoving()) MoveUtil.setSpeed(speed.getValue() * 0.2);
            return;
        }
        double vy = 0.0;
        if (mc.options.jumpKey.isPressed()) vy += speed.getValue() * 0.25;
        if (mc.options.sneakKey.isPressed()) vy -= speed.getValue() * 0.25;
        mc.player.setVelocity(0.0, vy, 0.0);
        if (MoveUtil.isMoving()) {
            MoveUtil.setSpeed(speed.getValue() * 0.25);
        }
    }
}
