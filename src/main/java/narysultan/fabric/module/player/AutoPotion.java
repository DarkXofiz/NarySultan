package narysultan.fabric.module.player;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "AutoPotion", category = Category.PLAYER)
public class AutoPotion extends Module {
    public final SliderSetting health = addSetting(new SliderSetting("Health", 10.0, 2.0, 18.0, 0.5));
    private int cooldown;

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.interactionManager == null) return;
        if (cooldown > 0) { cooldown--; return; }
        if (mc.player.getHealth() > health.getFloat()) return;

        for (int i = 0; i < 9; i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (st.getItem() == Items.SPLASH_POTION && st.contains(DataComponentTypes.POTION_CONTENTS)) {
                int prev = mc.player.getInventory().getSelectedSlot();
                float prevPitch = mc.player.getPitch();
                mc.player.setPitch(90.0f);
                mc.player.getInventory().setSelectedSlot(i);
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                mc.player.getInventory().setSelectedSlot(prev);
                mc.player.setPitch(prevPitch);
                cooldown = 15;
                return;
            }
        }
    }
}
