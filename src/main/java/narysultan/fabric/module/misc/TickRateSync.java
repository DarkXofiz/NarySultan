package narysultan.fabric.module.misc;

import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.util.math.MathHelper;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "TickRateSync", category = Category.MISC)
public class TickRateSync extends Module {
    private static float currentTps = 20.0f;
    private long lastTimePacketMs = -1L;

    public static float getTps() {
        return currentTps;
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (event.getDirection() == PacketEvent.Direction.RECEIVE && event.getPacket() instanceof WorldTimeUpdateS2CPacket) {
            long now = System.currentTimeMillis();
            if (lastTimePacketMs != -1L) {
                long elapsed = Math.max(1L, now - lastTimePacketMs);
                float tps = 20.0f / (elapsed / 1000.0f);
                currentTps = MathHelper.clamp(currentTps * 0.7f + tps * 0.3f, 0.0f, 20.0f);
            }
            lastTimePacketMs = now;
        }
    }
}
