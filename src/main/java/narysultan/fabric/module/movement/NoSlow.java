package narysultan.fabric.module.movement;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.ModeSetting;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "NoSlow", category = Category.MOVEMENT)
public class NoSlow extends Module {
    public final ModeSetting mode = addSetting(new ModeSetting("Mode", "Vanilla", "Vanilla", "Matrix"));
    public final SliderSetting speed = addSetting(new SliderSetting("Speed", 1.0, 0.3, 1.0, 0.01));
}
