package narysultan.fabric.module.misc;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "VoiceChat", category = Category.MISC)
public class VoiceChat extends Module {
    public final SliderSetting volume = register(new SliderSetting("Volume", 100.0, 0.0, 200.0, 5.0));
}
