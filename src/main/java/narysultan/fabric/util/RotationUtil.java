package narysultan.fabric.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class RotationUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private RotationUtil() {}

    public static float[] getRotations(Vec3d target) {
        if (mc.player == null) return new float[]{0.0f, 0.0f};
        Vec3d eyes = mc.player.getCameraPosVec(1.0f);
        double dx = target.x - eyes.x;
        double dy = target.y - eyes.y;
        double dz = target.z - eyes.z;
        double distXZ = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0f;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, distXZ));
        return new float[]{MathHelper.wrapDegrees(yaw), MathHelper.clamp(pitch, -90.0f, 90.0f)};
    }

    public static float[] getRotations(Entity entity) {
        return getRotations(entity.getEntityPos().add(0.0, entity.getHeight() * 0.5, 0.0));
    }

    public static float getGCD() {
        double sens = mc.options.getMouseSensitivity().getValue() * 0.6 + 0.2;
        return (float) (sens * sens * sens * 8.0 * 0.15);
    }

    public static float fixGCD(float current, float target) {
        float gcd = getGCD();
        if (gcd <= 0.0f) return target;
        float delta = MathHelper.wrapDegrees(target - current);
        return current + Math.round(delta / gcd) * gcd;
    }

    public static float[] applyGCD(float prevYaw, float prevPitch, float targetYaw, float targetPitch) {
        return new float[]{
            fixGCD(prevYaw, targetYaw),
            MathHelper.clamp(fixGCD(prevPitch, targetPitch), -90.0f, 90.0f)
        };
    }
}
