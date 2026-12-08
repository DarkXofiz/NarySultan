package narysultan.fabric.module.combat;

import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.KeyEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.setting.BindSetting;
import narysultan.fabric.util.InventoryUtil;
import org.lwjgl.glfw.GLFW;

@ModuleInfo(name = "WebTrap", category = Category.COMBAT)
public class WebTrap extends Module {
    public final BindSetting placeKey = addSetting(new BindSetting("PlaceKey", GLFW.GLFW_KEY_V));

    @EventTarget
    public void onKey(KeyEvent event) {
        if (event.getAction() != GLFW.GLFW_PRESS || mc.player == null || mc.interactionManager == null) return;
        if (event.getKey() != placeKey.getKeyCode()) return;

        Aura aura = ModuleManager.getInstance().get(Aura.class);
        if (aura == null || aura.getTarget() == null) return;

        int cobwebSlot = InventoryUtil.findItemInHotbar(Items.COBWEB);
        if (cobwebSlot == -1) return;

        BlockPos pos = aura.getTarget().getBlockPos();
        int prev = mc.player.getInventory().getSelectedSlot();
        mc.player.getInventory().setSelectedSlot(cobwebSlot);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND,
                new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false));
        mc.player.swingHand(Hand.MAIN_HAND);
        mc.player.getInventory().setSelectedSlot(prev);
    }
}
