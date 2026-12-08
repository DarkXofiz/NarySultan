package narysultan.fabric.module.player;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "ItemScroller", category = Category.PLAYER)
public class ItemScroller extends Module {
    public final SliderSetting delay = register(new SliderSetting("Delay", 40.0, 0.0, 250.0, 10.0));
}
