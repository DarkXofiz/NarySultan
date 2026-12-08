package narysultan.fabric.module.visual;

import net.minecraft.client.util.math.MatrixStack;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "ViewModel", category = Category.VISUAL)
public class ViewModel extends Module {
    public final SliderSetting rightX = addSetting(new SliderSetting("RightX", 0.0, -1.0, 1.0, 0.05));
    public final SliderSetting rightY = addSetting(new SliderSetting("RightY", 0.0, -1.0, 1.0, 0.05));
    public final SliderSetting rightZ = addSetting(new SliderSetting("RightZ", 0.0, -1.0, 1.0, 0.05));

    public void applyTransform(MatrixStack matrices, boolean mainHand) {
        if (mainHand) {
            matrices.translate(rightX.getFloat(), rightY.getFloat(), rightZ.getFloat());
        } else {
            matrices.translate(-rightX.getFloat(), rightY.getFloat(), rightZ.getFloat());
        }
    }
}
