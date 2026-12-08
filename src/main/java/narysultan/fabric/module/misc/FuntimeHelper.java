package narysultan.fabric.module.misc;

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

@ModuleInfo(name = "FuntimeHelper", category = Category.MISC)
public class FuntimeHelper extends Module {
    public final BindSetting disorientKey = addSetting(new BindSetting("DisorientKey", -1));
    public final BindSetting trapKey = addSetting(new BindSetting("TrapKey", -1));

    @EventTarget
    public void onKey(KeyEvent event) {
        if (event.getAction() != GLFW.GLFW_PRESS || mc.player == null || mc.interactionManager == null) return;
        if (event.getKey() == disorientKey.getKeyCode()) {
            useItem(InventoryUtil.findItemInHotbar(Items.ENDER_EYE));
        } else if (event.getKey() == trapKey.getKeyCode()) {
            useItem(InventoryUtil.findItemInHotbar(Items.NETHERITE_SCRAP));
        }
    }

    private void useItem(int slot) {
        if (slot == -1 || mc.player == null || mc.interactionManager == null) return;
        int prev = mc.player.getInventory().getSelectedSlot();
        mc.player.getInventory().setSelectedSlot(slot);
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        mc.player.getInventory().setSelectedSlot(prev);
    }
}
