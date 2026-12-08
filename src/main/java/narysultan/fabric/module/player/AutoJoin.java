package narysultan.fabric.module.player;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "AutoJoin", category = Category.PLAYER)
public class AutoJoin extends Module {
    public final SliderSetting anarchy = addSetting(new SliderSetting("Anarchy", 1.0, 1.0, 20.0, 1.0));
    private int ticks;

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        if (ticks++ % 40 == 0 && mc.player.currentScreenHandler != null) {
            // Auto-join hub selector helper
        }
    }
}
