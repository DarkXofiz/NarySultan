package narysultan.fabric.module.movement;

import net.minecraft.block.Blocks;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.util.MoveUtil;

@ModuleInfo(name = "NoWeb", category = Category.MOVEMENT)
public class NoWeb extends Module {
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (mc.world.getBlockState(mc.player.getBlockPos()).getBlock() == Blocks.COBWEB) {
            if (MoveUtil.isMoving()) {
                MoveUtil.setSpeed(0.28);
            }
            if (mc.options.jumpKey.isPressed()) {
                mc.player.setVelocity(mc.player.getVelocity().x, 0.42, mc.player.getVelocity().z);
            }
        }
    }
}
