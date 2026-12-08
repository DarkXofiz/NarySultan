package narysultan.fabric.module.visual;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.Render3DEvent;
import narysultan.fabric.manager.ThemeManager;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.ui.Render3DUtil;

@ModuleInfo(name = "FireworkESP", category = Category.VISUAL)
public class FireworkESP extends Module {
    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (mc.world == null) return;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof FireworkRocketEntity) {
                Render3DUtil.drawBoxOutline(event.getMatrices(), e.getBoundingBox().expand(0.2), ThemeManager.getCurrent().secondary);
            }
        }
    }
}
