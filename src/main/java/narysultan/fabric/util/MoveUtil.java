package narysultan.fabric.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

public final class MoveUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private MoveUtil() {}

    public static boolean isMoving() {
        return mc.player != null && (mc.player.forwardSpeed != 0.0f || mc.player.sidewaysSpeed != 0.0f);
    }

    public static double getSpeed() {
        if (mc.player == null) return 0.0;
        return Math.hypot(mc.player.getVelocity().x, mc.player.getVelocity().z);
    }

    public static void setSpeed(double speed) {
        if (mc.player == null) return;
        float yaw = getMoveYaw();
        mc.player.setVelocity(-Math.sin(yaw) * speed, mc.player.getVelocity().y, Math.cos(yaw) * speed);
    }

    public static float getMoveYaw() {
        if (mc.player == null) return 0.0f;
        float yaw = mc.player.getYaw();
        float forward = mc.player.forwardSpeed;
        float strafe = mc.player.sidewaysSpeed;
        if (forward < 0.0f) yaw += 180.0f;
        float factor = forward < 0.0f ? -0.5f : (forward > 0.0f ? 0.5f : 1.0f);
        if (strafe > 0.0f) yaw -= 90.0f * factor;
        if (strafe < 0.0f) yaw += 90.0f * factor;
        return (float) Math.toRadians(MathHelper.wrapDegrees(yaw));
    }
}
