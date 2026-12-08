package narysultan.fabric.module.misc;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;

@ModuleInfo(name = "PartyPoint", category = Category.MISC)
public class PartyPoint extends Module {
    public final BooleanSetting shareCoords = register(new BooleanSetting("ShareCoords", true));
}
