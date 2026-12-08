package narysultan.fabric.module.movement;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;

@ModuleInfo(name = "Sprint", category = Category.MOVEMENT)
public class Sprint extends Module {
    public final BooleanSetting keepSprint = addSetting(new BooleanSetting("KeepSprint", true));
    public final BooleanSetting ignoreHunger = addSetting(new BooleanSetting("IgnoreHunger", false));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        if (mc.player.forwardSpeed > 0.0f && !mc.player.horizontalCollision && !mc.player.isSneaking()) {
            if (ignoreHunger.isEnabled() || mc.player.getHungerManager().getFoodLevel() > 6 || mc.player.getAbilities().allowFlying) {
                mc.player.setSprinting(true);
            }
        }
    }
}
