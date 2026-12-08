package narysultan.fabric.module.player;

import net.minecraft.item.ItemStack;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "AutoEat", category = Category.PLAYER)
public class AutoEat extends Module {
    public final SliderSetting hunger = addSetting(new SliderSetting("Hunger", 14.0, 1.0, 19.0, 1.0));
    private int prevSlot = -1;

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        if (mc.player.getHungerManager().getFoodLevel() <= hunger.getInt()) {
            int foodSlot = -1;
            for (int i = 0; i < 9; i++) {
                ItemStack st = mc.player.getInventory().getStack(i);
                if (st.contains(net.minecraft.component.DataComponentTypes.FOOD)) { foodSlot = i; break; }
            }
            if (foodSlot != -1) {
                if (prevSlot == -1) prevSlot = mc.player.getInventory().getSelectedSlot();
                mc.player.getInventory().setSelectedSlot(foodSlot);
                mc.options.useKey.setPressed(true);
            }
        } else if (prevSlot != -1) {
            mc.options.useKey.setPressed(false);
            mc.player.getInventory().setSelectedSlot(prevSlot);
            prevSlot = -1;
        }
    }
}
