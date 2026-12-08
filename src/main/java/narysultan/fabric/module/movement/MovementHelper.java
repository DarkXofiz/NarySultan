package narysultan.fabric.module.movement;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;

@ModuleInfo(name = "MovementHelper", category = Category.MOVEMENT)
public class MovementHelper extends Module {
    public final BooleanSetting safeWalk = addSetting(new BooleanSetting("SafeWalk", true));
    public final BooleanSetting autoJumpWater = addSetting(new BooleanSetting("AutoJumpWater", true));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        if (autoJumpWater.isEnabled() && (mc.player.isTouchingWater() || mc.player.isInLava())) {
            mc.options.jumpKey.setPressed(true);
        }
    }
}
