package narysultan.fabric.module.misc;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;

@ModuleInfo(name = "ReallyWorldHelper", category = Category.MISC)
public class ReallyWorldHelper extends Module {
    public final BooleanSetting disorientKey = register(new BooleanSetting("DisorientKey", true));
    public final BooleanSetting trapKey = register(new BooleanSetting("TrapKey", true));
}
