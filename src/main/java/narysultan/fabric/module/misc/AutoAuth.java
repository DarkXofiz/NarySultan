package narysultan.fabric.module.misc;

import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "AutoAuth", category = Category.MISC, premium = true)
public class AutoAuth extends Module {
    @EventTarget
    public void onPacket(PacketEvent event) {
        if (!event.isReceive() || mc.player == null) return;
        if (event.getPacket() instanceof GameMessageS2CPacket) {
            String msg = ((GameMessageS2CPacket) event.getPacket()).content().getString().toLowerCase();
            if (msg.contains("/login") || msg.contains("/l ")) {
                if (mc.getNetworkHandler() != null) mc.getNetworkHandler().sendChatMessage("/login narysultan123");
            }
        }
    }
}
