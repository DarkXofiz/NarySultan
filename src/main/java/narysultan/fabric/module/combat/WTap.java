package narysultan.fabric.module.combat;

import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.AttackEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "WTap", category = Category.COMBAT)
public class WTap extends Module {
    @EventTarget
    public void onAttack(AttackEvent event) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        if (mc.player.isSprinting()) {
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));
        }
    }
}
