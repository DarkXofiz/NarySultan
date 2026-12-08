package narysultan.fabric.module.player;

import net.minecraft.item.Items;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;
import narysultan.fabric.util.InventoryUtil;

@ModuleInfo(name = "AutoEatGApple", category = Category.PLAYER)
public class AutoEatGApple extends Module {
    public final SliderSetting health = addSetting(new SliderSetting("Health", 12.0, 1.0, 20.0, 0.5));
    private int prevSlot = -1;

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        if (mc.player.getHealth() <= health.getFloat()) {
            int slot = InventoryUtil.findItemInHotbar(Items.GOLDEN_APPLE);
            if (slot == -1) slot = InventoryUtil.findItemInHotbar(Items.ENCHANTED_GOLDEN_APPLE);
            if (slot != -1) {
                if (prevSlot == -1) prevSlot = mc.player.getInventory().getSelectedSlot();
                mc.player.getInventory().setSelectedSlot(slot);
                mc.options.useKey.setPressed(true);
            }
        } else if (prevSlot != -1) {
            mc.options.useKey.setPressed(false);
            mc.player.getInventory().setSelectedSlot(prevSlot);
            prevSlot = -1;
        }
    }
}
