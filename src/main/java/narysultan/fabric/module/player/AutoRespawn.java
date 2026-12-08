package narysultan.fabric.module.player;

import net.minecraft.client.gui.screen.DeathScreen;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "AutoRespawn", category = Category.PLAYER)
public class AutoRespawn extends Module {
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player != null && mc.currentScreen instanceof DeathScreen) {
            mc.player.requestRespawn();
            mc.setScreen(null);
        }
    }
}
