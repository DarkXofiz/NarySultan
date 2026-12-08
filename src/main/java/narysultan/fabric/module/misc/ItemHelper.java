package narysultan.fabric.module.misc;

import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "ItemHelper", category = Category.MISC)
public class ItemHelper extends Module {
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null || !mc.options.attackKey.isPressed()) return;
        if (mc.crosshairTarget != null && mc.crosshairTarget.getType() == HitResult.Type.BLOCK) {
            BlockHitResult bhr = (BlockHitResult) mc.crosshairTarget;
            BlockState state = mc.world.getBlockState(bhr.getBlockPos());
            float bestSpeed = 1.0f;
            int bestSlot = -1;
            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                float speed = stack.getMiningSpeedMultiplier(state);
                if (speed > bestSpeed) {
                    bestSpeed = speed;
                    bestSlot = i;
                }
            }
            if (bestSlot != -1 && mc.player.getInventory().getSelectedSlot() != bestSlot) {
                mc.player.getInventory().setSelectedSlot(bestSlot);
            }
        }
    }
}
