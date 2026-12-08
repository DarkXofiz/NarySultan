package narysultan.fabric.module.misc;

import narysultan.fabric.manager.DiscordRpcManager;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "DiscordActivity", category = Category.MISC)
public class DiscordActivity extends Module {
    public DiscordActivity() {
        setEnabled(true);
    }

    @Override
    protected void onEnable() {
        DiscordRpcManager.start();
    }

    @Override
    protected void onDisable() {
        DiscordRpcManager.stop();
    }
}
