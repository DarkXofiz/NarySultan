package narysultan.fabric.module.misc;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;

@ModuleInfo(name = "HolyWorldHelper", category = Category.MISC)
public class HolyWorldHelper extends Module {
    public final BooleanSetting trapHelper = register(new BooleanSetting("TrapKey", true));
    public final BooleanSetting timerAlert = register(new BooleanSetting("EventTimer", true));
}
