package narysultan.fabric.module.misc;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;

@ModuleInfo(name = "IRC", category = Category.MISC)
public class IRC extends Module {
    public final BooleanSetting showPrefix = register(new BooleanSetting("ShowPrefix", true));
}
