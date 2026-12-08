package narysultan.fabric;

import net.fabricmc.api.ClientModInitializer;
import narysultan.fabric.manager.ConfigManager;
import narysultan.fabric.manager.DiscordRpcManager;
import narysultan.fabric.manager.ProxyManager;
import narysultan.fabric.module.ModuleManager;

public class NarysultanMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModuleManager.getInstance().init();
        ConfigManager.load();
        ProxyManager.load();
        DiscordRpcManager.start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            ConfigManager.save();
            ProxyManager.save();
            DiscordRpcManager.stop();
        }));
        System.out.println("[NarysultanFabric] Loaded " + ModuleManager.getInstance().getModules().size() + " modules (1.16.5)");
    }
}
