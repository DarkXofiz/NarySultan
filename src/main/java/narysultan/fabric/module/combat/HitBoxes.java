package narysultan.fabric.module.combat;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "HitBoxes", category = Category.COMBAT)
public class HitBoxes extends Module {
    public final SliderSetting size = addSetting(new SliderSetting("Size", 0.2, 0.0, 0.6, 0.05));
    public final BooleanSetting showSize = addSetting(new BooleanSetting("ShowSize", true));
}
