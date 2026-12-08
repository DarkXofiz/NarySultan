package narysultan.fabric.module.movement;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "AirStuck", category = Category.MOVEMENT)
public class AirStuck extends Module {
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        mc.player.setVelocity(0.0, 0.0, 0.0);
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (event.isSend() && event.getPacket() instanceof PlayerMoveC2SPacket) {
            event.cancel();
        }
    }
}
