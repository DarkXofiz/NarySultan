package narysultan.fabric.module.visual;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "AspectRatio", category = Category.VISUAL)
public class AspectRatio extends Module {
    public final SliderSetting ratio = addSetting(new SliderSetting("Ratio", 1.78, 0.5, 2.5, 0.02));
}
