package narysultan.fabric.module.misc;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.ModeSetting;

@ModuleInfo(name = "KTLeave", category = Category.MISC)
public class KTLeave extends Module {
    public final ModeSetting mode = register(new ModeSetting("Mode", "Hub", "Hub", "Spawn", "VClip"));

    @Override
    protected void onEnable() {
        if (mc.player != null) {
            if (mode.is("Hub")) if (mc.getNetworkHandler() != null) mc.getNetworkHandler().sendChatMessage("/hub");
            else if (mode.is("Spawn")) if (mc.getNetworkHandler() != null) mc.getNetworkHandler().sendChatMessage("/spawn");
            else mc.player.updatePosition(mc.player.getX(), mc.player.getY() + 120.0, mc.player.getZ());
        }
        setEnabled(false);
    }
}
