package narysultan.fabric.manager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleManager;
import org.lwjgl.glfw.GLFW;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Ported 1:1 from original Narysultan Command system (en.lang lines 892-1026).
 */
public final class CommandManager {
    private static String prefix = ".";

    // GPS state
    private static boolean gpsActive = false;
    private static double gpsX = 0.0;
    private static double gpsZ = 0.0;

    // Waypoints
    public static final class Waypoint {
        public final String name;
        public final int x, y, z;
        public Waypoint(String name, int x, int y, int z) {
            this.name = name; this.x = x; this.y = y; this.z = z;
        }
    }
    private static final List<Waypoint> WAYPOINTS = new ArrayList<>();

    // Staff list
    private static final Set<String> STAFF_LIST = new LinkedHashSet<>();

    // Macros
    public static final class Macro {
        public final String name;
        public final int keyCode;
        public final String keyName;
        public final String text;
        public Macro(String name, int keyCode, String keyName, String text) {
            this.name = name; this.keyCode = keyCode; this.keyName = keyName; this.text = text;
        }
    }
    private static final List<Macro> MACROS = new ArrayList<>();

    // BlockESP & Nuker block lists
    private static final Set<String> BLOCK_ESP_LIST = new LinkedHashSet<>();
    private static final Set<String> NUKER_LIST = new LinkedHashSet<>();

    // Trade & WallClimb items & ClanInvest
    private static String tradeItem = "";
    private static String wallClimbItem = "";
    private static boolean clanInvest = false;

    private CommandManager() {}

    public static String getPrefix() { return prefix; }
    public static boolean isGpsActive() { return gpsActive; }
    public static double getGpsX() { return gpsX; }
    public static double getGpsZ() { return gpsZ; }
    public static List<Waypoint> getWaypoints() { return Collections.unmodifiableList(WAYPOINTS); }
    public static Set<String> getStaffList() { return Collections.unmodifiableSet(STAFF_LIST); }
    public static List<Macro> getMacros() { return Collections.unmodifiableList(MACROS); }
    public static Set<String> getBlockEspList() { return Collections.unmodifiableSet(BLOCK_ESP_LIST); }
    public static Set<String> getNukerList() { return Collections.unmodifiableSet(NUKER_LIST); }

    public static void onKeyPress(int keyCode) {
        if (keyCode <= 0) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.currentScreen != null) return;
        for (Macro m : MACROS) {
            if (m.keyCode == keyCode) {
                if (mc.getNetworkHandler() != null) mc.getNetworkHandler().sendChatMessage(m.text);
            }
        }
    }

    public static boolean execute(String message) {
        if (message == null || !message.startsWith(prefix)) return false;
        String raw = message.substring(prefix.length()).trim();
        if (raw.isEmpty()) return true;

        String[] args = raw.split("\\s+");
        String cmd = args[0].toLowerCase(Locale.ROOT);

        switch (cmd) {
            case "help":
                chat("Commands (prefix '" + prefix + "'):");
                chat("  " + prefix + "bind <add|remove|list|clear> [module] [key]");
                chat("  " + prefix + "friend <add|remove|list|clear> [name]");
                chat("  " + prefix + "config <save|load|remove|list|clear|reset|dir> [name]");
                chat("  " + prefix + "gps <x> <z> | " + prefix + "gps <off|info>");
                chat("  " + prefix + "way <add|remove|list|clear> [name] [x] [y] [z]");
                chat("  " + prefix + "staff <add|remove|list|clear> [name]");
                chat("  " + prefix + "macro <add|remove|list|clear> [name] [key] [text]");
                chat("  " + prefix + "blockesp <add|remove|list|clear> [block]");
                chat("  " + prefix + "nuker <add|remove|list|clear> [block]");
                chat("  " + prefix + "panic | " + prefix + "prefix <char> | " + prefix + "rct | " + prefix + "parse");
                chat("  " + prefix + "trade <set|reset|info> | " + prefix + "wallclimb <set|reset|info>");
                chat("  " + prefix + "claninvest | " + prefix + "vclip <y> | " + prefix + "hclip <dist> | " + prefix + "t <module>");
                return true;

            case "toggle":
            case "t": {
                if (args.length < 2) {
                    chat("Incorrect arguments specified - For help: " + prefix + "toggle <module>");
                    return true;
                }
                Module m = findModule(args[1]);
                if (m == null) {
                    chat("Module not found: " + args[1]);
                } else {
                    m.toggle();
                    ConfigManager.save();
                    chat(m.getName() + " " + (m.isEnabled() ? "\u00a7aenabled!" : "\u00a7cdisabled!"));
                }
                return true;
            }

            case "bind": {
                if (args.length < 2) {
                    chat("Incorrect arguments specified - For help: " + prefix + "bind <add|remove|list|clear>");
                    return true;
                }
                String sub = args[1].toLowerCase(Locale.ROOT);
                if (sub.equals("list")) {
                    List<Module> bound = new ArrayList<>();
                    for (Module m : ModuleManager.getInstance().getModules()) {
                        if (m.getKeyCode() > 0 && !m.isHidden()) bound.add(m);
                    }
                    if (bound.isEmpty()) {
                        chat("Bind list is empty!");
                    } else {
                        for (Module m : bound) {
                            chat(String.format("%s key: \u00a7d%s\u00a7r", m.getName(), formatKey(m.getKeyCode())));
                        }
                        chat("Total: " + bound.size());
                    }
                    return true;
                }
                if (sub.equals("clear")) {
                    for (Module m : ModuleManager.getInstance().getModules()) {
                        if (!"ClickGui".equals(m.getName())) m.setKeyCode(-1);
                    }
                    ConfigManager.save();
                    chat("Bind list cleared!");
                    return true;
                }
                if (sub.equals("remove") || sub.equals("del")) {
                    if (args.length < 3) {
                        chat("Incorrect arguments specified - " + prefix + "bind remove <module>");
                        return true;
                    }
                    Module bm = findModule(args[2]);
                    if (bm == null) {
                        chat("Module not found: " + args[2]);
                    } else {
                        bm.setKeyCode(-1);
                        ConfigManager.save();
                        chat(String.format("Module '%s' now has no bind!", bm.getName()));
                    }
                    return true;
                }
                // .bind add <module> <key> OR .bind <module> <key>
                int modIdx = sub.equals("add") ? 2 : 1;
                int keyIdx = modIdx + 1;
                if (args.length <= keyIdx) {
                    chat("Incorrect arguments specified - " + prefix + "bind add <module> <key>");
                    return true;
                }
                Module bm = findModule(args[modIdx]);
                if (bm == null) {
                    chat("Module not found: " + args[modIdx]);
                    return true;
                }
                String keyStr = args[keyIdx];
                if (keyStr.equalsIgnoreCase("none") || keyStr.equalsIgnoreCase("0")) {
                    bm.setKeyCode(-1);
                    ConfigManager.save();
                    chat(String.format("Module '%s' now has no bind!", bm.getName()));
                } else {
                    int code = parseKey(keyStr);
                    if (code <= 0) {
                        chat("Invalid key: " + keyStr);
                    } else {
                        bm.setKeyCode(code);
                        ConfigManager.save();
                        chat(String.format("Bind %s set for module '%s'!", keyStr.toUpperCase(Locale.ROOT), bm.getName()));
                    }
                }
                return true;
            }

            case "friend":
            case "friends": {
                if (args.length < 2) {
                    chat("Incorrect arguments specified - For help: " + prefix + "friend <add|remove|list|clear>");
                    return true;
                }
                String sub = args[1].toLowerCase(Locale.ROOT);
                if (sub.equals("list")) {
                    Map<String, String> map = FriendManager.getInstance().getFriendsWithDate();
                    if (map.isEmpty()) {
                        chat("Friend list is empty!");
                    } else {
                        chat("Friend list:");
                        for (Map.Entry<String, String> e : map.entrySet()) {
                            chat(String.format("  \u00a7d%s\u00a7r Added: \u00a77%s", e.getKey(), e.getValue()));
                        }
                        chat("Total: " + map.size());
                    }
                } else if (sub.equals("clear")) {
                    if (FriendManager.getInstance().getFriends().isEmpty()) {
                        chat("Friend list is already empty!");
                    } else {
                        FriendManager.getInstance().clear();
                        chat("Friend list cleared!");
                    }
                } else if (sub.equals("add") && args.length >= 3) {
                    if (FriendManager.getInstance().add(args[2])) {
                        chat(String.format("Friend '%s' added!", args[2]));
                    } else {
                        chat(String.format("Friend '%s' already exists!", args[2]));
                    }
                } else if ((sub.equals("remove") || sub.equals("del")) && args.length >= 3) {
                    if (FriendManager.getInstance().remove(args[2])) {
                        chat(String.format("Friend '%s' removed!", args[2]));
                    } else {
                        chat(String.format("Friend '%s' not found!", args[2]));
                    }
                } else {
                    chat("Incorrect arguments specified - " + prefix + "friend <add|remove|list|clear> [name]");
                }
                return true;
            }

            case "config":
            case "cfg": {
                if (args.length < 2) {
                    chat("Incorrect arguments specified - For help: " + prefix + "config <save|load|remove|list|clear|reset|dir> [name]");
                    return true;
                }
                String sub = args[1].toLowerCase(Locale.ROOT);
                switch (sub) {
                    case "save": {
                        String name = args.length >= 3 ? args[2] : "default";
                        boolean existed = ConfigManager.listConfigs().contains(name);
                        if (!ConfigManager.saveNamed(name)) {
                            chat(String.format("Config '%s' has invalid characters!", name));
                        } else {
                            chat(String.format(existed ? "Config '%s' updated!" : "Config '%s' saved!", name));
                        }
                        break;
                    }
                    case "load": {
                        String name = args.length >= 3 ? args[2] : "default";
                        if (ConfigManager.loadNamed(name)) {
                            chat(String.format("Config '%s' loaded!", name));
                        } else if ("default".equalsIgnoreCase(name)) {
                            ConfigManager.load();
                            chat("Config 'default' loaded!");
                        } else {
                            chat(String.format("No configs named '%s' found!", name));
                        }
                        break;
                    }
                    case "remove":
                    case "del":
                    case "delete": {
                        if (args.length < 3) {
                            chat("Incorrect arguments specified - " + prefix + "config remove <name>");
                        } else if (ConfigManager.removeNamed(args[2])) {
                            chat(String.format("Config '%s' removed!", args[2]));
                        } else {
                            chat(String.format("No configs named '%s' found!", args[2]));
                        }
                        break;
                    }
                    case "list": {
                        List<String> list = ConfigManager.listConfigs();
                        if (list.isEmpty()) {
                            chat("Config list is empty!");
                        } else {
                            chat("Config list:");
                            for (String c : list) {
                                chat("  \u00a7d" + c + "\u00a7r [Load] [Remove]");
                            }
                            chat("Total: " + list.size());
                        }
                        break;
                    }
                    case "clear":
                        ConfigManager.clearConfigs();
                        chat("Config list cleared!");
                        break;
                    case "reset":
                        ConfigManager.resetConfig();
                        chat("Config reset!");
                        break;
                    case "dir":
                    case "folder":
                        Util.getOperatingSystem().open(ConfigManager.getConfigsDir().toFile());
                        chat("Opened configs folder.");
                        break;
                    default:
                        chat("Incorrect arguments specified - " + prefix + "config <save|load|remove|list|clear|reset|dir>");
                        break;
                }
                return true;
            }

            case "gps": {
                if (args.length < 2) {
                    chat(gpsActive
                            ? String.format(Locale.US, "Current GPS - x: %.0f z: %.0f.", gpsX, gpsZ)
                            : "GPS is currently disabled!");
                    return true;
                }
                String sub = args[1].toLowerCase(Locale.ROOT);
                if (sub.equals("off") || sub.equals("reset") || sub.equals("disable") || sub.equals("clear")) {
                    gpsActive = false;
                    chat("GPS is currently disabled!");
                    return true;
                }
                if (sub.equals("info")) {
                    chat(gpsActive
                            ? String.format(Locale.US, "Current GPS - x: %.0f z: %.0f.", gpsX, gpsZ)
                            : "GPS is currently disabled!");
                    return true;
                }
                int startIdx = sub.equals("set") ? 2 : 1;
                try {
                    if (args.length - startIdx >= 3) {
                        gpsX = Double.parseDouble(args[startIdx]);
                        gpsZ = Double.parseDouble(args[startIdx + 2]);
                    } else if (args.length - startIdx >= 2) {
                        gpsX = Double.parseDouble(args[startIdx]);
                        gpsZ = Double.parseDouble(args[startIdx + 1]);
                    } else {
                        chat("Incorrect arguments specified - " + prefix + "gps <x> <z> | " + prefix + "gps off");
                        return true;
                    }
                    gpsActive = true;
                    chat(String.format(Locale.US, "Current GPS - x: %.0f z: %.0f.", gpsX, gpsZ));
                } catch (NumberFormatException e) {
                    chat("Incorrect arguments specified - " + prefix + "gps <x> <z>");
                }
                return true;
            }

            case "waypoint":
            case "waypoints":
            case "way": {
                if (args.length < 2) {
                    chat("Incorrect arguments specified - For help: " + prefix + "way <add|remove|list|clear>");
                    return true;
                }
                String sub = args[1].toLowerCase(Locale.ROOT);
                if (sub.equals("list")) {
                    if (WAYPOINTS.isEmpty()) {
                        chat("Waypoint list is empty!");
                    } else {
                        chat("Waypoint list:");
                        for (Waypoint w : WAYPOINTS) {
                            chat(String.format("  \u00a7d%s\u00a7r (%d, %d, %d)", w.name, w.x, w.y, w.z));
                        }
                        chat("Total: " + WAYPOINTS.size());
                    }
                } else if (sub.equals("clear")) {
                    WAYPOINTS.clear();
                    chat("Waypoint list cleared!");
                } else if ((sub.equals("remove") || sub.equals("del")) && args.length >= 3) {
                    String name = args[2];
                    boolean removed = WAYPOINTS.removeIf(w -> w.name.equalsIgnoreCase(name));
                    chat(String.format(removed ? "Waypoint named '%s' removed!" : "No waypoints named '%s' found!", name));
                } else if (sub.equals("add") && args.length >= 3) {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    String name = args[2];
                    int wx = mc.player != null ? (int) mc.player.getX() : 0;
                    int wy = mc.player != null ? (int) mc.player.getY() : 64;
                    int wz = mc.player != null ? (int) mc.player.getZ() : 0;
                    try {
                        if (args.length >= 6) {
                            wx = Integer.parseInt(args[3]);
                            wy = Integer.parseInt(args[4]);
                            wz = Integer.parseInt(args[5]);
                        } else if (args.length == 5) {
                            wx = Integer.parseInt(args[3]);
                            wz = Integer.parseInt(args[4]);
                        }
                    } catch (NumberFormatException ignored) {}
                    for (Waypoint w : WAYPOINTS) {
                        double dist = Math.hypot(w.x - wx, w.z - wz);
                        if (dist < 10.0 || w.name.equalsIgnoreCase(name)) {
                            chat("A waypoint already exists within 10 blocks!");
                            return true;
                        }
                    }
                    WAYPOINTS.add(new Waypoint(name, wx, wy, wz));
                    gpsX = wx;
                    gpsZ = wz;
                    gpsActive = true;
                    chat(String.format("Waypoint named '%s' set!", name));
                } else {
                    chat("Incorrect arguments specified - " + prefix + "way <add|remove|list|clear> [name] [x] [y] [z]");
                }
                return true;
            }

            case "staff": {
                if (args.length < 2) {
                    chat("Incorrect arguments specified - For help: " + prefix + "staff <add|remove|list|clear>");
                    return true;
                }
                String sub = args[1].toLowerCase(Locale.ROOT);
                if (sub.equals("list")) {
                    if (STAFF_LIST.isEmpty()) {
                        chat("Staff list is empty!");
                    } else {
                        chat("Staff list:");
                        for (String s : STAFF_LIST) chat("  \u00a7d" + s);
                        chat("Total: " + STAFF_LIST.size());
                    }
                } else if (sub.equals("clear")) {
                    STAFF_LIST.clear();
                    chat("Staff list cleared!");
                } else if (sub.equals("add") && args.length >= 3) {
                    String name = args[2];
                    boolean exists = STAFF_LIST.stream().anyMatch(s -> s.equalsIgnoreCase(name));
                    if (exists) {
                        chat(String.format("Staff member '%s' already added!", name));
                    } else {
                        STAFF_LIST.add(name);
                        chat(String.format("Staff member '%s' added!", name));
                    }
                } else if ((sub.equals("remove") || sub.equals("del")) && args.length >= 3) {
                    String name = args[2];
                    boolean removed = STAFF_LIST.removeIf(s -> s.equalsIgnoreCase(name));
                    chat(String.format(removed ? "Staff member '%s' removed!" : "Staff member '%s' not found!", name));
                } else {
                    chat("Incorrect arguments specified - " + prefix + "staff <add|remove|list|clear> [name]");
                }
                return true;
            }

            case "macro":
            case "macros": {
                if (args.length < 2) {
                    chat("Incorrect arguments specified - For help: " + prefix + "macro <add|remove|list|clear>");
                    return true;
                }
                String sub = args[1].toLowerCase(Locale.ROOT);
                if (sub.equals("list")) {
                    if (MACROS.isEmpty()) {
                        chat("Macro list is empty!");
                    } else {
                        chat("Macro list:");
                        for (Macro m : MACROS) {
                            chat(String.format("Name: \u00a7d%s\u00a7r Key: \u00a7d%s\u00a7r Text: \u00a77%s", m.name, m.keyName, m.text));
                        }
                        chat("Total: " + MACROS.size());
                    }
                } else if (sub.equals("clear")) {
                    if (MACROS.isEmpty()) {
                        chat("Macro list is already empty!");
                    } else {
                        MACROS.clear();
                        chat("Macro list cleared!");
                    }
                } else if ((sub.equals("remove") || sub.equals("del")) && args.length >= 3) {
                    String name = args[2];
                    boolean removed = MACROS.removeIf(m -> m.name.equalsIgnoreCase(name));
                    chat(String.format(removed ? "Macro '%s' removed!" : "Macro '%s' not found!", name));
                } else if (sub.equals("add") && args.length >= 5) {
                    String name = args[2];
                    if (MACROS.stream().anyMatch(m -> m.name.equalsIgnoreCase(name))) {
                        chat(String.format("Macro '%s' already exists!", name));
                        return true;
                    }
                    int code = parseKey(args[3]);
                    if (code <= 0) {
                        chat("Invalid key: " + args[3]);
                        return true;
                    }
                    StringBuilder sb = new StringBuilder();
                    for (int i = 4; i < args.length; i++) {
                        if (i > 4) sb.append(' ');
                        sb.append(args[i]);
                    }
                    String kName = args[3].toUpperCase(Locale.ROOT);
                    MACROS.add(new Macro(name, code, kName, sb.toString()));
                    chat(String.format("Macro '%s' with key %s added!", name, kName));
                } else {
                    chat("Incorrect arguments specified - " + prefix + "macro add <name> <key> <message>");
                }
                return true;
            }

            case "blockesp": {
                handleBlockListCommand(args, BLOCK_ESP_LIST, "blockesp");
                return true;
            }

            case "nuker": {
                handleBlockListCommand(args, NUKER_LIST, "nuker");
                return true;
            }

            case "panic": {
                int count = 0;
                for (Module m : ModuleManager.getInstance().getModules()) {
                    if (m.isEnabled() && !m.isHidden() && !"Interface".equals(m.getName()) && !"DiscordActivity".equals(m.getName())) {
                        m.setEnabled(false);
                        count++;
                    }
                }
                ConfigManager.save();
                chat(count > 0 ? String.format("Disabled %d modules", count) : "No modules to disable");
                return true;
            }

            case "prefix": {
                if (args.length < 2 || args[1].isEmpty()) {
                    chat("Incorrect arguments specified - " + prefix + "prefix <symbol>");
                } else {
                    prefix = args[1];
                    chat("Command prefix set to " + prefix);
                }
                return true;
            }

            case "rct": {
                MinecraftClient mc = MinecraftClient.getInstance();
                ServerInfo server = mc.getCurrentServerEntry();
                if (server != null && mc.world != null) {
                    mc.world.disconnect(Text.literal("Reconnecting"));
                    ConnectScreen.connect(new MultiplayerScreen(new TitleScreen()), mc, ServerAddress.parse(server.address), server, false, null);
                } else {
                    chat("Can't rejoin server in singleplayer");
                }
                return true;
            }

            case "trade": {
                if (args.length < 2) {
                    chat(tradeItem.isEmpty() ? "Trade item not set" : "Trade item: " + tradeItem);
                    return true;
                }
                String sub = args[1].toLowerCase(Locale.ROOT);
                if (sub.equals("reset")) {
                    tradeItem = "";
                    chat("Trade item is reset");
                } else if (sub.equals("info")) {
                    chat(tradeItem.isEmpty() ? "Trade item not set" : "Trade item: " + tradeItem);
                } else if (sub.equals("set") && args.length >= 3) {
                    tradeItem = args[2];
                    chat("Item to buy set to " + tradeItem);
                } else {
                    tradeItem = args[1];
                    chat("Item to buy set to " + tradeItem);
                }
                return true;
            }

            case "wallclimb": {
                if (args.length < 2) {
                    chat(wallClimbItem.isEmpty() ? "WallClimb item not set" : "WallClimb item: " + wallClimbItem);
                    return true;
                }
                String sub = args[1].toLowerCase(Locale.ROOT);
                if (sub.equals("reset")) {
                    wallClimbItem = "";
                    chat("WallClimb item is reset");
                } else if (sub.equals("info")) {
                    chat(wallClimbItem.isEmpty() ? "WallClimb item not set" : "WallClimb item: " + wallClimbItem);
                } else if (sub.equals("set") && args.length >= 3) {
                    wallClimbItem = args[2];
                    chat("WallClimb item set to " + wallClimbItem);
                } else {
                    wallClimbItem = args[1];
                    chat("WallClimb item set to " + wallClimbItem);
                }
                return true;
            }

            case "claninvest": {
                clanInvest = !clanInvest;
                chat(clanInvest ? "Auto clan invest enabled" : "Auto clan invest disabled");
                return true;
            }

            case "parse": {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.getNetworkHandler() == null) return true;
                List<String> lines = new ArrayList<>();
                for (PlayerListEntry entry : mc.getNetworkHandler().getPlayerList()) {
                    String disp = entry.getDisplayName() != null ? entry.getDisplayName().getString() : entry.getProfile().name();
                    lines.add(disp);
                }
                if (lines.isEmpty()) {
                    chat("No players with donations in tab");
                } else {
                    try {
                        Path out = mc.runDirectory.toPath().resolve("parsed_tab.txt");
                        Files.write(out, lines, StandardCharsets.UTF_8);
                        chat(String.format("File with nicknames %s created (%d players)", out.getFileName(), lines.size()));
                    } catch (Exception e) {
                        chat("Error when creating a file");
                    }
                }
                return true;
            }

            case "vclip": {
                if (args.length >= 2 && MinecraftClient.getInstance().player != null) {
                    try {
                        double dy = Double.parseDouble(args[1]);
                        MinecraftClient mc = MinecraftClient.getInstance();
                        mc.player.updatePosition(mc.player.getX(), mc.player.getY() + dy, mc.player.getZ());
                        chat("VClipped " + dy + " blocks.");
                    } catch (NumberFormatException ignored) {
                        chat("Incorrect arguments specified - " + prefix + "vclip <y>");
                    }
                }
                return true;
            }

            case "hclip": {
                if (args.length >= 2 && MinecraftClient.getInstance().player != null) {
                    try {
                        double dist = Double.parseDouble(args[1]);
                        MinecraftClient mc = MinecraftClient.getInstance();
                        Vec3d look = Vec3d.fromPolar(0, mc.player.getYaw()).normalize().multiply(dist);
                        mc.player.updatePosition(mc.player.getX() + look.x, mc.player.getY(), mc.player.getZ() + look.z);
                        chat("HClipped " + dist + " blocks.");
                    } catch (NumberFormatException ignored) {
                        chat("Incorrect arguments specified - " + prefix + "hclip <distance>");
                    }
                }
                return true;
            }

            default:
                chat("Incorrect arguments specified - For help: " + prefix + "help");
                return true;
        }
    }

    private static void handleBlockListCommand(String[] args, Set<String> set, String cmdName) {
        if (args.length < 2) {
            chat("Incorrect arguments specified - For help: " + prefix + cmdName + " <add|remove|list|clear> [block]");
            return;
        }
        String sub = args[1].toLowerCase(Locale.ROOT);
        if (sub.equals("list")) {
            if (set.isEmpty()) {
                chat("Block list is empty!");
            } else {
                chat("Block list:");
                for (String b : set) chat("  \u00a7d" + b);
                chat("Total: " + set.size());
            }
        } else if (sub.equals("clear")) {
            set.clear();
            chat("Block list cleared!");
        } else if (sub.equals("add") && args.length >= 3) {
            String blk = args[2].toLowerCase(Locale.ROOT);
            if (set.contains(blk)) {
                chat(String.format("Block '%s' already in list!", blk));
            } else {
                set.add(blk);
                chat(String.format("Block '%s' added!", blk));
            }
        } else if ((sub.equals("remove") || sub.equals("del")) && args.length >= 3) {
            String blk = args[2].toLowerCase(Locale.ROOT);
            if (set.remove(blk)) {
                chat(String.format("Block '%s' removed!", blk));
            } else {
                chat(String.format("No blocks named '%s' found!", blk));
            }
        } else {
            chat("Incorrect arguments specified - " + prefix + cmdName + " <add|remove|list|clear> [block]");
        }
    }

    private static int parseKey(String keyName) {
        if (keyName == null || keyName.isEmpty()) return -1;
        String k = keyName.toLowerCase(Locale.ROOT);
        if (k.equals("rshift") || k.equals("right.shift")) return GLFW.GLFW_KEY_RIGHT_SHIFT;
        if (k.equals("lshift") || k.equals("left.shift")) return GLFW.GLFW_KEY_LEFT_SHIFT;
        if (k.equals("rctrl") || k.equals("right.control")) return GLFW.GLFW_KEY_RIGHT_CONTROL;
        if (k.equals("lctrl") || k.equals("left.control")) return GLFW.GLFW_KEY_LEFT_CONTROL;
        if (k.equals("ralt")) return GLFW.GLFW_KEY_RIGHT_ALT;
        if (k.equals("lalt")) return GLFW.GLFW_KEY_LEFT_ALT;
        if (k.equals("insert") || k.equals("ins")) return GLFW.GLFW_KEY_INSERT;
        if (k.equals("delete") || k.equals("del")) return GLFW.GLFW_KEY_DELETE;
        try {
            InputUtil.Key key = InputUtil.fromTranslationKey("key.keyboard." + k);
            if (key != null && key != InputUtil.UNKNOWN_KEY) return key.getCode();
        } catch (Exception ignored) {}
        return -1;
    }

    private static String formatKey(int code) {
        if (code <= 0) return "NONE";
        String n = GLFW.glfwGetKeyName(code, 0);
        if (n != null) return n.toUpperCase(Locale.ROOT);
        if (code == GLFW.GLFW_KEY_RIGHT_SHIFT) return "RSHIFT";
        if (code == GLFW.GLFW_KEY_LEFT_SHIFT) return "LSHIFT";
        if (code == GLFW.GLFW_KEY_RIGHT_CONTROL) return "RCTRL";
        if (code == GLFW.GLFW_KEY_LEFT_CONTROL) return "LCTRL";
        if (code == GLFW.GLFW_KEY_INSERT) return "INSERT";
        return "KEY_" + code;
    }

    private static Module findModule(String name) {
        for (Module m : ModuleManager.getInstance().getModules()) {
            if (m.getName().replace(" ", "").equalsIgnoreCase(name)) return m;
        }
        return null;
    }

    private static void chat(String msg) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.inGameHud != null) {
            mc.inGameHud.getChatHud().addMessage(Text.literal("\u00a7dNarysultan \u00a78\u00bb \u00a7r" + msg));
        }
    }
}
