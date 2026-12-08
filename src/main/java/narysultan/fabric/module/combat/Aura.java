package narysultan.fabric.module.combat;

import net.minecraft.block.Blocks;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.MotionEvent;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.event.impl.Render3DEvent;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.manager.FriendManager;
import narysultan.fabric.manager.NotificationManager;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.module.misc.TickRateSync;
import narysultan.fabric.setting.BooleanSetting;
import narysultan.fabric.setting.ModeSetting;
import narysultan.fabric.setting.SliderSetting;
import narysultan.fabric.ui.Render3DUtil;
import narysultan.fabric.util.RotationUtil;
import narysultan.fabric.util.SafeFirework;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * MerySultan Aura: target selection, rotations (Track, Interact, Grim, Netpot, HvH), crits and attack logic.
 */
@ModuleInfo(name = "Aura", category = Category.COMBAT)
public class Aura extends Module {
    // ---- focused: locks onto a player from any distance and never lets go ----
    public final BooleanSetting focused = addSetting(new BooleanSetting("Focused", true));

    // ---- range / targeting ----
    public final SliderSetting attackRange = addSetting(new SliderSetting("Range", 3.1, 1.0, 6.0, 0.1));
    public final SliderSetting targetDistance = addSetting(new SliderSetting("Distance", 10.0, 0.0, 100.0, 0.5));
    public final SliderSetting wallRange = addSetting(new SliderSetting("ThroughWallsRange", 3.1, 0.0, 6.0, 0.1));
    public final BooleanSetting elytra = addSetting(new BooleanSetting("ElytraOverride", false));
    public final SliderSetting elytraAttackRange = addSetting(new SliderSetting("ElytraRange", 3.1, 1.0, 6.0, 0.1).visibleIf(() -> elytra.isEnabled()));
    public final SliderSetting elytraWallRange = addSetting(new SliderSetting("ElytraThroughWallsRange", 3.1, 0.0, 6.0, 0.1).visibleIf(() -> elytra.isEnabled()));
    public final ModeSetting wallsBypass = addSetting(new ModeSetting("WallsBypass", "Off", "Off", "V1", "V2", "MerySultan").visibleIf(() -> getWallRange() > 0.0f));
    public final SliderSetting fov = addSetting(new SliderSetting("FOV", 180.0, 1.0, 180.0, 1.0));
    public final ModeSetting rotationMode = addSetting(new ModeSetting("RotationMode", "Track", "Interact", "Track", "Grim", "Netpot", "HvH", "None"));
    public final SliderSetting interactTicks = addSetting(new SliderSetting("InteractTicks", 3.0, 1.0, 10.0, 1.0).visibleIf(() -> rotationMode.is("Interact")));
    public final ModeSetting switchMode = addSetting(new ModeSetting("AutoWeapon", "None", "Normal", "None", "Silent"));
    public final BooleanSetting onlyWeapon = addSetting(new BooleanSetting("OnlyWeapon", false).visibleIf(() -> !switchMode.is("Silent")));
    public final BooleanSetting smartCrit = addSetting(new BooleanSetting("SmartCrit", true));
    public final BooleanSetting onlySpace = addSetting(new BooleanSetting("OnlyCrit", false).visibleIf(() -> smartCrit.isEnabled()));
    public final BooleanSetting autoJump = addSetting(new BooleanSetting("AutoJump", false).visibleIf(() -> smartCrit.isEnabled()));
    public final BooleanSetting shieldBreaker = addSetting(new BooleanSetting("ShieldBreaker", true));
    public final BooleanSetting pauseWhileEating = addSetting(new BooleanSetting("PauseWhileEating", false));
    public final BooleanSetting tpsSync = addSetting(new BooleanSetting("TPSSync", false));
    public final BooleanSetting clientLook = addSetting(new BooleanSetting("ClientLook", false));
    public final BooleanSetting fakeRotation = addSetting(new BooleanSetting("FakeRotation", false));
    public final BooleanSetting oldDelay = addSetting(new BooleanSetting("OldDelay", false));
    public final SliderSetting minCPS = addSetting(new SliderSetting("MinCPS", 7.0, 1.0, 20.0, 1.0).visibleIf(() -> oldDelay.isEnabled()));
    public final SliderSetting maxCPS = addSetting(new SliderSetting("MaxCPS", 12.0, 1.0, 20.0, 1.0).visibleIf(() -> oldDelay.isEnabled()));
    public final ModeSetting esp = addSetting(new ModeSetting("ESP", "ThunderHack", "Off", "ThunderHack", "NurikZapen", "CelkaPasta", "ThunderHackV2", "YukileHelix", "YukileOrbit"));
    public final ModeSetting sort = addSetting(new ModeSetting("Sort", "LowestDistance", "LowestDistance", "HighestDistance", "LowestHealth", "HighestHealth", "LowestDurability", "HighestDurability", "FOV"));
    public final BooleanSetting lockTarget = addSetting(new BooleanSetting("LockTarget", true));
    public final BooleanSetting elytraTarget = addSetting(new BooleanSetting("ElytraTarget", true));
    public final SliderSetting elytraMaxTurn = addSetting(new SliderSetting("ElytraMaxTurn", 40.0, 5.0, 180.0, 1.0).visibleIf(() -> elytraTarget.isEnabled()));

    // ---- advanced ----
    public final SliderSetting aimRange = addSetting(new SliderSetting("AimRange", 3.1, 0.0, 6.0, 0.1));
    public final BooleanSetting randomHitDelay = addSetting(new BooleanSetting("RandomHitDelay", false));
    public final BooleanSetting pauseInInventory = addSetting(new BooleanSetting("PauseInInventory", true));
    public final BooleanSetting dropSprint = addSetting(new BooleanSetting("DropSprint", true));
    public final BooleanSetting returnSprint = addSetting(new BooleanSetting("ReturnSprint", true).visibleIf(() -> dropSprint.isEnabled()));
    public final ModeSetting rayTrace = addSetting(new ModeSetting("RayTrace", "OnlyTarget", "OFF", "OnlyTarget", "AllEntities"));
    public final BooleanSetting grimRayTrace = addSetting(new BooleanSetting("GrimRayTrace", true));
    public final BooleanSetting unpressShield = addSetting(new BooleanSetting("UnpressShield", true));
    public final BooleanSetting deathDisable = addSetting(new BooleanSetting("DisableOnDeath", true));
    public final BooleanSetting tpDisable = addSetting(new BooleanSetting("TPDisable", false));
    public final BooleanSetting pullDown = addSetting(new BooleanSetting("FastFall", false));
    public final BooleanSetting onlyJumpBoost = addSetting(new BooleanSetting("OnlyJumpBoost", false).visibleIf(() -> pullDown.isEnabled()));
    public final SliderSetting pullValue = addSetting(new SliderSetting("PullValue", 3.0, 0.0, 20.0, 0.1).visibleIf(() -> pullDown.isEnabled()));
    public final ModeSetting attackHand = addSetting(new ModeSetting("AttackHand", "MainHand", "MainHand", "OffHand", "None"));
    public final ModeSetting resolver = addSetting(new ModeSetting("Resolver", "Advantage", "Off", "Advantage", "Predictive", "BackTrack"));
    public final SliderSetting backTicks = addSetting(new SliderSetting("BackTicks", 4.0, 1.0, 20.0, 1.0).visibleIf(() -> resolver.is("BackTrack")));
    public final BooleanSetting resolverVisualisation = addSetting(new BooleanSetting("ResolverVisualisation", false).visibleIf(() -> !resolver.is("Off")));
    public final ModeSetting accelerateOnHit = addSetting(new ModeSetting("AccelerateOnHit", "Off", "Off", "Yaw", "Pitch", "Both"));
    public final SliderSetting minYawStep = addSetting(new SliderSetting("MinYawStep", 65.0, 1.0, 180.0, 1.0));
    public final SliderSetting maxYawStep = addSetting(new SliderSetting("MaxYawStep", 75.0, 1.0, 180.0, 1.0));
    public final SliderSetting aimedPitchStep = addSetting(new SliderSetting("AimedPitchStep", 1.0, 0.0, 90.0, 0.1));
    public final SliderSetting maxPitchStep = addSetting(new SliderSetting("MaxPitchStep", 8.0, 1.0, 90.0, 0.1));
    public final SliderSetting pitchAccelerate = addSetting(new SliderSetting("PitchAccelerate", 1.65, 1.0, 10.0, 0.05));
    public final SliderSetting attackCooldown = addSetting(new SliderSetting("AttackCooldown", 0.9, 0.5, 1.0, 0.01));
    public final SliderSetting attackBaseTime = addSetting(new SliderSetting("AttackBaseTime", 0.5, 0.0, 2.0, 0.05));
    public final SliderSetting attackTickLimit = addSetting(new SliderSetting("AttackTickLimit", 11.0, 0.0, 20.0, 1.0));
    public final SliderSetting critFallDistance = addSetting(new SliderSetting("CritFallDistance", 0.0, 0.0, 1.0, 0.01));

    // ---- targets ----
    public final BooleanSetting players = addSetting(new BooleanSetting("Players", true));
    public final BooleanSetting mobs = addSetting(new BooleanSetting("Mobs", true));
    public final BooleanSetting animals = addSetting(new BooleanSetting("Animals", true));
    public final BooleanSetting villagers = addSetting(new BooleanSetting("Villagers", true));
    public final BooleanSetting slimes = addSetting(new BooleanSetting("Slimes", true));
    public final BooleanSetting hostiles = addSetting(new BooleanSetting("Hostiles", true));
    public final BooleanSetting onlyAngry = addSetting(new BooleanSetting("OnlyAngryHostiles", true).visibleIf(() -> hostiles.isEnabled()));
    public final BooleanSetting projectiles = addSetting(new BooleanSetting("Projectiles", true));
    public final BooleanSetting ignoreInvisible = addSetting(new BooleanSetting("IgnoreInvisibleEntities", false));
    public final BooleanSetting ignoreNamed = addSetting(new BooleanSetting("IgnoreNamed", false));
    public final BooleanSetting ignoreTeam = addSetting(new BooleanSetting("IgnoreTeam", false));
    public final BooleanSetting ignoreCreative = addSetting(new BooleanSetting("IgnoreCreative", true));
    public final BooleanSetting ignoreNaked = addSetting(new BooleanSetting("IgnoreNaked", false));
    public final BooleanSetting ignoreShield = addSetting(new BooleanSetting("AttackShieldingEntities", true));

    // ---- state ----
    private Entity target;
    private float rotationYaw;
    private float rotationPitch;
    private float pitchAcceleration = 1.0f;
    private Vec3d rotationPoint = Vec3d.ZERO;
    private Vec3d rotationMotion = Vec3d.ZERO;
    private LivingEntity netpotTrackedTarget;
    private float netpotCurrentYaw;
    private float netpotCurrentPitch;
    private float netpotVelocityYaw;
    private float netpotVelocityPitch;
    private float netpotNoiseAngle;
    private float netpotLastSentYaw;
    private float netpotLastSentPitch;
    private long netpotTargetAcquiredTime;
    private boolean netpotReactionDone;
    private int netpotReactionDelayMs;
    private int hitTicks;
    private int trackticks;
    private boolean lookingAtHitbox;
    private float[] fakeRotationAngles = new float[]{0.0f, 0.0f};
    private int fakeRotationTicks;
    private long pauseStart;
    public Box resolvedBox;
    private Entity lastLogicTarget;
    private int lastAttackAge = -1;
    private boolean pendingAttack;
    private int pendingAge = -1;
    private boolean rotationApplied;
    private int glideTicks;
    private final Map<Integer, ArrayDeque<Vec3d>> history = new HashMap<>();
    private final Map<Integer, Vec3d> resolverBackup = new HashMap<>();

    // ---- public api (used by mixins and other modules) ----
    public LivingEntity getTarget() { return target instanceof LivingEntity le ? le : null; }
    public Entity getRawTarget() { return target; }
    public boolean hasActiveRotation() { return isEnabled() && rotationApplied; }
    public boolean isSilentMoveFixActive() { return hasActiveRotation(); }
    public float getServerYaw() { return rotationYaw; }
    public float getServerPitch() { return rotationPitch; }
    public float[] getFakeRotationAngles() { return fakeRotationTicks > 0 ? fakeRotationAngles : null; }
    public void pause() { pauseStart = System.currentTimeMillis(); }

    public LivingEntity findChaseTarget(double range) {
        if (mc.world == null || mc.player == null) return null;
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || skipEntity(e, false)) continue;
            double d = mc.player.squaredDistanceTo(e);
            if (d <= range * range && d < bestDist) {
                bestDist = d;
                best = le;
            }
        }
        return best;
    }

    private float getRange() {
        float baseRange = elytra.isEnabled() && mc.player.isGliding() ? elytraAttackRange.getFloat() : attackRange.getFloat();
        return rotationMode.is("Netpot") && !mc.player.isGliding() ? Math.min(baseRange, 2.98f) : baseRange;
    }

    private float getWallRange() {
        return elytra.isEnabled() && mc.player != null && mc.player.isGliding() ? elytraWallRange.getFloat() : wallRange.getFloat();
    }

    // ---- lifecycle ----
    @Override
    protected void onEnable() {
        target = null;
        lastLogicTarget = null;
        pendingAttack = false;
        lookingAtHitbox = false;
        rotationApplied = false;
        rotationPoint = Vec3d.ZERO;
        rotationMotion = Vec3d.ZERO;
        if (mc.player != null) {
            rotationYaw = mc.player.getYaw();
            rotationPitch = mc.player.getPitch();
        }
        netpotTrackedTarget = null;
        netpotCurrentYaw = 0.0f;
        netpotCurrentPitch = 0.0f;
        netpotVelocityYaw = 0.0f;
        netpotVelocityPitch = 0.0f;
        netpotNoiseAngle = 0.0f;
        netpotLastSentYaw = 0.0f;
        netpotLastSentPitch = 0.0f;
        netpotTargetAcquiredTime = 0L;
        netpotReactionDone = false;
        netpotReactionDelayMs = 0;
        fakeRotationTicks = 0;
        fakeRotationAngles = new float[]{0.0f, 0.0f};
        history.clear();
        resolverBackup.clear();
    }

    @Override
    protected void onDisable() {
        target = null;
        lastLogicTarget = null;
        pendingAttack = false;
        lookingAtHitbox = false;
        rotationApplied = false;
        netpotTrackedTarget = null;
        resolvedBox = null;
        restorePlayers();
    }

    private void disableWith(String message) {
        NotificationManager.push("Aura", message, false);
        setEnabled(false);
    }

    // ---- events ----
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        glideTicks = mc.player.isGliding() ? glideTicks + 1 : 0;
        recordHistory();
        if (deathDisable.isEnabled() && mc.player.getHealth() <= 0.0f) {
            disableWith("Disabling due to death!");
            return;
        }
        if (fakeRotationTicks > 0) fakeRotationTicks--;
        if (isPausePassed() && (!mc.player.isUsingItem() || !pauseWhileEating.isEnabled())) {
            resolvePlayers();
            auraLogic();
            restorePlayers();
            hitTicks--;
        }
    }

    @EventTarget
    public void onMotion(MotionEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (event.isPre()) {
            rotationApplied = false;
            if (isPausePassed() && (!mc.player.isUsingItem() || !pauseWhileEating.isEnabled()) && haveWeapon()) {
                if (target != null && !rotationMode.is("None") && !rotationMode.is("Grim")) {
                    // silent: only the packet rotation changes, the camera stays free
                    event.setYaw(rotationYaw);
                    event.setPitch(rotationPitch);
                    rotationApplied = true;
                } else {
                    rotationYaw = mc.player.getYaw();
                    rotationPitch = mc.player.getPitch();
                }
                if (oldDelay.isEnabled() && minCPS.getValue() > maxCPS.getValue()) {
                    minCPS.setValue(maxCPS.getValue());
                }
                if (target != null && pullDown.isEnabled() && (mc.player.hasStatusEffect(StatusEffects.JUMP_BOOST) || !onlyJumpBoost.isEnabled())) {
                    mc.player.addVelocity(0.0, -pullValue.getValue() / 1000.0, 0.0);
                }
            }
        } else if (pendingAttack) {
            // the rotation packet of this tick is sent now, the real hit goes out after it
            pendingAttack = false;
            if (target != null && target.isAlive() && mc.player.age == pendingAge && mc.player.age != lastAttackAge) {
                executeAttack();
            }
        }
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (!event.isReceive() || mc.player == null) return;
        if (event.getPacket() instanceof PlayerPositionLookS2CPacket && tpDisable.isEnabled()) {
            disableWith("Disabling due to tp!");
        }
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (mc.player == null || target == null || !haveWeapon()) return;
        if ((resolver.is("BackTrack") || resolverVisualisation.isEnabled()) && resolvedBox != null) {
            Render3DUtil.drawBoxOutline(event.getMatrices(), resolvedBox, 0xFFFFFFFF);
        }
        if (clientLook.isEnabled() && !rotationMode.is("None") && rotationApplied) {
            mc.player.setYaw(rotationYaw);
            mc.player.setPitch(rotationPitch);
        }
    }

    private boolean isPausePassed() {
        return System.currentTimeMillis() - pauseStart >= 1000L;
    }

    // ---- core logic ----
    private void auraLogic() {
        pendingAttack = false;
        if (!haveWeapon()) {
            target = null;
            onTargetChanged();
            return;
        }
        handleKill();
        updateTarget();
        if (target != lastLogicTarget) onTargetChanged();

        if (target == null) {
            lookingAtHitbox = false;
            return;
        }

        if (!mc.options.jumpKey.isPressed() && mc.player.isOnGround() && autoJump.isEnabled()) {
            mc.player.jump();
        }

        boolean withinAttackRange = isInAttackReach(target);
        boolean merySultanWallHit = wallsBypass.is("MerySultan")
                && !mc.player.canSee(target)
                && mc.player.distanceTo(target) <= getWallRange()
                && autoCrit();
        boolean readyForAttack;
        if (grimRayTrace.isEnabled()) {
            readyForAttack = withinAttackRange && autoCrit() && (lookingAtHitbox || skipRayTraceCheck() || merySultanWallHit);
            calcRotations(withinAttackRange && autoCrit() || merySultanWallHit);
        } else {
            calcRotations(withinAttackRange && autoCrit() || merySultanWallHit);
            readyForAttack = withinAttackRange && autoCrit() && (lookingAtHitbox || skipRayTraceCheck() || merySultanWallHit);
        }

        if (readyForAttack && mc.player.age != lastAttackAge) {
            if (!grimRayTrace.isEnabled() && canDeferAttack()) {
                // rotation packet for this tick has not been sent yet: the real hit is executed after it (MotionEvent POST)
                pendingAttack = true;
                pendingAge = mc.player.age;
            } else {
                executeAttack();
            }
        }
    }

    private void executeAttack() {
        if (target == null) return;
        if (shieldBreaker(false)) return;
        boolean[] playerState = preAttack();
        if (!(target instanceof PlayerEntity pl)
                || !pl.isUsingItem()
                || pl.getOffHandStack().getItem() != Items.SHIELD
                || ignoreShield.isEnabled()) {
            attack();
        }
        postAttack(playerState[0], playerState[1]);
    }

    private boolean canDeferAttack() {
        return !rotationMode.is("None") && !rotationMode.is("Grim");
    }

    private void onTargetChanged() {
        lastLogicTarget = target;
        lookingAtHitbox = false;
        pendingAttack = false;
        trackticks = 0;
        pitchAcceleration = 1.0f;
        rotationPoint = Vec3d.ZERO;
        rotationMotion = Vec3d.ZERO;
        fakeRotationTicks = 0;
        resolvedBox = null;
        if (mc.player != null) {
            rotationYaw = mc.player.getYaw();
            rotationPitch = mc.player.getPitch();
        }
    }

    private Vec3d getFlightAimPoint(Entity entity) {
        return entity.getEyePos();
    }

    public boolean isInAttackReach(Entity entity) {
        if (entity == null || mc.player == null) return false;
        Vec3d eye = mc.player.getEyePos();
        Box b = entity.getBoundingBox();
        double dx = Math.max(Math.max(b.minX - eye.x, 0.0), eye.x - b.maxX);
        double dy = Math.max(Math.max(b.minY - eye.y, 0.0), eye.y - b.maxY);
        double dz = Math.max(Math.max(b.minZ - eye.z, 0.0), eye.z - b.maxZ);
        double range = getRange();
        return dx * dx + dy * dy + dz * dz <= range * range;
    }

    public boolean attackIfReady() {
        if (!isEnabled() || mc.player == null || mc.world == null || target == null) return false;
        if (!(target instanceof LivingEntity) || !target.isAlive() || !haveWeapon()) return false;
        if (mc.player.age == lastAttackAge || !isInAttackReach(target) || !autoCrit()) return false;
        boolean aimed = skipRayTraceCheck() || checkRtx(rotationYaw, rotationPitch, getRange(), getWallRange(), rayTrace.getValue());
        if (!aimed) return false;
        executeAttack();
        return true;
    }

    private boolean isWeapon(ItemStack stack) {
        return stack.isIn(ItemTags.SWORDS) || stack.isIn(ItemTags.AXES) || stack.isOf(Items.TRIDENT);
    }

    private boolean haveWeapon() {
        if (mc.player == null) return false;
        if (!onlyWeapon.isEnabled()) return true;
        return switchMode.is("None")
                ? isWeapon(mc.player.getMainHandStack())
                : findHotbar(true) != -1 || findAxe(false) != -1;
    }

    private int findHotbar(boolean sword) {
        for (int i = 0; i < 9; i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (st.isEmpty()) continue;
            if (sword ? st.isIn(ItemTags.SWORDS) : st.isIn(ItemTags.AXES)) return i;
        }
        return -1;
    }

    // axe slot: hotbar first, then the main inventory (9..35) when withInventory is true
    private int findAxe(boolean withInventory) {
        int hot = findHotbar(false);
        if (hot != -1 || !withInventory) return hot;
        for (int i = 9; i < 36; i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (!st.isEmpty() && st.isIn(ItemTags.AXES)) return i;
        }
        return -1;
    }

    private boolean skipRayTraceCheck() {
        return rotationMode.is("None")
                || rayTrace.is("OFF")
                || rotationMode.is("Grim")
                || rotationMode.is("HvH")
                || rotationMode.is("Interact")
                && (interactTicks.getInt() <= 1
                || mc.world.getBlockCollisions(mc.player, mc.player.getBoundingBox().expand(-0.25, 0.0, -0.25).offset(0.0, 1.0, 0.0)).iterator().hasNext());
    }

    private void attack() {
        if (target == null) return;
        // never hit while a rocket slot swap holds the rocket in hand
        if (mc.player.isGliding() && SafeFirework.isBusy()) return;
        int prevSlot = switchMethod();
        mc.interactionManager.attackEntity(mc.player, target);
        swingHand();
        hitTicks = getHitTicks();
        lastAttackAge = mc.player.age;
        if (prevSlot != -1) {
            mc.player.getInventory().setSelectedSlot(prevSlot);
        }
        if (target != null && fakeRotation.isEnabled()) {
            double dx = target.getX() - mc.player.getX();
            double dy = target.getY() + target.getStandingEyeHeight() * 0.5 - (mc.player.getY() + mc.player.getStandingEyeHeight());
            double dz = target.getZ() - mc.player.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            fakeRotationAngles[0] = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0f;
            fakeRotationAngles[1] = (float) (-Math.toDegrees(Math.atan2(dy, dist)));
            fakeRotationTicks = 2;
        }
    }

    private boolean[] preAttack() {
        boolean blocking = mc.player.isUsingItem() && mc.player.isBlocking();
        if (blocking && unpressShield.isEnabled()) {
            sendPacket(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
        }
        boolean sprint = mc.player.isSprinting();
        if (sprint && dropSprint.isEnabled()) {
            disableSprint();
        }
        if (rotationMode.is("Grim")) {
            sendPacket(new PlayerMoveC2SPacket.Full(mc.player.getX(), mc.player.getY(), mc.player.getZ(), rotationYaw, rotationPitch, mc.player.isOnGround(), mc.player.horizontalCollision));
        }
        return new boolean[]{blocking, sprint};
    }

    private void postAttack(boolean block, boolean sprint) {
        if (sprint && returnSprint.isEnabled() && dropSprint.isEnabled()) {
            enableSprint();
        }
        if (block && unpressShield.isEnabled()) {
            mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND);
        }
        if (rotationMode.is("Grim")) {
            sendPacket(new PlayerMoveC2SPacket.Full(mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.player.getYaw(), mc.player.getPitch(), mc.player.isOnGround(), mc.player.horizontalCollision));
        }
    }

    private void sendPacket(Packet<?> packet) {
        if (mc.getNetworkHandler() != null) mc.getNetworkHandler().sendPacket(packet);
    }

    private void disableSprint() {
        mc.player.setSprinting(false);
        mc.options.sprintKey.setPressed(false);
        sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
    }

    private void enableSprint() {
        mc.player.setSprinting(true);
        mc.options.sprintKey.setPressed(true);
        sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));
    }

    // ---- resolver (client side position correction of other players, no mixin needed) ----
    private void recordHistory() {
        int max = Math.max(backTicks.getInt() + 2, 4);
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity) || e == mc.player || mc.player.squaredDistanceTo(e) > 1600.0) continue;
            ArrayDeque<Vec3d> h = history.computeIfAbsent(e.getId(), k -> new ArrayDeque<>());
            h.addLast(e.getEntityPos());
            while (h.size() > max) h.pollFirst();
        }
        if (mc.player.age % 100 == 0) {
            history.keySet().removeIf(id -> mc.world.getEntityById(id) == null);
        }
    }

    private Vec3d previousPos(ArrayDeque<Vec3d> h) {
        if (h == null || h.size() < 2) return null;
        Iterator<Vec3d> it = h.descendingIterator();
        it.next();
        return it.next();
    }

    private Vec3d deltaOf(Entity e) {
        ArrayDeque<Vec3d> h = history.get(e.getId());
        Vec3d prev = previousPos(h);
        return prev == null ? Vec3d.ZERO : e.getEntityPos().subtract(prev);
    }

    private void resolvePlayers() {
        if (resolver.is("Off")) return;
        resolverBackup.clear();
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (!(p instanceof OtherClientPlayerEntity)) continue;
            Vec3d cur = p.getEntityPos();
            ArrayDeque<Vec3d> h = history.get(p.getId());
            Vec3d next = cur;
            if (resolver.is("BackTrack")) {
                double min = 999.0;
                Vec3d best = null;
                if (h != null) {
                    for (Vec3d v : h) {
                        double d = mc.player.squaredDistanceTo(v.x, v.y, v.z);
                        if (d < min) {
                            min = d;
                            best = v;
                        }
                    }
                }
                if (best == null) continue;
                next = best;
            } else {
                Vec3d prev = previousPos(h);
                if (prev == null) continue;
                if (resolver.is("Advantage")) {
                    next = mc.player.squaredDistanceTo(prev) < mc.player.squaredDistanceTo(cur) ? prev : cur;
                } else {
                    next = cur.add(cur.subtract(prev));
                }
            }
            resolverBackup.put(p.getId(), cur);
            p.setPosition(next.x, next.y, next.z);
            if (p == target) resolvedBox = p.getBoundingBox();
        }
    }

    private void restorePlayers() {
        if (resolverBackup.isEmpty() || mc.world == null) {
            resolverBackup.clear();
            return;
        }
        for (Map.Entry<Integer, Vec3d> en : resolverBackup.entrySet()) {
            Entity e = mc.world.getEntityById(en.getKey());
            if (e != null) e.setPosition(en.getValue().x, en.getValue().y, en.getValue().z);
        }
        resolverBackup.clear();
    }

    private void handleKill() {
        if (target instanceof LivingEntity le && (le.getHealth() <= 0.0f || le.isDead())) {
            NotificationManager.push("Aura", "Target successfully neutralized!", true);
        }
    }

    private int switchMethod() {
        int prevSlot = -1;
        int sword = findHotbar(true);
        if (sword != -1 && !switchMode.is("None")) {
            if (switchMode.is("Silent")) {
                prevSlot = mc.player.getInventory().getSelectedSlot();
            }
            mc.player.getInventory().setSelectedSlot(sword);
        }
        return prevSlot;
    }

    private static float random(float min, float max) {
        return min + (float) Math.random() * (max - min);
    }

    private static double random(double min, double max) {
        return min + Math.random() * (max - min);
    }

    private int getHitTicks() {
        return oldDelay.isEnabled()
                ? 1 + (int) (20.0f / random((float) minCPS.getInt(), (float) maxCPS.getInt()))
                : (shouldRandomizeDelay() ? (int) random(11.0f, 13.0f) : attackTickLimit.getInt());
    }

    private boolean isInWeb() {
        Box b = mc.player.getBoundingBox();
        for (int x = MathHelper.floor(b.minX); x <= MathHelper.floor(b.maxX); x++) {
            for (int y = MathHelper.floor(b.minY); y <= MathHelper.floor(b.maxY); y++) {
                for (int z = MathHelper.floor(b.minZ); z <= MathHelper.floor(b.maxZ); z++) {
                    if (mc.world.getBlockState(new BlockPos(x, y, z)).isOf(Blocks.COBWEB)) return true;
                }
            }
        }
        return false;
    }

    private boolean autoCrit() {
        boolean reasonForSkipCrit = !smartCrit.isEnabled()
                || mc.player.getAbilities().flying
                || mc.player.isGliding()
                || mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
                || mc.player.hasStatusEffect(StatusEffects.SLOW_FALLING)
                || isInWeb();
        if (hitTicks > 0) return false;
        if (pauseInInventory.isEnabled() && mc.currentScreen instanceof InventoryScreen) return false;
        if (getAttackCooldown() < attackCooldown.getValue() && !oldDelay.isEnabled()) return false;

        boolean mergeWithSpeed = mc.player.isOnGround();
        if (!mc.options.jumpKey.isPressed() && mergeWithSpeed && !onlySpace.isEnabled() && !autoJump.isEnabled()) {
            return true;
        } else if (mc.player.isInLava() || mc.player.isSubmergedInWater()) {
            return true;
        } else if (!mc.options.jumpKey.isPressed() && isAboveWater()) {
            return true;
        } else if (mc.player.fallDistance > 1.0f && mc.player.fallDistance < 1.14) {
            return false;
        } else {
            return reasonForSkipCrit
                    || !mc.player.isOnGround()
                    && mc.player.fallDistance > (shouldRandomizeFallDistance() ? random(0.15f, 0.7f) : critFallDistance.getValue());
        }
    }

    private boolean shieldBreaker(boolean instant) {
        int axeSlot = findAxe(true);
        if (axeSlot == -1) return false;
        if (!shieldBreaker.isEnabled()) return false;
        if (!(target instanceof PlayerEntity pl)) return false;
        if (!pl.isUsingItem() && !instant) return false;
        if (pl.getOffHandStack().getItem() != Items.SHIELD && pl.getMainHandStack().getItem() != Items.SHIELD) return false;
        if (mc.player.isGliding() && SafeFirework.isBusy()) return false;

        int selected = mc.player.getInventory().getSelectedSlot();
        if (axeSlot >= 9) {
            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, axeSlot, selected, SlotActionType.SWAP, mc.player);
            sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
            mc.interactionManager.attackEntity(mc.player, target);
            swingHand();
            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, axeSlot, selected, SlotActionType.SWAP, mc.player);
            sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
        } else {
            sendPacket(new UpdateSelectedSlotC2SPacket(axeSlot));
            mc.interactionManager.attackEntity(mc.player, target);
            swingHand();
            sendPacket(new UpdateSelectedSlotC2SPacket(selected));
        }
        hitTicks = 10;
        return true;
    }

    private void swingHand() {
        if (attackHand.is("MainHand")) {
            mc.player.swingHand(Hand.MAIN_HAND);
        } else if (attackHand.is("OffHand")) {
            mc.player.swingHand(Hand.OFF_HAND);
        }
    }

    private boolean isAboveWater() {
        return mc.player.isSubmergedInWater()
                || mc.world.getBlockState(BlockPos.ofFloored(mc.player.getEntityPos().add(0.0, -0.4, 0.0))).getBlock() == Blocks.WATER;
    }

    // attack cooldown progress, 0..1, optionally scaled by the server tps
    private float getAttackCooldown() {
        float progress = mc.player.getAttackCooldownProgress(attackBaseTime.getFloat());
        if (tpsSync.isEnabled()) {
            float factor = TickRateSync.getTps() / 20.0f;
            if (factor > 0.05f) progress = MathHelper.clamp(progress / factor, 0.0f, 1.0f);
        }
        return progress;
    }

    // Focused: a player target stays locked from any distance until it dies, leaves the world or becomes a friend.
    // Range, wall and FOV checks never release it.
    private boolean keepFocused() {
        if (!(target instanceof PlayerEntity p) || mc.player == null || mc.world == null || !players.isEnabled()) return false;
        if (p == mc.player || !p.isAlive() || p.isDead() || p.isRemoved()) return false;
        if (mc.world.getEntityById(p.getId()) != p) return false;
        return !FriendManager.getInstance().isFriend(p.getName().getString());
    }

    private void updateTarget() {
        if (focused.isEnabled() && keepFocused()) return;
        Entity candidate = findTarget();
        if (target == null) {
            target = candidate;
        } else {
            if (sort.is("FOV") || !lockTarget.isEnabled()) {
                target = candidate;
            }
            if (candidate instanceof ProjectileEntity) {
                target = candidate;
            }
            if (target != null && skipEntity(target, true)) {
                target = null;
            }
        }
    }

    // ---- rotations ----
    private void calcRotations(boolean ready) {
        if (rotationMode.is("Netpot")) {
            calcNetpotRotations(target, ready);
        } else if (rotationMode.is("HvH")) {
            calcHvHRotations(target, ready);
        } else {
            if (ready) {
                trackticks = mc.world.getBlockCollisions(mc.player, mc.player.getBoundingBox().expand(-0.25, 0.0, -0.25).offset(0.0, 1.0, 0.0)).iterator().hasNext()
                        ? 1
                        : interactTicks.getInt();
            } else if (trackticks > 0) {
                trackticks--;
            }

            if (target == null) return;
            Vec3d targetVec;
            if (!mc.player.isGliding()) {
                targetVec = getLegitLook(target);
            } else {
                targetVec = getFlightAimPoint(target);
            }
            if (targetVec == null) return;

            pitchAcceleration = checkRtx(rotationYaw, rotationPitch, getRange() + aimRange.getFloat(), getRange() + aimRange.getFloat(), rayTrace.getValue())
                    ? aimedPitchStep.getFloat()
                    : (pitchAcceleration < maxPitchStep.getValue() ? pitchAcceleration * pitchAccelerate.getFloat() : maxPitchStep.getFloat());
            float deltaYawRaw = MathHelper.wrapDegrees(
                    (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(targetVec.z - mc.player.getZ(), targetVec.x - mc.player.getX())) - 90.0) - rotationYaw)
                    + (float) (wallsBypass.is("V2") && !ready && !mc.player.canSee(target) ? 20 : 0);
            float deltaPitchRaw = (float) (-Math.toDegrees(Math.atan2(
                    targetVec.y - (mc.player.getEntityPos().y + mc.player.getEyeHeight(mc.player.getPose())),
                    Math.sqrt(Math.pow(targetVec.x - mc.player.getX(), 2.0) + Math.pow(targetVec.z - mc.player.getZ(), 2.0))))) - rotationPitch;

            float yawStep = !rotationMode.is("Track") ? 360.0f : random((float) minYawStep.getInt(), (float) maxYawStep.getInt());
            float pitchStep = !rotationMode.is("Track") ? 180.0f : (glideTicks > 5 ? 180.0f : pitchAcceleration + random(-1.0f, 1.0f));

            if (ready) {
                if (accelerateOnHit.is("Yaw")) {
                    yawStep = 180.0f;
                } else if (accelerateOnHit.is("Pitch")) {
                    pitchStep = 90.0f;
                } else if (accelerateOnHit.is("Both")) {
                    yawStep = 180.0f;
                    pitchStep = 90.0f;
                }
            }

            if (mc.player.isGliding() && elytraTarget.isEnabled()) {
                float turnCap = elytraMaxTurn.getFloat();
                yawStep = Math.min(yawStep, turnCap);
                pitchStep = Math.min(pitchStep, turnCap * 0.6f);
            }

            float deltaYaw = MathHelper.clamp(MathHelper.abs(deltaYawRaw), 0.0f, yawStep);
            float deltaPitch = MathHelper.clamp(deltaPitchRaw, -pitchStep, pitchStep);
            float newYaw = rotationYaw + (deltaYawRaw > 0.0f ? deltaYaw : (deltaYawRaw < 0.0f ? -deltaYaw : 0.0f));
            float newPitch = MathHelper.clamp(rotationPitch + deltaPitch, -90.0f, 90.0f);
            float gcd = (float) (Math.pow(mc.options.getMouseSensitivity().getValue() * 0.6 + 0.2, 3.0) * 1.2);

            if (trackticks <= 0 && !rotationMode.is("Track")) {
                rotationYaw = mc.player.getYaw();
                rotationPitch = mc.player.getPitch();
            } else if (gcd > 1.0E-4f) {
                float rawDeltaYaw = newYaw - rotationYaw;
                float rawDeltaPitch = newPitch - rotationPitch;
                float deltaYawGCD = (float) (Math.floor(Math.abs(rawDeltaYaw) / gcd) * gcd * Math.signum(rawDeltaYaw));
                float deltaPitchGCD = (float) (Math.floor(Math.abs(rawDeltaPitch) / gcd) * gcd * Math.signum(rawDeltaPitch));
                if (deltaYawGCD == 0.0f && Math.abs(rawDeltaYaw) > 1.0E-4f) {
                    deltaYawGCD = gcd * Math.signum(rawDeltaYaw);
                }
                if (deltaPitchGCD == 0.0f && Math.abs(rawDeltaPitch) > 1.0E-4f) {
                    deltaPitchGCD = gcd * Math.signum(rawDeltaPitch);
                }
                rotationYaw += deltaYawGCD;
                rotationPitch = MathHelper.clamp(rotationPitch + deltaPitchGCD, -90.0f, 90.0f);
            } else {
                rotationYaw = newYaw;
                rotationPitch = newPitch;
            }

            lookingAtHitbox = checkRtx(rotationYaw, rotationPitch, getRange(), getWallRange(), rayTrace.getValue());
        }
    }

    private void calcNetpotRotations(Entity target, boolean ready) {
        if (target == null || mc.player == null) return;
        if (netpotTrackedTarget != target) {
            netpotTrackedTarget = target instanceof LivingEntity le ? le : null;
            netpotTargetAcquiredTime = System.currentTimeMillis();
            netpotReactionDone = false;
            netpotReactionDelayMs = 80 + (int) (Math.random() * 120.0);
            netpotNoiseAngle = (float) (Math.random() * Math.PI * 2.0);
            netpotCurrentYaw = rotationYaw;
            netpotCurrentPitch = rotationPitch;
            netpotVelocityYaw = 0.0f;
            netpotVelocityPitch = 0.0f;
        }

        long elapsed = System.currentTimeMillis() - netpotTargetAcquiredTime;
        if (!netpotReactionDone) {
            if (elapsed < (long) netpotReactionDelayMs) {
                netpotNoiseAngle += 0.06f;
                rotationYaw = rotationYaw + (float) (Math.sin(netpotNoiseAngle) * 0.008);
                rotationPitch = rotationPitch + (float) (Math.cos(netpotNoiseAngle * 1.3) * 0.005);
                lookingAtHitbox = false;
                return;
            }
            netpotReactionDone = true;
        }

        Vec3d eyePos = mc.player.getEyePos();
        boolean targetFlying = target instanceof LivingEntity le2 && le2.isGliding();
        Vec3d aimPoint;
        if (!mc.player.isGliding() && !targetFlying) {
            double bodyFraction = 0.6;
            double bY = target.getY() + target.getEyeHeight(target.getPose()) * bodyFraction;
            Vec3d bodyCenter = new Vec3d(target.getX(), bY, target.getZ());
            aimPoint = bodyCenter.add(deltaOf(target).multiply(2.5));
        } else {
            aimPoint = getFlightAimPoint(target);
        }

        netpotNoiseAngle += 0.09f;
        double noiseX = Math.sin(netpotNoiseAngle) * 0.022;
        double noiseY = Math.cos(netpotNoiseAngle * 0.91) * 0.015;
        double noiseZ = Math.sin(netpotNoiseAngle * 1.1) * 0.022;
        aimPoint = aimPoint.add(noiseX, noiseY, noiseZ);
        double dx = aimPoint.x - eyePos.x;
        double dy = aimPoint.y - eyePos.y;
        double dz = aimPoint.z - eyePos.z;
        double dxz = Math.sqrt(dx * dx + dz * dz);
        float targetYaw = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float targetPitch = (float) MathHelper.clamp(-Math.toDegrees(Math.atan2(dy, dxz)), -90.0, 90.0);
        float dYaw = MathHelper.wrapDegrees(targetYaw - netpotCurrentYaw);
        float dPitch = targetPitch - netpotCurrentPitch;
        float angularDist = (float) Math.hypot(dYaw, dPitch);
        float springStrength = ready ? 0.32f : 0.22f;
        float dampening = 0.78f;
        float distFactor = MathHelper.clamp(angularDist / 30.0f, 0.0f, 1.0f);
        float accel = springStrength * (0.5f + distFactor * 1.5f);
        netpotVelocityYaw = netpotVelocityYaw * dampening + dYaw * accel;
        netpotVelocityPitch = netpotVelocityPitch * dampening + dPitch * accel;
        netpotVelocityYaw = MathHelper.clamp(netpotVelocityYaw, -20.0f, 20.0f);
        netpotVelocityPitch = MathHelper.clamp(netpotVelocityPitch, -15.0f, 15.0f);
        netpotCurrentYaw = netpotCurrentYaw + netpotVelocityYaw;
        netpotCurrentPitch = MathHelper.clamp(netpotCurrentPitch + netpotVelocityPitch, -90.0f, 90.0f);

        double sensD = mc.options.getMouseSensitivity().getValue();
        float gcd = (float) (Math.pow(sensD * 0.6 + 0.2, 3.0) * 8.0);
        if (gcd > 0.001f) {
            float rawDY = netpotCurrentYaw - netpotLastSentYaw;
            float rawDP = netpotCurrentPitch - netpotLastSentPitch;
            float stepY = (float) Math.round(rawDY / gcd) * gcd;
            float stepP = (float) Math.round(rawDP / gcd) * gcd;
            if (stepY == 0.0f && Math.abs(rawDY) > 0.001f) stepY = gcd * Math.signum(rawDY);
            if (stepP == 0.0f && Math.abs(rawDP) > 0.001f) stepP = gcd * Math.signum(rawDP);
            netpotLastSentYaw += stepY;
            netpotLastSentPitch = MathHelper.clamp(netpotLastSentPitch + stepP, -90.0f, 90.0f);
        } else {
            netpotLastSentYaw = netpotCurrentYaw;
            netpotLastSentPitch = MathHelper.clamp(netpotCurrentPitch, -90.0f, 90.0f);
        }

        rotationYaw = netpotLastSentYaw;
        rotationPitch = netpotLastSentPitch;
        lookingAtHitbox = checkRtx(rotationYaw, rotationPitch, getRange(), getWallRange(), rayTrace.getValue());
        if (!lookingAtHitbox) {
            float yawDiff = Math.abs(MathHelper.wrapDegrees(rotationYaw - targetYaw));
            float pitchDiff = Math.abs(rotationPitch - targetPitch);
            boolean anyGliding = mc.player.isGliding() || targetFlying;
            float maxYaw = anyGliding ? 45.0f : 25.0f;
            float maxPitch = anyGliding ? 40.0f : 30.0f;
            if (yawDiff <= maxYaw && pitchDiff <= maxPitch) lookingAtHitbox = true;
        }
    }

    private void calcHvHRotations(Entity target, boolean ready) {
        if (target == null || mc.player == null) return;
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d aimPoint;
        if (!mc.player.isGliding()) {
            Box bb = target.getBoundingBox();
            double clampedX = MathHelper.clamp(eyePos.x, bb.minX + 0.05, bb.maxX - 0.05);
            double clampedY = MathHelper.clamp(eyePos.y, bb.minY + 0.1, bb.maxY - 0.1);
            double clampedZ = MathHelper.clamp(eyePos.z, bb.minZ + 0.05, bb.maxZ - 0.05);
            aimPoint = new Vec3d(clampedX, clampedY, clampedZ);
            Vec3d vel = deltaOf(target);
            if (vel.lengthSquared() > 1.0E-4) {
                aimPoint = aimPoint.add(vel.multiply(1.5));
            }
        } else {
            aimPoint = getFlightAimPoint(target);
        }

        double dx = aimPoint.x - eyePos.x;
        double dy = aimPoint.y - eyePos.y;
        double dz = aimPoint.z - eyePos.z;
        double distXZ = Math.sqrt(dx * dx + dz * dz);
        float targetYaw = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float targetPitch = (float) MathHelper.clamp(-Math.toDegrees(Math.atan2(dy, distXZ)), -90.0, 90.0);
        float yawStep = ready ? 360.0f : 180.0f;
        float pitchStep = ready ? 180.0f : 90.0f;
        float deltaYaw = MathHelper.wrapDegrees(targetYaw - rotationYaw);
        float deltaPitch = targetPitch - rotationPitch;
        float clampedDeltaYaw = MathHelper.clamp(deltaYaw, -yawStep, yawStep);
        float clampedDeltaPitch = MathHelper.clamp(deltaPitch, -pitchStep, pitchStep);
        float newYaw = rotationYaw + clampedDeltaYaw;
        float newPitch = MathHelper.clamp(rotationPitch + clampedDeltaPitch, -90.0f, 90.0f);
        float gcd = (float) (Math.pow(mc.options.getMouseSensitivity().getValue() * 0.6 + 0.2, 3.0) * 1.2);
        if (gcd > 1.0E-4f) {
            float rawDY = newYaw - rotationYaw;
            float rawDP = newPitch - rotationPitch;
            float stepY = (float) Math.round(rawDY / gcd) * gcd;
            float stepP = (float) Math.round(rawDP / gcd) * gcd;
            if (stepY == 0.0f && Math.abs(rawDY) > 1.0E-4f) stepY = gcd * Math.signum(rawDY);
            if (stepP == 0.0f && Math.abs(rawDP) > 1.0E-4f) stepP = gcd * Math.signum(rawDP);
            rotationYaw += stepY;
            rotationPitch = MathHelper.clamp(rotationPitch + stepP, -90.0f, 90.0f);
        } else {
            rotationYaw = newYaw;
            rotationPitch = newPitch;
        }

        lookingAtHitbox = checkRtx(rotationYaw, rotationPitch, getRange(), getWallRange(), rayTrace.getValue());
        if (ready) lookingAtHitbox = true;
    }

    private Vec3d getLegitLook(Entity target) {
        float minMotionXZ = 0.003f;
        float maxMotionXZ = 0.03f;
        float minMotionY = 0.001f;
        float maxMotionY = 0.03f;
        double lengthX = target.getBoundingBox().getLengthX();
        double lengthY = target.getBoundingBox().getLengthY();
        double lengthZ = target.getBoundingBox().getLengthZ();
        if (rotationMotion.equals(Vec3d.ZERO)) {
            rotationMotion = new Vec3d(random(-0.05f, 0.05f), random(-0.05f, 0.05f), random(-0.05f, 0.05f));
        }

        rotationPoint = rotationPoint.add(rotationMotion);
        if (rotationPoint.x >= (lengthX - 0.05) / 2.0) {
            rotationMotion = new Vec3d(-random(minMotionXZ, maxMotionXZ), rotationMotion.y, rotationMotion.z);
        }
        if (rotationPoint.y >= lengthY) {
            rotationMotion = new Vec3d(rotationMotion.x, -random(minMotionY, maxMotionY), rotationMotion.z);
        }
        if (rotationPoint.z >= (lengthZ - 0.05) / 2.0) {
            rotationMotion = new Vec3d(rotationMotion.x, rotationMotion.y, -random(minMotionXZ, maxMotionXZ));
        }
        if (rotationPoint.x <= -(lengthX - 0.05) / 2.0) {
            rotationMotion = new Vec3d(random(minMotionXZ, 0.03f), rotationMotion.y, rotationMotion.z);
        }
        if (rotationPoint.y <= 0.05) {
            rotationMotion = new Vec3d(rotationMotion.x, random(minMotionY, maxMotionY), rotationMotion.z);
        }
        if (rotationPoint.z <= -(lengthZ - 0.05) / 2.0) {
            rotationMotion = new Vec3d(rotationMotion.x, rotationMotion.y, random(minMotionXZ, maxMotionXZ));
        }

        if (!mc.player.canSee(target)) {
            if (wallsBypass.is("V1")) {
                return target.getEntityPos().add(random(-0.15, 0.15), lengthY, random(-0.15, 0.15));
            }
            if (wallsBypass.is("MerySultan")) {
                double jitterX = random(-0.08, 0.08);
                double jitterZ = random(-0.08, 0.08);
                double merySultanY = lengthY * 0.92 + random(-0.04, 0.04);
                return target.getEntityPos().add(jitterX, merySultanY, jitterZ);
            }
        }

        if (!checkRtx(rotationYaw, rotationPitch, getRange(), getWallRange(), rayTrace.getValue())) {
            float eyeH = target.getEyeHeight(target.getPose());
            Vec3d center = target.getEntityPos().add(0.0, eyeH / 2.0f, 0.0);
            float[] rotation1 = RotationUtil.getRotations(center);
            if (squaredDistanceFromEyes(center) <= attackRange.getValue() * attackRange.getValue()
                    && checkRtx(rotation1[0], rotation1[1], getRange(), 0.0f, rayTrace.getValue())) {
                rotationPoint = new Vec3d(random(-0.1f, 0.1f), eyeH / random(1.8f, 2.5f), random(-0.1f, 0.1f));
            } else {
                Vec3d eye = target.getEyePos();
                float[] eyeRot = RotationUtil.getRotations(eye);
                if (squaredDistanceFromEyes(eye) <= attackRange.getValue() * attackRange.getValue()
                        && checkRtx(eyeRot[0], eyeRot[1], getRange(), 0.0f, rayTrace.getValue())) {
                    rotationPoint = new Vec3d(0.0, eyeH * 0.9f, 0.0);
                } else {
                    float halfBox = (float) (lengthX / 2.0);
                    for (float x1 : new float[]{-halfBox * 0.8f, 0.0f, halfBox * 0.8f}) {
                        for (float z1 : new float[]{-halfBox * 0.8f, 0.0f, halfBox * 0.8f}) {
                            for (float y1 : new float[]{0.3f, eyeH * 0.5f, eyeH * 0.85f}) {
                                Vec3d v1 = new Vec3d(target.getX() + x1, target.getY() + y1, target.getZ() + z1);
                                if (squaredDistanceFromEyes(v1) > attackRange.getValue() * attackRange.getValue()) continue;
                                float[] rotation = RotationUtil.getRotations(v1);
                                if (checkRtx(rotation[0], rotation[1], getRange(), 0.0f, rayTrace.getValue())) {
                                    rotationPoint = new Vec3d(x1, y1, z1);
                                    return target.getEntityPos().add(rotationPoint);
                                }
                            }
                        }
                    }
                }
            }
        }
        return target.getEntityPos().add(rotationPoint);
    }

    // ---- ray trace helpers ----
    private double squaredDistanceFromEyes(Vec3d vec) {
        return mc.player.getEyePos().squaredDistanceTo(vec);
    }

    private static Vec3d lookVector(float yaw, float pitch) {
        float f = pitch * 0.017453292f;
        float g = -yaw * 0.017453292f;
        float h = MathHelper.cos(g);
        float i = MathHelper.sin(g);
        float j = MathHelper.cos(f);
        float k = MathHelper.sin(f);
        return new Vec3d(i * j, -k, h * j);
    }

    // Is the (yaw, pitch) ray hitting the target (or any entity when RayTrace is AllEntities) within distance,
    // with walls only allowed inside wallDistance.
    private boolean checkRtx(float yaw, float pitch, float distance, float wallDistance, String mode) {
        if (mc.player == null || mc.world == null) return false;
        if ("OFF".equalsIgnoreCase(mode)) return true;
        Vec3d start = mc.player.getEyePos();
        Vec3d dir = lookVector(yaw, pitch);
        Vec3d end = start.add(dir.x * distance, dir.y * distance, dir.z * distance);

        double blockDistSq = Double.MAX_VALUE;
        var blockHit = mc.world.raycast(new RaycastContext(start, end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, mc.player));
        if (blockHit != null && blockHit.getType() == HitResult.Type.BLOCK) {
            blockDistSq = start.squaredDistanceTo(blockHit.getPos());
        }

        Box area = mc.player.getBoundingBox().stretch(dir.multiply(distance)).expand(1.0, 1.0, 1.0);
        Entity nearest = null;
        double nearestSq = Double.MAX_VALUE;
        for (Entity e : mc.world.getOtherEntities(mc.player, area, ent -> !ent.isSpectator() && ent.canHit())) {
            Box b = e.getBoundingBox().expand(e.getTargetingMargin());
            Vec3d hit;
            if (b.contains(start)) {
                hit = start;
            } else {
                Optional<Vec3d> r = b.raycast(start, end);
                if (r.isEmpty()) continue;
                hit = r.get();
            }
            double d = start.squaredDistanceTo(hit);
            if (d < nearestSq) {
                nearestSq = d;
                nearest = e;
            }
        }
        if (nearest == null) return false;
        if ("OnlyTarget".equalsIgnoreCase(mode) && nearest != target) return false;
        if (blockDistSq < nearestSq) {
            return Math.sqrt(nearestSq) <= wallDistance;
        }
        return true;
    }

    private boolean isVecInFov(Vec3d vec) {
        float[] angle = RotationUtil.getRotations(vec);
        return Math.abs(MathHelper.wrapDegrees(angle[0] - mc.player.getYaw())) <= fov.getValue();
    }

    // ---- targets ----
    private float getSquaredRotateDistance() {
        float dst = targetDistance.getFloat();
        dst += aimRange.getFloat();
        if (mc.player.isGliding() && target != null) {
            dst += 4.0f;
        }
        if (!rotationMode.is("Track") && !rotationMode.is("HvH") || rayTrace.is("OFF")) {
            dst = targetDistance.getFloat();
        }
        return dst * dst;
    }

    private boolean isInRange(Entity entity) {
        if (entity == null) return false;
        double maxDistSq = getSquaredRotateDistance();
        if (squaredDistanceFromEyes(entity.getEyePos()) > maxDistSq + 16.0 && squaredDistanceFromEyes(entity.getEntityPos()) > maxDistSq + 16.0) {
            return false;
        }
        if (!rayTrace.is("OFF") && !(getWallRange() >= getRange())) {
            float maxDist = (float) Math.sqrt(maxDistSq);
            List<Vec3d> points = new ArrayList<>();
            points.add(entity.getEyePos());
            points.add(entity.getBoundingBox().getCenter());
            points.add(entity.getEntityPos().add(0.0, entity.getEyeHeight(entity.getPose()) * 0.5, 0.0));
            Box bb = entity.getBoundingBox();
            points.add(new Vec3d(bb.minX, bb.maxY, bb.minZ));
            points.add(new Vec3d(bb.maxX, bb.maxY, bb.maxZ));
            points.add(new Vec3d(bb.minX, bb.minY + 0.3, bb.maxZ));
            points.add(new Vec3d(bb.maxX, bb.minY + 0.3, bb.minZ));
            for (Vec3d p : points) {
                if (squaredDistanceFromEyes(p) > maxDistSq) continue;
                float[] rot = RotationUtil.getRotations(p);
                if (checkRtx(rot[0], rot[1], maxDist, getWallRange(), rayTrace.getValue())) return true;
            }
            return false;
        }
        return squaredDistanceFromEyes(entity.getEyePos()) <= maxDistSq || squaredDistanceFromEyes(entity.getEntityPos()) <= maxDistSq;
    }

    private float armorValue(LivingEntity e) {
        float v = 0.0f;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack armor = e.getEquippedStack(slot);
            if (!armor.isEmpty() && armor.getMaxDamage() > 0) {
                v += (float) (armor.getMaxDamage() - armor.getDamage()) / (float) armor.getMaxDamage();
            }
        }
        return v;
    }

    private Entity findTarget() {
        List<LivingEntity> firstStage = new ArrayList<>();
        for (Entity ent : mc.world.getEntities()) {
            if ((ent instanceof ShulkerBulletEntity || ent instanceof FireballEntity) && ent.isAlive() && isInRange(ent) && projectiles.isEnabled()) {
                return ent;
            }
            if (ent instanceof LivingEntity le && !skipEntity(ent, !(focused.isEnabled() && ent instanceof PlayerEntity))) {
                firstStage.add(le);
            }
        }
        if (firstStage.isEmpty()) return null;
        if (focused.isEnabled()) {
            List<LivingEntity> onlyPlayers = new ArrayList<>();
            for (LivingEntity le : firstStage) {
                if (le instanceof PlayerEntity) onlyPlayers.add(le);
            }
            if (!onlyPlayers.isEmpty()) firstStage = onlyPlayers;
        }
        Comparator<LivingEntity> cmp;
        boolean max = false;
        switch (sort.getValue()) {
            case "HighestDistance" -> {
                cmp = Comparator.comparingDouble(e -> mc.player.squaredDistanceTo(e.getEntityPos()));
                max = true;
            }
            case "LowestHealth" -> cmp = Comparator.comparingDouble(e -> e.getHealth() + e.getAbsorptionAmount());
            case "HighestHealth" -> {
                cmp = Comparator.comparingDouble(e -> e.getHealth() + e.getAbsorptionAmount());
                max = true;
            }
            case "LowestDurability" -> cmp = Comparator.comparingDouble(this::armorValue);
            case "HighestDurability" -> {
                cmp = Comparator.comparingDouble(this::armorValue);
                max = true;
            }
            case "FOV" -> cmp = Comparator.comparingDouble(this::getFovAngle);
            default -> cmp = Comparator.comparingDouble(e -> mc.player.squaredDistanceTo(e.getEntityPos()));
        }
        LivingEntity best = null;
        for (LivingEntity e : firstStage) {
            if (best == null) {
                best = e;
                continue;
            }
            int c = cmp.compare(e, best);
            if (max ? c > 0 : c < 0) best = e;
        }
        return best;
    }

    // checkRange false: only the entity filters (used by findChaseTarget, which has its own distance)
    private boolean skipEntity(Entity entity, boolean checkRange) {
        if (isBullet(entity)) return false;
        if (!(entity instanceof LivingEntity ent)) return true;
        if (ent.isDead() || !entity.isAlive()) return true;
        if (entity instanceof ArmorStandEntity) return true;
        if (entity instanceof CatEntity) return true;
        if (skipNotSelected(entity)) return true;
        if (!focused.isEnabled() && !isVecInFov(ent.getEntityPos())) return true;
        if (entity instanceof PlayerEntity player) {
            if (player == mc.player || FriendManager.getInstance().isFriend(player.getName().getString())) return true;
            if (player.isCreative() && ignoreCreative.isEnabled()) return true;
            if (player.getArmor() == 0 && ignoreNaked.isEnabled()) return true;
            if (player.isInvisible() && ignoreInvisible.isEnabled()) return true;
            if (player.getTeamColorValue() == mc.player.getTeamColorValue() && ignoreTeam.isEnabled() && mc.player.getTeamColorValue() != 16777215) return true;
        }
        return (checkRange && !isInRange(entity)) || (entity.hasCustomName() && ignoreNamed.isEnabled());
    }

    private boolean isBullet(Entity entity) {
        return (entity instanceof ShulkerBulletEntity || entity instanceof FireballEntity)
                && entity.isAlive()
                && squaredDistanceFromEyes(entity.getEntityPos()) < getSquaredRotateDistance()
                && projectiles.isEnabled();
    }

    private boolean skipNotSelected(Entity entity) {
        if (entity instanceof SlimeEntity && !slimes.isEnabled()) return true;
        if (entity instanceof HostileEntity he) {
            if (!hostiles.isEnabled()) return true;
            if (onlyAngry.isEnabled()) return he.getTarget() != mc.player;
        }
        if (entity instanceof PlayerEntity && !players.isEnabled()) return true;
        if (entity instanceof VillagerEntity && !villagers.isEnabled()) return true;
        return entity instanceof MobEntity && !mobs.isEnabled() ? true : entity instanceof AnimalEntity && !animals.isEnabled();
    }

    private float getFovAngle(LivingEntity e) {
        double difX = e.getX() - mc.player.getX();
        double difZ = e.getZ() - mc.player.getZ();
        float yaw = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(difZ, difX)) - 90.0);
        return Math.abs(yaw - MathHelper.wrapDegrees(mc.player.getYaw()));
    }

    private boolean shouldRandomizeDelay() {
        return randomHitDelay.isEnabled() && (mc.player.isOnGround() || mc.player.fallDistance < 0.12f || mc.player.isSwimming() || mc.player.isGliding());
    }

    private boolean shouldRandomizeFallDistance() {
        return randomHitDelay.isEnabled() && !shouldRandomizeDelay();
    }
}
