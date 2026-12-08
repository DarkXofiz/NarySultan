package narysultan.fabric.module.combat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.manager.FriendManager;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;
import narysultan.fabric.util.RotationUtil;

@ModuleInfo(name = "AimBot", category = Category.COMBAT)
public class AimBot extends Module {
    public final SliderSetting predictionFactor = addSetting(new SliderSetting("PredictionFactor", 1.0, 0.0, 5.0, 0.01));
    public final SliderSetting fov = addSetting(new SliderSetting("FOV", 180.0, 10.0, 180.0, 5.0));
    public final SliderSetting distance = addSetting(new SliderSetting("Distance", 30.0, 2.0, 90.0, 2.0));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;
        double maxDistSq = distance.getValue() * distance.getValue();
        LivingEntity best = null;
        double bestFov = fov.getValue();

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof PlayerEntity) || e == mc.player || !e.isAlive()) continue;
            PlayerEntity p = (PlayerEntity) e;
            if (FriendManager.getInstance().isFriend(p.getGameProfile().name())) continue;
            if (mc.player.squaredDistanceTo(p) > maxDistSq) continue;

            Vec3d pred = p.getEntityPos().add(0.0, p.getHeight() * 0.5, 0.0).add(p.getVelocity().multiply(predictionFactor.getValue()));
            float[] rot = RotationUtil.getRotations(pred);
            double delta = Math.abs(MathHelper.wrapDegrees(rot[0] - mc.player.getYaw()));
            if (delta <= bestFov) {
                bestFov = delta;
                best = p;
            }
        }

        if (best != null) {
            Vec3d pred = best.getEntityPos().add(0.0, best.getHeight() * 0.5, 0.0).add(best.getVelocity().multiply(predictionFactor.getValue()));
            float[] rot = RotationUtil.getRotations(pred);
            float[] gcd = RotationUtil.applyGCD(mc.player.getYaw(), mc.player.getPitch(), rot[0], rot[1]);
            mc.player.setYaw(gcd[0]);
            mc.player.setPitch(gcd[1]);
        }
    }
}
