package narysultan.fabric.module.misc;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "AutoLeave", category = Category.MISC)
public class AutoLeave extends Module {
    public final SliderSetting health = addSetting(new SliderSetting("Health", 6.0, 1.0, 18.0, 0.5));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (mc.player.getHealth() <= health.getFloat()) {
            mc.world.disconnect(net.minecraft.text.Text.literal("AutoLeave"));
            setEnabled(false);
        }
    }
}
