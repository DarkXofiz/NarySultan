package narysultan.fabric.module.visual;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "ExtendedTab", category = Category.VISUAL)
public class ExtendedTab extends Module {
    public final SliderSetting limit = register(new SliderSetting("Limit", 250, 80, 500, 10));
}
