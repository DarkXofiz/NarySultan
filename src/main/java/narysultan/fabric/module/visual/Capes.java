package narysultan.fabric.module.visual;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.ModeSetting;

@ModuleInfo(name = "Capes", category = Category.VISUAL, hidden = true)
public class Capes extends Module {
    public final ModeSetting style = addSetting(new ModeSetting("Style", "Narysultan", "Narysultan", "Premium", "Halloween", "NewYear"));

    public Capes() {
        setEnabled(true);
    }
}
