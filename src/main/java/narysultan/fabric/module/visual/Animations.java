package narysultan.fabric.module.visual;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "Animations", category = Category.VISUAL, premium = true)
public class Animations extends Module {
    public final SliderSetting speed = addSetting(new SliderSetting("Speed", 1.0, 0.2, 3.0, 0.1));
}
