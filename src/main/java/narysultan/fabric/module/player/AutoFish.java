package narysultan.fabric.module.player;

import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "AutoFish", category = Category.PLAYER)
public class AutoFish extends Module {
    private int recastDelay;

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.interactionManager == null) return;
        if (mc.player.getMainHandStack().getItem() != Items.FISHING_ROD) return;

        if (recastDelay > 0) {
            recastDelay--;
            if (recastDelay == 0) {
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            }
            return;
        }

        if (mc.player.fishHook != null && mc.player.fishHook.getVelocity().y < -0.05) {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            recastDelay = 15;
        }
    }
}
