package narysultan.fabric.module.combat;

import net.minecraft.item.Items;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.KeyEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BindSetting;
import narysultan.fabric.setting.BooleanSetting;
import narysultan.fabric.util.InventoryUtil;
import org.lwjgl.glfw.GLFW;

@ModuleInfo(name = "AutoSwap", category = Category.COMBAT)
public class AutoSwap extends Module {
    public final BindSetting swapKey = addSetting(new BindSetting("SwapKey", GLFW.GLFW_KEY_X));
    public final BooleanSetting ignoreNormalTotems = addSetting(new BooleanSetting("IgnoreNormalTotems", false));

    @EventTarget
    public void onKey(KeyEvent event) {
        if (event.getAction() != GLFW.GLFW_PRESS || mc.player == null) return;
        if (event.getKey() != swapKey.getKeyCode()) return;

        boolean hasShieldOffhand = mc.player.getOffHandStack().getItem() == Items.SHIELD;
        if (hasShieldOffhand) {
            int totemSlot = InventoryUtil.findItemInInventory(Items.TOTEM_OF_UNDYING);
            if (totemSlot != -1) InventoryUtil.moveToOffhand(totemSlot);
        } else {
            int shieldSlot = InventoryUtil.findItemInInventory(Items.SHIELD);
            if (shieldSlot != -1) InventoryUtil.moveToOffhand(shieldSlot);
        }
    }
}
