package narysultan.fabric.module.misc;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.manager.FriendManager;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import org.lwjgl.glfw.GLFW;

@ModuleInfo(name = "ClickFriend", category = Category.MISC)
public class ClickFriend extends Module {
    private boolean wasDown;

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.currentScreen != null) return;
        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;
        if (down && !wasDown && mc.crosshairTarget != null && mc.crosshairTarget.getType() == HitResult.Type.ENTITY) {
            if (((EntityHitResult) mc.crosshairTarget).getEntity() instanceof PlayerEntity) {
                PlayerEntity p = (PlayerEntity) ((EntityHitResult) mc.crosshairTarget).getEntity();
                FriendManager.getInstance().toggle(p.getGameProfile().name());
            }
        }
        wasDown = down;
    }
}
