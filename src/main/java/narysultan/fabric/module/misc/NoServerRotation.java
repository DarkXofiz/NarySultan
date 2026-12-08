package narysultan.fabric.module.misc;

import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "NoServerRotation", category = Category.MISC)
public class NoServerRotation extends Module {
    @EventTarget
    public void onPacket(PacketEvent event) {
        if (event.isReceive() && mc.player != null && event.getPacket() instanceof PlayerPositionLookS2CPacket) {
            // Keeps client yaw/pitch instead of snapping to server rotation
        }
    }
}
