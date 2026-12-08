package narysultan.fabric.module.visual;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "ItemPhysics", category = Category.VISUAL)
public class ItemPhysics extends Module {
    public final SliderSetting scale = register(new SliderSetting("Scale", 1.0, 0.5, 2.0, 0.1));
}
