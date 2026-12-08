package narysultan.fabric.module.player;

import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "FastExp", category = Category.PLAYER)
public class FastExp extends Module {
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player != null && mc.interactionManager != null && mc.options.useKey.isPressed()) {
            if (mc.player.getMainHandStack().getItem() == Items.EXPERIENCE_BOTTLE) {
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            }
        }
    }
}
