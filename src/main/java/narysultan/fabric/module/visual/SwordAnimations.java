package narysultan.fabric.module.visual;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.ModeSetting;

@ModuleInfo(name = "SwordAnimations", category = Category.VISUAL)
public class SwordAnimations extends Module {
    public final ModeSetting mode = addSetting(new ModeSetting("Mode", "Smooth", "Smooth", "Spin", "Slide"));

    public void applySwing(MatrixStack matrices, float swingProgress) {
        float angle = (float) Math.sin(swingProgress * Math.PI);
        if (mode.is("Spin")) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(swingProgress * 360.0f));
        } else if (mode.is("Slide")) {
            matrices.translate(0.0f, -0.15f * angle, -0.2f * angle);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-45.0f * angle));
        } else {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-25.0f * angle));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-35.0f * angle));
        }
    }
}
