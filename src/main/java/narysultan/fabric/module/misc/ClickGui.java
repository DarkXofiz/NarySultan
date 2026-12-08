package narysultan.fabric.module.misc;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.ui.ClickGuiScreen;
import org.lwjgl.glfw.GLFW;

@ModuleInfo(name = "ClickGui", category = Category.MISC, key = GLFW.GLFW_KEY_RIGHT_SHIFT, hidden = true)
public class ClickGui extends Module {
    private final ClickGuiScreen screen = new ClickGuiScreen();

    @Override
    protected void onEnable() {
        if (mc != null) {
            mc.setScreen(screen);
        }
        setEnabled(false);
    }
}
