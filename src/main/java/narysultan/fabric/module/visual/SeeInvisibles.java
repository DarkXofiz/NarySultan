package narysultan.fabric.module.visual;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "SeeInvisibles", category = Category.VISUAL)
public class SeeInvisibles extends Module {
    public final SliderSetting alpha = register(new SliderSetting("Alpha", 0.45, 0.1, 1.0, 0.05));
}
