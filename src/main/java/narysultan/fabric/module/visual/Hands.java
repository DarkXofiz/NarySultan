package narysultan.fabric.module.visual;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "Hands", category = Category.VISUAL)
public class Hands extends Module {
    public final SliderSetting red = register(new SliderSetting("Red", 0.0, 0.0, 1.0, 0.05));
    public final SliderSetting green = register(new SliderSetting("Green", 0.85, 0.0, 1.0, 0.05));
    public final SliderSetting blue = register(new SliderSetting("Blue", 1.0, 0.0, 1.0, 0.05));
    public final SliderSetting alpha = register(new SliderSetting("Alpha", 0.65, 0.1, 1.0, 0.05));
}
