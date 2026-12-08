package narysultan.fabric.module;

import net.minecraft.client.MinecraftClient;
import narysultan.fabric.event.EventBus;
import narysultan.fabric.manager.NotificationManager;
import narysultan.fabric.module.misc.ToggleSounds;
import narysultan.fabric.setting.Setting;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public abstract class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final Map<String, String> DESCRIPTIONS = new HashMap<>();
    private static boolean descriptionsLoaded = false;

    private final String name;
    private final Category category;
    private int keyCode;
    private final boolean premium;
    private boolean hidden;
    private boolean enabled;
    private final List<Setting<?>> settings = new ArrayList<>();

    protected Module() {
        ModuleInfo info = getClass().getAnnotation(ModuleInfo.class);
        if (info == null) {
            throw new IllegalStateException("Missing @ModuleInfo on " + getClass().getName());
        }
        this.name = info.name();
        this.category = info.category();
        this.keyCode = info.key();
        this.premium = info.premium();
        this.hidden = info.hidden();
        ensureDescriptionsLoaded();
    }

    protected Module(String name, Category category) {
        this.name = name;
        this.category = category;
        this.keyCode = -1;
        this.premium = false;
        this.hidden = false;
        ensureDescriptionsLoaded();
    }

    private static synchronized void ensureDescriptionsLoaded() {
        if (descriptionsLoaded) return;
        descriptionsLoaded = true;
        try (InputStream is = Module.class.getClassLoader().getResourceAsStream("assets/narysultan-client/locale/en.lang")) {
            if (is == null) return;
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.startsWith("module.") && line.contains(".desc=")) {
                        int eq = line.indexOf('=');
                        String key = line.substring("module.".length(), eq - ".desc".length()).toLowerCase(Locale.ROOT);
                        String val = line.substring(eq + 1).trim();
                        DESCRIPTIONS.put(key, val);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    protected <S extends Setting<?>> S addSetting(S setting) {
        settings.add(setting);
        return setting;
    }

    protected <S extends Setting<?>> S register(S setting) {
        return addSetting(setting);
    }

    public List<Setting<?>> getSettings() {
        return Collections.unmodifiableList(settings);
    }

    public String getName() { return name; }
    public Category getCategory() { return category; }
    public int getKeyCode() { return keyCode; }
    public void setKeyCode(int keyCode) { this.keyCode = keyCode; }
    public boolean isPremium() { return premium; }
    public boolean isHidden() { return hidden; }
    public void setHidden(boolean hidden) { this.hidden = hidden; }
    public boolean isEnabled() { return enabled; }

    public String getDescription() {
        String key = name.replace(" ", "").toLowerCase(Locale.ROOT);
        return DESCRIPTIONS.getOrDefault(key, "");
    }

    public void setEnabled(boolean state) {
        if (this.enabled == state) return;
        this.enabled = state;
        if (!this.hidden && !"ClickGui".equals(this.name)) {
            NotificationManager.push(this.name, state ? "Enabled" : "Disabled", state);
            ToggleSounds ts = ModuleManager.getInstance().get(ToggleSounds.class);
            if (ts != null && ts != this) ts.playToggle(state);
        }
        if (state) {
            EventBus.register(this);
            onEnable();
        } else {
            EventBus.unregister(this);
            onDisable();
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    protected void onEnable() {}
    protected void onDisable() {}
}
