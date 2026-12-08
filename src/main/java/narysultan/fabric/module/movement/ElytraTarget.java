package narysultan.fabric.module.movement;

import net.minecraft.client.network.ServerInfo;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.MotionEvent;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.module.combat.Aura;
import narysultan.fabric.setting.BooleanSetting;
import narysultan.fabric.setting.ModeSetting;
import narysultan.fabric.setting.SliderSetting;
import narysultan.fabric.util.InventoryUtil;
import narysultan.fabric.util.RotationUtil;
import narysultan.fabric.util.SafeFirework;

import java.util.HashMap;
import java.util.Map;

@ModuleInfo(name = "ElytraTarget", category = Category.MOVEMENT)
public class ElytraTarget extends Module {
    public final SliderSetting chaseDistance = addSetting(new SliderSetting("ChaseDistance", 50.0, 10.0, 100.0, 5.0));
    public final ModeSetting useFirework = addSetting(new ModeSetting("UseFirework", "Smart", "None", "Smart", "Delay"));
    public final BooleanSetting outrun = addSetting(new BooleanSetting("Outrun", true));
    public final SliderSetting overshoot = addSetting(new SliderSetting("Overshoot", 5.0, 0.0, 6.0, 1.0).visibleIf(outrun::isEnabled));
    public final SliderSetting delayTicks = addSetting(new SliderSetting("DelayTicks", 20.0, 2.0, 60.0, 1.0).visibleIf(() -> useFirework.is("Delay")));

    private int fireworkTicks;
    private float chaseYaw, chasePitch;
    private boolean hasChaseTarget;

    // Auto guard (no settings): a server setback (position correction) right after we rotated or used a rocket means the
    // server's protection flagged it. The guard then pauses the chase for a moment, limits how far it may turn per tick
    // (what it learns from the flagged turn) and spaces the rockets further apart, tighter with every repeat.
    // Nothing is limited until the first flag, so behaviour is exactly the original one on servers that do not flag.
    // What it learns is remembered per server for this session.
    private static final float MIN_YAW_STEP = 6.0f;
    private static final float MIN_PITCH_STEP = 4.0f;
    private static final int BACKOFF_TICKS = 30;
    private static final int ATTRIBUTION_TICKS = 15;
    private static final Map<String, float[]> LEARNED = new HashMap<>();

    private volatile float yawStep = 35.0f;
    private volatile float pitchStep = 25.0f;
    private volatile int fireworkGap = 0;
    private volatile int backoffTicks;
    private volatile int lastChaseTick = -1000;
    private volatile int lastFireworkTick = -1000;
    private volatile float lastYawTurn;
    private volatile float lastPitchTurn;
    private String serverKey = "";

    @Override
    protected void onEnable() {
        backoffTicks = 0;
        lastChaseTick = -1000;
        lastFireworkTick = -1000;
        serverKey = "";
    }

    @Override
    protected void onDisable() {
        hasChaseTarget = false;
        SafeFirework.abort();
    }

    @EventTarget
    public void onTick(TickEvent event) {
        hasChaseTarget = false;
        if (mc.player == null) return;
        syncServer();
        if (backoffTicks > 0) backoffTicks--;
        if (!mc.player.isGliding()) return;
        if (backoffTicks > 0) return;
        Aura aura = ModuleManager.getInstance().get(Aura.class);
        if (aura == null || !aura.isEnabled()) return;

        LivingEntity target = aura.getTarget();
        if (target == null) {
            target = aura.findChaseTarget(chaseDistance.getValue());
        }
        if (target == null) return;

        double dist = mc.player.distanceTo(target);
        if (dist > chaseDistance.getValue()) return;

        Vec3d predicted = target.getEntityPos().add(0.0, target.getHeight() * 0.5, 0.0);
        if (outrun.isEnabled()) {
            predicted = predicted.add(target.getVelocity().multiply(overshoot.getValue()));
        }
        float[] rot = RotationUtil.getRotations(predicted);
        float yawDiff = MathHelper.wrapDegrees(rot[0] - mc.player.getYaw());
        float pitchDiff = rot[1] - mc.player.getPitch();
        float yawTurn = MathHelper.clamp(yawDiff, -yawStep, yawStep);
        float pitchTurn = MathHelper.clamp(pitchDiff, -pitchStep, pitchStep);
        float nextYaw = mc.player.getYaw() + yawTurn;
        float nextPitch = MathHelper.clamp(mc.player.getPitch() + pitchTurn, -89.0f, 89.0f);
        float[] gcd = RotationUtil.applyGCD(mc.player.getYaw(), mc.player.getPitch(), nextYaw, nextPitch);

        chaseYaw = gcd[0];
        chasePitch = gcd[1];
        hasChaseTarget = true;
        lastChaseTick = mc.player.age;
        lastYawTurn = Math.abs(yawTurn);
        lastPitchTurn = Math.abs(pitchTurn);

        mc.player.setYaw(chaseYaw);
        mc.player.setPitch(chasePitch);

        fireworkTicks++;
        if (useFirework.is("Smart")) {
            if ((mc.player.getVelocity().length() < 1.5 || dist > 15.0) && fireworkTicks % 5 == 0) {
                triggerFirework();
            }
        } else if (useFirework.is("Delay")) {
            if (fireworkTicks >= delayTicks.getInt()) {
                triggerFirework();
                fireworkTicks = 0;
            }
        }
    }

    @EventTarget
    public void onMotion(MotionEvent event) {
        if (!event.isPre() || !hasChaseTarget || mc.player == null || !mc.player.isGliding()) return;
        Aura aura = ModuleManager.getInstance().get(Aura.class);
        if (aura != null && aura.hasActiveRotation()) return;
        event.setYaw(chaseYaw);
        event.setPitch(chasePitch);
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (!event.isReceive() || mc.player == null) return;
        if (!(event.getPacket() instanceof PlayerPositionLookS2CPacket)) return;
        if (!mc.player.isGliding()) return;
        int age = mc.player.age;
        boolean chased = age - lastChaseTick <= ATTRIBUTION_TICKS;
        boolean rocket = age - lastFireworkTick <= ATTRIBUTION_TICKS;
        if (!chased && !rocket) return;
        onFlag(chased, rocket);
    }

    private void onFlag(boolean chased, boolean rocket) {
        backoffTicks = BACKOFF_TICKS;
        if (chased) {
            yawStep = Math.max(MIN_YAW_STEP, Math.min(yawStep, Math.max(lastYawTurn, MIN_YAW_STEP)) * 0.7f);
            pitchStep = Math.max(MIN_PITCH_STEP, Math.min(pitchStep, Math.max(lastPitchTurn, MIN_PITCH_STEP)) * 0.7f);
        }
        if (rocket) {
            fireworkGap = fireworkGap == 0 ? 10 : Math.min(60, (int) (fireworkGap * 1.5f));
        }
        lastChaseTick = -1000;
        lastFireworkTick = -1000;
        synchronized (LEARNED) {
            LEARNED.put(serverKey, new float[]{yawStep, pitchStep, fireworkGap});
        }
    }

    private void syncServer() {
        ServerInfo server = mc.getCurrentServerEntry();
        String key = server != null ? server.address : "singleplayer";
        if (key.equals(serverKey)) return;
        serverKey = key;
        float[] saved;
        synchronized (LEARNED) {
            saved = LEARNED.get(key);
        }
        yawStep = saved != null ? saved[0] : 35.0f;
        pitchStep = saved != null ? saved[1] : 25.0f;
        fireworkGap = saved != null ? (int) saved[2] : 0;
        backoffTicks = 0;
        lastChaseTick = -1000;
        lastFireworkTick = -1000;
    }

    private void triggerFirework() {
        if (mc.player == null || mc.interactionManager == null) return;
        if (mc.player.age - lastFireworkTick < fireworkGap) return;
        if (SafeFirework.isBusy()) return;
        // no same-tick swap: rocket comes from the offhand/main hand, or a human-paced slot swap (see SafeFirework)
        if (SafeFirework.request()) {
            lastFireworkTick = mc.player.age;
        }
    }
}
