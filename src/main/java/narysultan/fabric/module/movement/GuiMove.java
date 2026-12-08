package narysultan.fabric.module.movement;

import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "GuiMove", category = Category.MOVEMENT)
public class GuiMove extends Module {
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.currentScreen == null || mc.currentScreen instanceof ChatScreen) return;
        KeyBinding[] keys = {
                mc.options.forwardKey, mc.options.backKey,
                mc.options.leftKey, mc.options.rightKey,
                mc.options.jumpKey, mc.options.sprintKey
        };
        for (KeyBinding kb : keys) {
            int code = InputUtil.fromTranslationKey(kb.getBoundKeyTranslationKey()).getCode();
            kb.setPressed(InputUtil.isKeyPressed(mc.getWindow(), code));
        }
    }
}
