package narysultan.fabric.module.visual;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;

@ModuleInfo(name = "Removals", category = Category.VISUAL)
public class Removals extends Module {
    public final BooleanSetting hurtCam = addSetting(new BooleanSetting("HurtCam", true));
    public final BooleanSetting fireOverlay = addSetting(new BooleanSetting("Fire", true));
}
