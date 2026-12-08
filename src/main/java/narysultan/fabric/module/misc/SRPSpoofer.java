package narysultan.fabric.module.misc;

import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "SRPSpoofer", category = Category.MISC)
public class SRPSpoofer extends Module {
    @EventTarget
    public void onPacket(PacketEvent event) {
        if (event.isSend() && event.getPacket() instanceof ResourcePackStatusC2SPacket pkt) {
            if (pkt.status() != ResourcePackStatusC2SPacket.Status.ACCEPTED && pkt.status() != ResourcePackStatusC2SPacket.Status.SUCCESSFULLY_LOADED) {
                event.cancel();
                if (mc.getNetworkHandler() != null) {
                    mc.getNetworkHandler().sendPacket(new ResourcePackStatusC2SPacket(pkt.id(), ResourcePackStatusC2SPacket.Status.ACCEPTED));
                    mc.getNetworkHandler().sendPacket(new ResourcePackStatusC2SPacket(pkt.id(), ResourcePackStatusC2SPacket.Status.SUCCESSFULLY_LOADED));
                }
            }
        }
    }
}
