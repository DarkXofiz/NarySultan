package narysultan.fabric.module.movement;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "Timer", category = Category.MOVEMENT)
public class Timer extends Module {
    public final SliderSetting speed = addSetting(new SliderSetting("Speed", 2.7, 0.1, 20.0, 0.1));
}
