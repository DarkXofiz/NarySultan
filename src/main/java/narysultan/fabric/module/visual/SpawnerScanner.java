package narysultan.fabric.module.visual;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.util.math.Box;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.Render3DEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.ui.Render3DUtil;

@ModuleInfo(name = "SpawnerScanner", category = Category.VISUAL)
public class SpawnerScanner extends Module {
    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (mc.world == null) return;
        for (BlockEntity be : mc.world.getBlockEntities()) {
            if (be instanceof MobSpawnerBlockEntity) {
                Render3DUtil.drawBoxOutline(event.getMatrices(), new Box(be.getPos()), 0xFFEF4444);
            }
        }
    }
}
