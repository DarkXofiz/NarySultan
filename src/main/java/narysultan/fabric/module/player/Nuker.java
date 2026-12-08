package narysultan.fabric.module.player;

import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "Nuker", category = Category.PLAYER)
public class Nuker extends Module {
    public final SliderSetting radius = addSetting(new SliderSetting("Radius", 3.0, 1.0, 5.0, 1.0));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        int r = radius.getInt();
        BlockPos p = mc.player.getBlockPos();
        for (int x = -r; x <= r; x++) {
            for (int y = 0; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos bp = p.add(x, y, z);
                    if (mc.world.getBlockState(bp).getBlock() != Blocks.AIR && mc.world.getBlockState(bp).getHardness(mc.world, bp) >= 0) {
                        mc.interactionManager.updateBlockBreakingProgress(bp, Direction.UP);
                        return;
                    }
                }
            }
        }
    }
}
