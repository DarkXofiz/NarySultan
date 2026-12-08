package narysultan.fabric.module.misc;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.item.HoeItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "FarmBuilder", category = Category.MISC)
public class FarmBuilder extends Module {
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.world == null || mc.player == null || mc.interactionManager == null) return;
        if (!(mc.player.getMainHandStack().getItem() instanceof HoeItem)) return;
        BlockPos origin = mc.player.getBlockPos();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                BlockPos pos = origin.add(dx, -1, dz);
                Block b = mc.world.getBlockState(pos).getBlock();
                if ((b == Blocks.DIRT || b == Blocks.GRASS_BLOCK) && mc.world.isAir(pos.up()) && !(b instanceof FarmlandBlock)) {
                    BlockHitResult hit = new BlockHitResult(new Vec3d(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5), Direction.UP, pos, false);
                    mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    return;
                }
            }
        }
    }
}
