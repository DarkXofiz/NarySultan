package narysultan.fabric.module.movement;

import net.minecraft.client.network.ServerInfo;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

import java.util.HashMap;
import java.util.Map;

@ModuleInfo(name = "SuperFirework", category = Category.MOVEMENT)
public class SuperFirework extends Module {
    public final SliderSetting power = addSetting(new SliderSetting("Power", 1.6, 1.5, 2.0, 0.01));

    // Auto guard (no settings): a server setback (position correction) right after our boost means the server's protection
    // flagged it. The guard then pauses the boost, lowers the speed it is allowed to reach and slows how fast it accelerates,
    // so the same flag does not repeat. What it learns is remembered per server for this session.
    // Nothing is limited until the first flag, so behaviour is exactly the original one on servers that do not flag.
    private static final double MIN_BOOST_SPEED = 1.2;
    private static final int BACKOFF_TICKS = 40;
    private static final int ATTRIBUTION_TICKS = 15;
    private static final Map<String, double[]> LEARNED = new HashMap<>();

    private volatile double learnedCap = Double.MAX_VALUE;
    private volatile double stepLimit = Double.MAX_VALUE;
    private volatile int backoffTicks;
    private volatile int lastBoostTick = -1000;
    private volatile double lastBoostSpeed = 0.0;
    private String serverKey = "";

    @Override
    protected void onEnable() {
        backoffTicks = 0;
        lastBoostTick = -1000;
        serverKey = "";
    }

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        syncServer();
        if (backoffTicks > 0) backoffTicks--;
        if (!mc.player.isGliding()) return;
        if (backoffTicks > 0) return;
        Vec3d velocity = mc.player.getVelocity();
        double speed = velocity.length();
        double target = Math.min(power.getValue(), learnedCap);
        if (speed > MIN_BOOST_SPEED && speed < target) {
            double next = Math.min(target, speed + stepLimit);
            mc.player.setVelocity(velocity.normalize().multiply(next));
            lastBoostTick = mc.player.age;
            lastBoostSpeed = next;
        }
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (!event.isReceive() || mc.player == null) return;
        if (!(event.getPacket() instanceof PlayerPositionLookS2CPacket)) return;
        if (!mc.player.isGliding()) return;
        if (mc.player.age - lastBoostTick > ATTRIBUTION_TICKS) return;
        onFlag();
    }

    private void onFlag() {
        backoffTicks = BACKOFF_TICKS;
        learnedCap = Math.max(MIN_BOOST_SPEED, Math.min(learnedCap, lastBoostSpeed - 0.08));
        stepLimit = stepLimit == Double.MAX_VALUE ? 0.10 : Math.max(0.01, stepLimit * 0.6);
        lastBoostTick = -1000;
        synchronized (LEARNED) {
            LEARNED.put(serverKey, new double[]{learnedCap, stepLimit});
        }
    }

    private void syncServer() {
        ServerInfo server = mc.getCurrentServerEntry();
        String key = server != null ? server.address : "singleplayer";
        if (key.equals(serverKey)) return;
        serverKey = key;
        double[] saved;
        synchronized (LEARNED) {
            saved = LEARNED.get(key);
        }
        learnedCap = saved != null ? saved[0] : Double.MAX_VALUE;
        stepLimit = saved != null ? saved[1] : Double.MAX_VALUE;
        backoffTicks = 0;
        lastBoostTick = -1000;
    }
}
