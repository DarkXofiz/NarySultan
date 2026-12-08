package narysultan.fabric.module.combat;

import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "NoSlotChange", category = Category.COMBAT)
public class NoSlotChange extends Module {
    @EventTarget
    public void onPacket(PacketEvent event) {
        if (event.isReceive() && event.getPacket() instanceof UpdateSelectedSlotS2CPacket) {
            event.cancel();
        }
    }
}
