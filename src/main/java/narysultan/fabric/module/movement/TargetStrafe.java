package narysultan.fabric.module.movement;

import net.minecraft.entity.LivingEntity;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.module.combat.Aura;
import narysultan.fabric.setting.BooleanSetting;
import narysultan.fabric.setting.SliderSetting;
import narysultan.fabric.util.MoveUtil;
import narysultan.fabric.util.RotationUtil;

@ModuleInfo(name = "TargetStrafe", category = Category.MOVEMENT)
public class TargetStrafe extends Module {
    public final BooleanSetting autoJump = addSetting(new BooleanSetting("AutoJump", true));
    public final BooleanSetting squeezeInTarget = addSetting(new BooleanSetting("SqueezeInTarget", true));
    public final SliderSetting distance = addSetting(new SliderSetting("Distance", 2.0, 0.5, 5.0, 0.25));
    public final SliderSetting speed = addSetting(new SliderSetting("Speed", 0.28, 0.15, 0.6, 0.01));

    private int direction = 1;

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        Aura aura = ModuleManager.getInstance().get(Aura.class);
        if (aura == null || !aura.isEnabled() || aura.getTarget() == null) return;

        LivingEntity target = aura.getTarget();
        if (mc.player.horizontalCollision) direction = -direction;
        if (autoJump.isEnabled() && mc.player.isOnGround()) mc.player.jump();

        float yaw = RotationUtil.getRotations(target)[0];
        double dist = mc.player.distanceTo(target);
        float strafeAngle = dist > distance.getValue() ? 45.0f : (squeezeInTarget.isEnabled() && dist < 0.8 ? 110.0f : 90.0f);
        double rad = Math.toRadians(yaw + strafeAngle * direction);
        mc.player.setVelocity(-Math.sin(rad) * speed.getValue(), mc.player.getVelocity().y, Math.cos(rad) * speed.getValue());
    }
}
