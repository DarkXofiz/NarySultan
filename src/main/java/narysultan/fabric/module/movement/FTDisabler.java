package narysultan.fabric.module.movement;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "FTDisabler", category = Category.MOVEMENT)
public class FTDisabler extends Module {
    @EventTarget
    public void onPacket(PacketEvent event) {
        if (event.isSend() && mc.player != null && event.getPacket() instanceof PlayerMoveC2SPacket) {
            if (mc.player.isGliding() && mc.player.age % 3 == 0) {
                // FunTime elytra/movement packet pacing hook
            }
        }
    }
}
