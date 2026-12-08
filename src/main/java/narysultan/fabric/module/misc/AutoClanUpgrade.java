package narysultan.fabric.module.misc;

import net.minecraft.util.Hand;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "AutoClanUpgrade", category = Category.MISC)
public class AutoClanUpgrade extends Module {
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player != null && mc.player.age % 10 == 0) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }
}
