package narysultan.fabric.module.visual;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "Ambience", category = Category.VISUAL)
public class Ambience extends Module {
    public final SliderSetting time = addSetting(new SliderSetting("Time", 18000.0, 0.0, 24000.0, 500.0));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.world != null) {
            mc.world.setTime(mc.world.getTime(), time.getInt(), false);
        }
    }
}
