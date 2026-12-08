package narysultan.fabric.module.visual;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.Render3DEvent;
import narysultan.fabric.manager.FriendManager;
import narysultan.fabric.manager.ThemeManager;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;
import narysultan.fabric.ui.Render3DUtil;

@ModuleInfo(name = "EntityESP", category = Category.VISUAL)
public class EntityESP extends Module {
    public final BooleanSetting playersOnly = addSetting(new BooleanSetting("PlayersOnly", true));

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (mc.world == null || mc.player == null) return;
        int primary = ThemeManager.getCurrent().primary;
        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !e.isAlive()) continue;
            if (playersOnly.isEnabled() && !(e instanceof PlayerEntity)) continue;
            int col = (e instanceof PlayerEntity && FriendManager.getInstance().isFriend(((PlayerEntity) e).getGameProfile().name()))
                    ? 0xFF34D399 : primary;
            Render3DUtil.drawBoxOutline(event.getMatrices(), e.getBoundingBox(), col);
        }
    }
}
