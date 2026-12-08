package narysultan.fabric.manager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;

import java.io.IOException;
import java.net.Authenticator;
import java.net.PasswordAuthentication;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ProxyManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static boolean enabled = false;
    private static String proxyType = "Socks 5";
    private static String ipPort = "";
    private static String username = "";
    private static String password = "";

    private ProxyManager() {}

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; applySystemProxy(); }

    public static String getProxyType() { return proxyType; }
    public static void setProxyType(String type) { proxyType = type; }
    public static void toggleProxyType() {
        proxyType = "Socks 5".equals(proxyType) ? "Socks 4" : "Socks 5";
    }

    public static String getIpPort() { return ipPort; }
    public static void setIpPort(String v) { ipPort = v == null ? "" : v.trim(); }

    public static String getUsername() { return username; }
    public static void setUsername(String v) { username = v == null ? "" : v.trim(); }

    public static String getPassword() { return password; }
    public static void setPassword(String v) { password = v == null ? "" : v.trim(); }

    public static String getDisplayStatus() {
        if (!enabled || ipPort.isEmpty()) return "none";
        return ipPort;
    }

    public static boolean isValidIpPort(String s) {
        if (s == null || s.trim().isEmpty()) return false;
        String[] parts = s.trim().split(":");
        if (parts.length != 2 || parts[0].isEmpty()) return false;
        try {
            int port = Integer.parseInt(parts[1]);
            return port > 0 && port <= 65535;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static void applySystemProxy() {
        if (enabled && isValidIpPort(ipPort)) {
            String[] parts = ipPort.split(":");
            System.setProperty("socksProxyHost", parts[0]);
            System.setProperty("socksProxyPort", parts[1]);
            System.setProperty("socksProxyVersion", "Socks 4".equals(proxyType) ? "4" : "5");
            if (!username.isEmpty()) {
                Authenticator.setDefault(new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, password.toCharArray());
                    }
                });
            }
        } else {
            System.clearProperty("socksProxyHost");
            System.clearProperty("socksProxyPort");
        }
    }

    private static Path getPath() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("narysultan-proxy.json");
    }

    public static void save() {
        applySystemProxy();
        JsonObject obj = new JsonObject();
        obj.addProperty("enabled", enabled);
        obj.addProperty("type", proxyType);
        obj.addProperty("ipPort", ipPort);
        obj.addProperty("username", username);
        obj.addProperty("password", password);
        try {
            Files.write(getPath(), GSON.toJson(obj).getBytes(StandardCharsets.UTF_8));
        } catch (IOException ignored) {}
    }

    public static void load() {
        Path p = getPath();
        if (!Files.exists(p)) return;
        try {
            String json = Files.readString(p, StandardCharsets.UTF_8);
            JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
            if (obj.has("enabled")) enabled = obj.get("enabled").getAsBoolean();
            if (obj.has("type")) proxyType = obj.get("type").getAsString();
            if (obj.has("ipPort")) ipPort = obj.get("ipPort").getAsString();
            if (obj.has("username")) username = obj.get("username").getAsString();
            if (obj.has("password")) password = obj.get("password").getAsString();
            applySystemProxy();
        } catch (Throwable ignored) {}
    }
}
