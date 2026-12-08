package narysultan.fabric.module.visual;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "ThirdPerson", category = Category.VISUAL)
public class ThirdPerson extends Module {
    public final SliderSetting distance = register(new SliderSetting("Distance", 4.0, 1.0, 12.0, 0.5));
    public final BooleanSetting throughWalls = register(new BooleanSetting("ThroughWalls", true));
}
