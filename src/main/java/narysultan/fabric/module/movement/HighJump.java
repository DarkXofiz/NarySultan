package narysultan.fabric.module.movement;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "HighJump", category = Category.MOVEMENT)
public class HighJump extends Module {
    public final SliderSetting height = addSetting(new SliderSetting("Height", 0.6, 0.42, 2.5, 0.05));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player != null && mc.player.isOnGround() && mc.options.jumpKey.isPressed()) {
            mc.player.setVelocity(mc.player.getVelocity().x, height.getValue(), mc.player.getVelocity().z);
        }
    }
}
