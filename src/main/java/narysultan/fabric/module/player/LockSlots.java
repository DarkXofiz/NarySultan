package narysultan.fabric.module.player;

import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "LockSlots", category = Category.PLAYER)
public class LockSlots extends Module {
    @EventTarget
    public void onPacket(PacketEvent event) {
        if (event.isSend() && event.getPacket() instanceof PlayerActionC2SPacket) {
            PlayerActionC2SPacket pkt = (PlayerActionC2SPacket) event.getPacket();
            if (pkt.getAction() == PlayerActionC2SPacket.Action.DROP_ITEM || pkt.getAction() == PlayerActionC2SPacket.Action.DROP_ALL_ITEMS) {
                event.cancel();
            }
        }
    }
}
