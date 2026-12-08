package narysultan.fabric.module.misc;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;

@ModuleInfo(name = "ChatHelper", category = Category.MISC)
public class ChatHelper extends Module {
    public final BooleanSetting antiSpam = register(new BooleanSetting("AntiSpam", true));
    public final BooleanSetting compact = register(new BooleanSetting("Compact", true));
}
