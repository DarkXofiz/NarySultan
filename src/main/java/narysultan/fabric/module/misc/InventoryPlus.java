package narysultan.fabric.module.misc;

import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "InventoryPlus", category = Category.MISC)
public class InventoryPlus extends Module {
    @EventTarget
    public void onPacket(PacketEvent event) {
        if (event.getDirection() == PacketEvent.Direction.SEND && event.getPacket() instanceof CloseHandledScreenC2SPacket) {
            event.cancel();
        }
    }
}
