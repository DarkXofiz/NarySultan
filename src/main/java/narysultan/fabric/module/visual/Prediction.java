package narysultan.fabric.module.visual;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.Render3DEvent;
import narysultan.fabric.manager.ThemeManager;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.ui.Render3DUtil;

@ModuleInfo(name = "Prediction", category = Category.VISUAL)
public class Prediction extends Module {
    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (mc.world == null) return;
        int col = ThemeManager.getCurrent().secondary;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof EnderPearlEntity) {
                Vec3d p = e.getEntityPos();
                Vec3d v = e.getVelocity();
                for (int i = 0; i < 40; i++) {
                    Vec3d next = p.add(v);
                    Render3DUtil.drawLine(p, next, col, 1.5f);
                    p = next;
                    v = v.multiply(0.99).add(0, -0.03, 0);
                }
            }
        }
    }
}
