package narysultan.fabric.module.visual;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.util.math.Box;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.Render3DEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.ui.Render3DUtil;

@ModuleInfo(name = "BlockESP", category = Category.VISUAL)
public class BlockESP extends Module {
    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (mc.world == null) return;
        for (BlockEntity be : mc.world.getBlockEntities()) {
            int col = 0;
            if (be instanceof ChestBlockEntity) col = 0xFFF59E0B;
            else if (be instanceof EnderChestBlockEntity) col = 0xFFA855F7;
            else if (be instanceof ShulkerBoxBlockEntity) col = 0xFFEC4899;
            if (col != 0) {
                Render3DUtil.drawBoxOutline(event.getMatrices(), new Box(be.getPos()), col);
            }
        }
    }
}
