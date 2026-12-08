package narysultan.fabric.module.player;

import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.util.InventoryUtil;

@ModuleInfo(name = "AutoInvisible", category = Category.PLAYER)
public class AutoInvisible extends Module {
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.interactionManager == null) return;
        if (!mc.player.isInvisible()) {
            int slot = InventoryUtil.findItemInHotbar(Items.POTION);
            if (slot != -1 && mc.player.age % 40 == 0) {
                int prev = mc.player.getInventory().getSelectedSlot();
                mc.player.getInventory().setSelectedSlot(slot);
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                mc.player.getInventory().setSelectedSlot(prev);
            }
        }
    }
}
