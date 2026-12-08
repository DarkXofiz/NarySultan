package narysultan.fabric.module.movement;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.MotionEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.ModeSetting;

@ModuleInfo(name = "NoFall", category = Category.MOVEMENT)
public class NoFall extends Module {
    public final ModeSetting mode = addSetting(new ModeSetting("Mode", "Packet", "Packet", "Spoof"));

    @EventTarget
    public void onMotion(MotionEvent event) {
        if (!event.isPre() || mc.player == null || mc.getNetworkHandler() == null) return;
        if (mc.player.fallDistance > 2.7f && !mc.player.isGliding()) {
            if (mode.is("Spoof")) {
                event.setOnGround(true);
            } else {
                mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.Full(
                        mc.player.getX(), mc.player.getY() + 0.1, mc.player.getZ(),
                        mc.player.getYaw(), mc.player.getPitch(), false
                , false));
                mc.player.fallDistance = 0.0f;
            }
        }
    }
}
