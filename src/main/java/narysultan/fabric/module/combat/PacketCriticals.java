package narysultan.fabric.module.combat;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.AttackEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;

@ModuleInfo(name = "PacketCriticals", category = Category.COMBAT)
public class PacketCriticals extends Module {
    public final BooleanSetting inAirOnly = addSetting(new BooleanSetting("InAirOnly", true));

    @EventTarget
    public void onAttack(AttackEvent event) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        if (inAirOnly.isEnabled() && mc.player.isOnGround()) return;
        mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.Full(
                mc.player.getX(),
                mc.player.getY() - 1.0E-10,
                mc.player.getZ(),
                mc.player.getYaw(),
                mc.player.getPitch(),
                false
        , false));
    }
}
