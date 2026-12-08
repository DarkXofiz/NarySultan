package narysultan.fabric.module.visual;

import net.minecraft.item.BowItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.Item;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.Render3DEvent;
import narysultan.fabric.manager.ThemeManager;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.ui.Render3DUtil;

@ModuleInfo(name = "Trajectory", category = Category.VISUAL)
public class Trajectory extends Module {
    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (mc.player == null) return;
        Item item = mc.player.getMainHandStack().getItem();
        if (!(item instanceof EnderPearlItem || item instanceof BowItem)) return;
        Vec3d p = mc.player.getCameraPosVec(1.0f);
        Vec3d v = Vec3d.fromPolar(mc.player.getPitch(), mc.player.getYaw()).multiply(item instanceof BowItem ? 2.5 : 1.5);
        int col = ThemeManager.getCurrent().primary;
        for (int i = 0; i < 45; i++) {
            Vec3d next = p.add(v);
            Render3DUtil.drawLine(p, next, col, 1.4f);
            p = next;
            v = v.multiply(0.99).add(0, item instanceof BowItem ? -0.05 : -0.03, 0);
        }
    }
}
