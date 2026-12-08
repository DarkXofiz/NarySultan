package narysultan.fabric.module.movement;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;
import narysultan.fabric.setting.SliderSetting;
import narysultan.fabric.util.MoveUtil;

@ModuleInfo(name = "Strafe", category = Category.MOVEMENT)
public class Strafe extends Module {
    public final BooleanSetting damageBoost = addSetting(new BooleanSetting("DamageBoost", false));
    public final SliderSetting damageSpeed = addSetting(new SliderSetting("DamageSpeed", 0.4, 0.3, 1.0, 0.1).visibleIf(damageBoost::isEnabled));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || !MoveUtil.isMoving()) return;
        double base = MoveUtil.getSpeed();
        if (damageBoost.isEnabled() && mc.player.hurtTime > 0) {
            base = Math.max(base, damageSpeed.getValue());
        }
        MoveUtil.setSpeed(base);
    }
}
