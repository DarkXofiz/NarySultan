package narysultan.fabric.module.misc;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.setting.BooleanSetting;

@ModuleInfo(name = "StreamerMode", category = Category.MISC)
public class StreamerMode extends Module {
    public final BooleanSetting hideName = register(new BooleanSetting("HideName", true));
    public final BooleanSetting hideFriends = register(new BooleanSetting("HideFriends", true));

    public static String filter(String input) {
        if (input == null || input.isEmpty()) return input;
        StreamerMode sm = ModuleManager.getInstance().get(StreamerMode.class);
        if (sm == null || !sm.isEnabled() || !sm.hideName.isEnabled()) return input;
        if (mc.getSession() != null) {
            String name = mc.getSession().getUsername();
            if (name != null && !name.isEmpty()) {
                return input.replace(name, "Narysultan");
            }
        }
        return input;
    }
}
