package narysultan.fabric.module.misc;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.KeyEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BindSetting;
import narysultan.fabric.util.InventoryUtil;
import narysultan.fabric.util.SafeFirework;
import org.lwjgl.glfw.GLFW;

@ModuleInfo(name = "ElytraHelper", category = Category.MISC)
public class ElytraHelper extends Module {
    public final BindSetting swapKey = addSetting(new BindSetting("SwapKey", GLFW.GLFW_KEY_G));
    public final BindSetting fireworkKey = addSetting(new BindSetting("FireworkKey", GLFW.GLFW_KEY_H));

    @EventTarget
    public void onKey(KeyEvent event) {
        if (event.getAction() != GLFW.GLFW_PRESS || mc.player == null || mc.interactionManager == null) return;
        if (event.getKey() == swapKey.getKeyCode()) {
            ItemStack chest = mc.player.getEquippedStack(EquipmentSlot.CHEST);
            boolean wearingElytra = (chest.contains(DataComponentTypes.GLIDER) || chest.getItem() == Items.ELYTRA);
            int targetSlot = -1;
            for (int i = 0; i < 36; i++) {
                ItemStack st = mc.player.getInventory().getStack(i);
                if (wearingElytra && st.getItem() == Items.NETHERITE_CHESTPLATE || st.getItem() == Items.DIAMOND_CHESTPLATE) {
                    targetSlot = i;
                    break;
                } else if (!wearingElytra && st.getItem() == Items.ELYTRA) {
                    targetSlot = i;
                    break;
                }
            }
            if (targetSlot != -1) {
                int cSlot = targetSlot < 9 ? targetSlot + 36 : targetSlot;
                int syncId = mc.player.currentScreenHandler.syncId;
                mc.interactionManager.clickSlot(syncId, cSlot, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(syncId, 6, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(syncId, cSlot, 0, SlotActionType.PICKUP, mc.player);
            }
        } else if (event.getKey() == fireworkKey.getKeyCode()) {
            SafeFirework.request();
        }
    }
}
