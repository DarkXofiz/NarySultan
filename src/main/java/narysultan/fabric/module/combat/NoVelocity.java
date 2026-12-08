package narysultan.fabric.module.combat;

import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;
import narysultan.fabric.setting.ModeSetting;

@ModuleInfo(name = "NoVelocity", category = Category.COMBAT)
public class NoVelocity extends Module {
    public final ModeSetting mode = addSetting(new ModeSetting("Type", "Cancel", "Cancel", "Grim"));
    public final BooleanSetting cancelExplosions = addSetting(new BooleanSetting("Explosions", true));

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (!event.isReceive() || mc.player == null) return;
        if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
            EntityVelocityUpdateS2CPacket pkt = (EntityVelocityUpdateS2CPacket) event.getPacket();
            if (pkt.getEntityId() == mc.player.getId()) {
                event.cancel();
            }
        } else if (cancelExplosions.isEnabled() && event.getPacket() instanceof ExplosionS2CPacket) {
            event.cancel();
        }
    }
}
