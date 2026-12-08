package narysultan.fabric.module.visual;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.Render3DEvent;
import narysultan.fabric.manager.FriendManager;
import narysultan.fabric.manager.ThemeManager;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.ui.Render3DUtil;

@ModuleInfo(name = "Tracers", category = Category.VISUAL)
public class Tracers extends Module {
    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (mc.world == null || mc.player == null) return;
        Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
        Vec3d look = Vec3d.fromPolar(mc.gameRenderer.getCamera().getPitch(), mc.gameRenderer.getCamera().getYaw()).multiply(0.5);
        Vec3d start = cam.add(look);
        int primary = ThemeManager.getCurrent().primary;

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof PlayerEntity) || e == mc.player || !e.isAlive()) continue;
            int col = FriendManager.getInstance().isFriend(((PlayerEntity) e).getGameProfile().name()) ? 0xFF34D399 : primary;
            Render3DUtil.drawLine(start, e.getEntityPos().add(0, e.getHeight() * 0.5, 0), col, 1.2f);
        }
    }
}
