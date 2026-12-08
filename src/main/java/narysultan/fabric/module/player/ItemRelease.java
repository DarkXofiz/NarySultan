package narysultan.fabric.module.player;

import net.minecraft.item.BowItem;
import net.minecraft.util.Hand;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "ItemRelease", category = Category.PLAYER)
public class ItemRelease extends Module {
    public final SliderSetting bowDelay = addSetting(new SliderSetting("BowDelay", 4.0, 2.0, 20.0, 1.0));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.interactionManager == null) return;
        if (mc.player.isUsingItem() && mc.player.getActiveItem().getItem() instanceof BowItem) {
            if (mc.player.getItemUseTime() >= bowDelay.getInt()) {
                mc.interactionManager.stopUsingItem(mc.player);
            }
        }
    }
}
