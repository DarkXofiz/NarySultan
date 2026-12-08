package narysultan.fabric.module.movement;

import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PushEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;

@ModuleInfo(name = "NoPush", category = Category.MOVEMENT)
public class NoPush extends Module {
    public final BooleanSetting entities = addSetting(new BooleanSetting("Entities", true));
    public final BooleanSetting water = addSetting(new BooleanSetting("Water", true));

    @EventTarget
    public void onPush(PushEvent event) {
        if (event.getType() == PushEvent.Type.ENTITY && entities.isEnabled()) {
            event.cancel();
        } else if (event.getType() == PushEvent.Type.WATER && water.isEnabled()) {
            event.cancel();
        }
    }
}
