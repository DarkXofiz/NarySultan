package narysultan.fabric.module.misc;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "TapeMouse", category = Category.MISC)
public class TapeMouse extends Module {
    public final SliderSetting delay = addSetting(new SliderSetting("Delay", 10.0, 1.0, 40.0, 1.0));
    private int ticks;

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        if (ticks++ >= delay.getInt()) {
            ticks = 0;
            mc.options.attackKey.setPressed(true);
        } else {
            mc.options.attackKey.setPressed(false);
        }
    }
}
