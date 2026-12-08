package narysultan.fabric.module.misc;

import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "AutoFarm", category = Category.MISC)
public class AutoFarm extends Module {
    public final SliderSetting radius = register(new SliderSetting("Radius", 4.0, 1.0, 5.0, 1.0));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.world == null || mc.player == null || mc.interactionManager == null) return;
        BlockPos origin = mc.player.getBlockPos();
        int r = radius.getInt();
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    BlockPos pos = origin.add(dx, dy, dz);
                    BlockState state = mc.world.getBlockState(pos);
                    if (state.getBlock() instanceof CropBlock && ((CropBlock) state.getBlock()).isMature(state)) {
                        mc.interactionManager.attackBlock(pos, Direction.UP);
                        mc.player.swingHand(Hand.MAIN_HAND);
                        return;
                    }
                }
            }
        }
    }
}
