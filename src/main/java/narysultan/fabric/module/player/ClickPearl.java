package narysultan.fabric.module.player;

import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.KeyEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BindSetting;
import narysultan.fabric.util.InventoryUtil;
import org.lwjgl.glfw.GLFW;

@ModuleInfo(name = "ClickPearl", category = Category.PLAYER)
public class ClickPearl extends Module {
    public final BindSetting throwKey = addSetting(new BindSetting("ThrowKey", GLFW.GLFW_KEY_C));

    @EventTarget
    public void onKey(KeyEvent event) {
        if (event.getAction() != GLFW.GLFW_PRESS || mc.player == null || mc.interactionManager == null) return;
        if (event.getKey() != throwKey.getKeyCode()) return;

        int slot = InventoryUtil.findItemInHotbar(Items.ENDER_PEARL);
        if (slot == -1) return;

        int prev = mc.player.getInventory().getSelectedSlot();
        mc.player.getInventory().setSelectedSlot(slot);
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        mc.player.swingHand(Hand.MAIN_HAND);
        mc.player.getInventory().setSelectedSlot(prev);
    }
}
