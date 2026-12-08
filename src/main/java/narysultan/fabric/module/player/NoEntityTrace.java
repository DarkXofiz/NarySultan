package narysultan.fabric.module.player;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;

@ModuleInfo(name = "NoEntityTrace", category = Category.PLAYER)
public class NoEntityTrace extends Module {
    public final BooleanSetting pickaxeOnly = register(new BooleanSetting("PickaxeOnly", true));
}
