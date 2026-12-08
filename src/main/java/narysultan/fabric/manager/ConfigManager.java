package narysultan.fabric.manager;

import com.google.gson.*;
import net.minecraft.client.MinecraftClient;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.setting.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = MinecraftClient.getInstance().runDirectory.toPath().resolve("narysultan-fabric.json");
    private static final Path CONFIGS_DIR = MinecraftClient.getInstance().runDirectory.toPath().resolve("narysultan").resolve("configs");

    private ConfigManager() {}

    public static Path getConfigsDir() {
        try {
            if (!Files.exists(CONFIGS_DIR)) Files.createDirectories(CONFIGS_DIR);
        } catch (IOException ignored) {}
        return CONFIGS_DIR;
    }

    public static void save() {
        saveToPath(CONFIG_PATH);
    }

    public static void load() {
        loadFromPath(CONFIG_PATH);
    }

    public static boolean saveNamed(String name) {
        if (name == null || !name.matches("[a-zA-Z0-9_\\-]+")) return false;
        Path p = getConfigsDir().resolve(name + ".json");
        saveToPath(p);
        saveToPath(CONFIG_PATH);
        return true;
    }

    public static boolean loadNamed(String name) {
        if (name == null) return false;
        Path p = getConfigsDir().resolve(name + ".json");
        if (!Files.exists(p)) return false;
        loadFromPath(p);
        saveToPath(CONFIG_PATH);
        return true;
    }

    public static boolean removeNamed(String name) {
        if (name == null) return false;
        Path p = getConfigsDir().resolve(name + ".json");
        try {
            return Files.deleteIfExists(p);
        } catch (IOException e) {
            return false;
        }
    }

    public static List<String> listConfigs() {
        List<String> list = new ArrayList<>();
        try {
            Path dir = getConfigsDir();
            if (Files.exists(dir)) {
                try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir, "*.json")) {
                    for (Path p : ds) {
                        String fn = p.getFileName().toString();
                        list.add(fn.substring(0, fn.length() - 5));
                    }
                }
            }
        } catch (IOException ignored) {}
        Collections.sort(list);
        return list;
    }

    public static void clearConfigs() {
        for (String c : listConfigs()) {
            removeNamed(c);
        }
    }

    public static void resetConfig() {
        for (Module m : ModuleManager.getInstance().getModules()) {
            boolean def = "Interface".equals(m.getName()) || "DiscordActivity".equals(m.getName())
                    || "Capes".equals(m.getName()) || "TargetESP".equals(m.getName());
            m.setEnabled(def);
        }
        save();
    }

    private static void saveToPath(Path target) {
        JsonObject root = new JsonObject();
        root.addProperty("configVersion", 2);
        for (Module m : ModuleManager.getInstance().getModules()) {
            JsonObject modObj = new JsonObject();
            modObj.addProperty("enabled", m.isEnabled());
            modObj.addProperty("key", m.getKeyCode());
            JsonObject settingsObj = new JsonObject();
            for (Setting<?> s : m.getSettings()) {
                if (s instanceof BooleanSetting) settingsObj.addProperty(s.getName(), ((BooleanSetting) s).isEnabled());
                else if (s instanceof SliderSetting) settingsObj.addProperty(s.getName(), ((SliderSetting) s).getValue());
                else if (s instanceof ModeSetting) settingsObj.addProperty(s.getName(), ((ModeSetting) s).getValue());
                else if (s instanceof BindSetting) settingsObj.addProperty(s.getName(), ((BindSetting) s).getKeyCode());
            }
            modObj.add("settings", settingsObj);
            root.add(m.getName(), modObj);
        }
        try {
            Files.write(target, GSON.toJson(root).getBytes(StandardCharsets.UTF_8));
        } catch (IOException ignored) {}
    }

    private static void loadFromPath(Path source) {
        if (!Files.exists(source)) return;
        try {
            String json = new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            if (!root.has("configVersion") || root.get("configVersion").getAsInt() < 2) {
                return;
            }
            for (Module m : ModuleManager.getInstance().getModules()) {
                if (!root.has(m.getName())) continue;
                JsonObject modObj = root.getAsJsonObject(m.getName());
                if (modObj.has("key")) m.setKeyCode(modObj.get("key").getAsInt());
                if (modObj.has("settings")) {
                    JsonObject settingsObj = modObj.getAsJsonObject("settings");
                    for (Setting<?> s : m.getSettings()) {
                        if (!settingsObj.has(s.getName())) continue;
                        JsonElement el = settingsObj.get(s.getName());
                        if (s instanceof BooleanSetting) ((BooleanSetting) s).setValue(el.getAsBoolean());
                        else if (s instanceof SliderSetting) ((SliderSetting) s).setValue(el.getAsDouble());
                        else if (s instanceof ModeSetting) ((ModeSetting) s).setValue(el.getAsString());
                        else if (s instanceof BindSetting) ((BindSetting) s).setValue(el.getAsInt());
                    }
                }
                if (modObj.has("enabled") && !m.isHidden()) {
                    m.setEnabled(modObj.get("enabled").getAsBoolean());
                }
            }
        } catch (Exception ignored) {}
    }
}
