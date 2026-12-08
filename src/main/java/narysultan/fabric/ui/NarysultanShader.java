package narysultan.fabric.ui;

import net.minecraft.client.MinecraftClient;

public final class NarysultanShader {
    private static float scaleOverride = -1.0f;

    private NarysultanShader() {}

    public static void setScaleOverride(float scale) {
        scaleOverride = scale;
    }

    public static void clearScaleOverride() {
        scaleOverride = -1.0f;
    }

    public static double getEffectiveScale() {
        if (scaleOverride > 0.0f) return scaleOverride;
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc != null && mc.getWindow() != null ? mc.getWindow().getScaleFactor() : 1.0;
    }
}
