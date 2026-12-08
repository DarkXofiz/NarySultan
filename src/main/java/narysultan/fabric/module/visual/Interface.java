package narysultan.fabric.module.visual;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameMode;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.Render2DEvent;
import narysultan.fabric.manager.CommandManager;
import narysultan.fabric.manager.NotificationManager;
import narysultan.fabric.mixin.MinecraftClientAccessor;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.module.combat.Aura;
import narysultan.fabric.module.misc.ElytraHelper;
import narysultan.fabric.module.player.AutoPotion;
import narysultan.fabric.module.player.ClickPearl;
import narysultan.fabric.setting.BooleanSetting;
import narysultan.fabric.ui.NarysultanDraw;
import narysultan.fabric.ui.NarysultanFont;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@ModuleInfo(name = "HUD", category = Category.MISC)
public class Interface extends Module {
    private static final Identifier GPS_ARROW_TEX = Identifier.of("narysultan-client", "icons/world_render/arrow_gps.png");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public static int colWinBg = 0xA7130C19;
    public static int colOutline = 0x32673199;
    public static int colLogo = 0xFFC685FF;
    public static int colLogoDark = 0xFF8B47CC;
    private static final int COL_SEP = 0x23FFFFFF;
    private static final int COL_TEXT = 0xFFFFFFFF;
    private static final int COL_BAD_EFFECT = 0xFFFF5555;

    private static final Item[] TRACKED_COOLDOWN_ITEMS = {
        Items.ENDER_PEARL, Items.CHORUS_FRUIT, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE,
        Items.SHIELD, Items.FIREWORK_ROCKET, Items.TRIDENT, Items.CROSSBOW, Items.BOW, Items.SNOWBALL
    };

    private static final String[] STAFF_KEYWORDS = {
        "admin", "moder", "helper", "curator", "st.moder", "ml.moder", "builder", "owner",
        "админ", "модер", "хелпер", "куратор", "ст.модер", "мл.модер"
    };

    public final BooleanSetting armor = addSetting(new BooleanSetting("Armor", true));
    public final BooleanSetting totems = addSetting(new BooleanSetting("Totem counter", true));
    public final BooleanSetting targetInfo = addSetting(new BooleanSetting("Target info", true));
    public final BooleanSetting staffOnline = addSetting(new BooleanSetting("Staff online", true));
    public final BooleanSetting notifications = addSetting(new BooleanSetting("Notifications", true));
    public final BooleanSetting cooldowns = addSetting(new BooleanSetting("Cooldowns", true));
    public final BooleanSetting logo = addSetting(new BooleanSetting("Logo", true));
    public final BooleanSetting funtimeBinds = addSetting(new BooleanSetting("Funtime/HolyWorld binds", true));
    public final BooleanSetting potions = addSetting(new BooleanSetting("Potions", true));
    public final BooleanSetting inventory = addSetting(new BooleanSetting("Inventory", false));
    public final BooleanSetting hotkeys = addSetting(new BooleanSetting("Hotkeys", true));
    public final BooleanSetting blur = addSetting(new BooleanSetting("Blur", true));
    public final BooleanSetting openColorEditor = addSetting(new BooleanSetting("Open color editor", false));
    public final BooleanSetting openConfigEditor = addSetting(new BooleanSetting("Open config editor", false));

    private float smoothHp = 20.0f;

    private float logoX = 4.0f, logoY = 4.0f;
    private float invX = 4.0f, invY = 36.0f;
    private float hotkeysX = 4.0f, hotkeysY = 104.0f;
    private float potionsX = 102.0f, potionsY = 104.0f;
    private float cooldownsX = 206.0f, cooldownsY = 4.0f;
    private float staffX = 296.0f, staffY = 4.0f;
    private float bindsX = 4.0f, bindsY = 186.0f;
    private float armorX = -1.0f, armorY = -1.0f;
    private float targetX = -1.0f, targetY = -1.0f;

    private int draggingWidget = 0;
    private float dragOffX, dragOffY;
    private boolean wasMouseDown = false;
    private boolean wasMmbDown = false;

    public Interface() {
        setEnabled(true);
    }

    public void resetPositions(int sw, int sh) {
        logoX = 4.0f; logoY = 4.0f;
        invX = 4.0f; invY = 36.0f;
        hotkeysX = 4.0f; hotkeysY = 104.0f;
        potionsX = 102.0f; potionsY = 104.0f;
        cooldownsX = 206.0f; cooldownsY = 4.0f;
        staffX = 296.0f; staffY = 4.0f;
        bindsX = 4.0f; bindsY = 186.0f;
        armorX = sw * 0.5f + 14.0f; armorY = sh - 56.0f;
        targetX = sw * 0.5f - 59.0f; targetY = sh * 0.5f + 24.0f;
    }

    private void drawWindowHeader(DrawContext m, String iconChar, String title, float x, float y, float w) {
        NarysultanDraw.roundedRectBorder(m, x, y, w, 15.0f, 3.0f, 0.5f, colWinBg, colOutline);
        NarysultanFont.draw(m, NarysultanFont.icons8(), iconChar, x + 3.5f, y + 4.0f, colLogo);
        NarysultanDraw.roundedRect(m, x + 15.5f, y + 3.0f, 0.5f, 9.0f, 0.0f, COL_SEP);
        NarysultanFont.draw(m, NarysultanFont.medium75(), title, x + 18.0f, y + 4.0f, COL_TEXT);
    }

    private void renderScaledItem(DrawContext ctx, ItemStack stack, float x, float y, float scale) {
        if (stack == null || stack.isEmpty()) return;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x, y);
        ctx.getMatrices().scale(scale, scale);
        ctx.drawItem(stack, 0, 0);
        ctx.getMatrices().popMatrix();
    }

    @EventTarget
    public void onRender2D(Render2DEvent event) {
        if (mc.player == null || mc.getDebugHud().shouldShowDebugHud()) return;
        DrawContext m = event.getContext();
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();

        NarysultanFont fMed75 = NarysultanFont.medium75();
        NarysultanFont fMed65 = NarysultanFont.medium65();
        NarysultanFont fMed9 = NarysultanFont.medium();
        NarysultanFont fReg6 = NarysultanFont.regular6();
        NarysultanFont fIcons = NarysultanFont.icons8();

        if (targetX < 0) {
            targetX = sw * 0.5f - 59.0f;
            targetY = sh * 0.5f + 24.0f;
        }
        if (armorX < 0) {
            armorX = sw * 0.5f + 14.0f;
            armorY = sh - 56.0f;
        }

        boolean chatOpen = mc.currentScreen instanceof ChatScreen;
        double mx = mc.mouse.getX() * sw / Math.max(1.0, mc.getWindow().getWidth());
        double my = mc.mouse.getY() * sh / Math.max(1.0, mc.getWindow().getHeight());
        boolean down = chatOpen && GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean mmb = chatOpen && GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;

        if (down && draggingWidget != 0) {
            float nx = (float) mx - dragOffX;
            float ny = (float) my - dragOffY;
            switch (draggingWidget) {
                case 1: logoX = nx; logoY = ny; break;
                case 2: hotkeysX = nx; hotkeysY = ny; break;
                case 3: potionsX = nx; potionsY = ny; break;
                case 4: targetX = nx; targetY = ny; break;
                case 5: invX = nx; invY = ny; break;
                case 6: cooldownsX = nx; cooldownsY = ny; break;
                case 7: staffX = nx; staffY = ny; break;
                case 8: bindsX = nx; bindsY = ny; break;
                case 9: armorX = nx; armorY = ny; break;
            }
        } else if (!down) {
            draggingWidget = 0;
        }

        if (chatOpen) {
            String resetTxt = "Reset windows";
            float rw = NarysultanFont.width(fMed75, resetTxt) + 14.0f;
            float rx = (sw - rw) * 0.5f;
            float ry = 6.0f;
            boolean hov = mx >= rx && mx <= rx + rw && my >= ry && my <= ry + 15.0f;
            NarysultanDraw.roundedRectBorder(m, rx, ry, rw, 15.0f, 3.5f, 0.5f, hov ? 0xD0261836 : colWinBg, colOutline);
            NarysultanFont.drawCentered(m, fMed75, resetTxt, rx + rw * 0.5f, ry + 4.0f, COL_TEXT);
            if (down && !wasMouseDown && hov) {
                resetPositions(sw, sh);
            }
        }

        if (logo.isEnabled()) {
            int fps = MinecraftClientAccessor.getCurrentFps();
            int ping = 0;
            if (mc.getNetworkHandler() != null) {
                PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (entry != null) ping = entry.getLatency();
            }
            String user = mc.getSession() != null ? mc.getSession().getUsername() : "Narysultan";
            String buildStr = "Alpha";
            float leftW = 22.0f + NarysultanFont.width(fMed75, buildStr) + 6.0f;

            NarysultanDraw.roundedRectBorder(m, logoX, logoY, leftW, 14.0f, 3.0f, 0.5f, colWinBg, colOutline);
            NarysultanFont.draw(m, fIcons, "P", logoX + 4.5f, logoY + 3.5f, colLogo);
            NarysultanDraw.roundedRect(m, logoX + 16.5f, logoY + 3.5f, 0.5f, 7.0f, 0.0f, COL_SEP);
            NarysultanFont.draw(m, fMed75, buildStr, logoX + 20.0f, logoY + 3.5f, colLogo);

            String seg1 = user;
            String seg2 = fps + " fps";
            String seg3 = ping + " ms";
            String seg4 = LocalTime.now().format(TIME_FMT);
            float s1w = NarysultanFont.width(fMed75, seg1);
            float s2w = NarysultanFont.width(fMed75, seg2);
            float s3w = NarysultanFont.width(fMed75, seg3);
            float s4w = NarysultanFont.width(fMed75, seg4);
            float rightX = logoX + leftW + 2.5f;
            float rightW = s1w + s2w + s3w + s4w + 35.0f;

            NarysultanDraw.roundedRectBorder(m, rightX, logoY, rightW, 14.0f, 3.0f, 0.5f, colWinBg, colOutline);
            float cx = rightX + 5.0f;
            NarysultanFont.draw(m, fMed75, seg1, cx, logoY + 3.5f, COL_TEXT);
            cx += s1w + 4.0f;
            NarysultanDraw.roundedRect(m, cx, logoY + 3.5f, 0.5f, 7.0f, 0.0f, COL_SEP);
            cx += 4.5f;
            NarysultanFont.draw(m, fMed75, seg2, cx, logoY + 3.5f, COL_TEXT);
            cx += s2w + 4.0f;
            NarysultanDraw.roundedRect(m, cx, logoY + 3.5f, 0.5f, 7.0f, 0.0f, COL_SEP);
            cx += 4.5f;
            NarysultanFont.draw(m, fMed75, seg3, cx, logoY + 3.5f, COL_TEXT);
            cx += s3w + 4.0f;
            NarysultanDraw.roundedRect(m, cx, logoY + 3.5f, 0.5f, 7.0f, 0.0f, COL_SEP);
            cx += 4.5f;
            NarysultanFont.draw(m, fMed75, seg4, cx, logoY + 3.5f, COL_TEXT);

            double dx = mc.player.getX() - mc.player.lastX;
            double dz = mc.player.getZ() - mc.player.lastZ;
            double bps = Math.hypot(dx, dz) * 20.0;
            String coords = String.format(Locale.US, "%d, %d, %d", (int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ());
            String bpsStr = String.format(Locale.US, "%.1f bps", bps);
            float cw = NarysultanFont.width(fMed75, coords);
            float bw = NarysultanFont.width(fMed75, bpsStr);
            float coordPillW = 22.0f + cw + 9.0f + bw;

            NarysultanDraw.roundedRectBorder(m, logoX, logoY + 15.5f, coordPillW, 14.0f, 3.0f, 0.5f, colWinBg, colOutline);
            NarysultanFont.draw(m, fIcons, "F", logoX + 4.0f, logoY + 19.0f, colLogo);
            NarysultanDraw.roundedRect(m, logoX + 15.0f, logoY + 19.0f, 0.5f, 7.0f, 0.0f, COL_SEP);
            NarysultanFont.draw(m, fMed75, coords, logoX + 18.0f, logoY + 19.0f, COL_TEXT);
            NarysultanDraw.roundedRect(m, logoX + 22.0f + cw, logoY + 19.0f, 0.5f, 7.0f, 0.0f, COL_SEP);
            NarysultanFont.draw(m, fMed75, bpsStr, logoX + 26.5f + cw, logoY + 19.0f, colLogo);

            if (down && !wasMouseDown && mx >= logoX && mx <= rightX + rightW && my >= logoY && my <= logoY + 30.0f) {
                draggingWidget = 1; dragOffX = (float) mx - logoX; dragOffY = (float) my - logoY;
            }
            if (mmb && !wasMmbDown && mx >= logoX && mx <= rightX + rightW && my >= logoY && my <= logoY + 30.0f) {
                logoX = 4.0f; logoY = 4.0f;
            }
        }

        if (inventory.isEnabled()) {
            float winW = 144.0f;
            if (down && !wasMouseDown && mx >= invX && mx <= invX + winW && my >= invY && my <= invY + 65.0f) {
                draggingWidget = 5; dragOffX = (float) mx - invX; dragOffY = (float) my - invY;
            }
            drawWindowHeader(m, "A", "Inventory", invX, invY, winW);
            float baseRowY = invY + 16.0f;
            for (int row = 0; row < 3; row++) {
                float ry = baseRowY + row * 16.5f;
                NarysultanDraw.roundedRectBorder(m, invX, ry, 144.0f, 16.0f, 4.0f, 0.5f, colWinBg, colOutline);
                for (int col = 0; col < 8; col++) {
                    NarysultanDraw.roundedRect(m, invX + 16.0f + col * 16.0f, ry + 3.5f, 0.5f, 9.0f, 0.0f, COL_SEP);
                }
                for (int col = 0; col < 9; col++) {
                    int slot = 9 + row * 9 + col;
                    ItemStack st = mc.player.getInventory().getStack(slot);
                    if (!st.isEmpty()) {
                        float ix = invX + col * 16.0f + 3.0f;
                        float iy = ry + 3.0f;
                        renderScaledItem(m, st, ix, iy, 0.625f);
                        if (st.getCount() > 1) {
                            String cnt = String.valueOf(st.getCount());
                            NarysultanFont.draw(m, fReg6, cnt, ix + 10.0f - NarysultanFont.width(fReg6, cnt), iy + 5.5f, COL_TEXT);
                        }
                    }
                }
            }
        }

        if (hotkeys.isEnabled()) {
            List<Module> bound = new ArrayList<>();
            float maxKeyW = 18.0f;
            float winW = 74.0f;
            for (Module mod : ModuleManager.getInstance().getModules()) {
                if (mod.isEnabled() && mod.getKeyCode() > 0 && !mod.isHidden() && !"HUD".equals(mod.getName())) {
                    bound.add(mod);
                    String kn = formatShortKey(mod.getKeyCode());
                    float kw = NarysultanFont.width(fMed65, kn) + 8.0f;
                    if (kw > maxKeyW) maxKeyW = kw;
                }
            }
            for (Module mod : bound) {
                float rw = NarysultanFont.width(fMed65, mod.getName()) + maxKeyW + 14.0f;
                if (rw > winW) winW = rw;
            }
            if (!bound.isEmpty() || chatOpen) {
                if (down && !wasMouseDown && mx >= hotkeysX && mx <= hotkeysX + winW && my >= hotkeysY && my <= hotkeysY + 15.0f) {
                    draggingWidget = 2; dragOffX = (float) mx - hotkeysX; dragOffY = (float) my - hotkeysY;
                }
                drawWindowHeader(m, "C", "Hotkeys", hotkeysX, hotkeysY, winW);
                float ry = hotkeysY + 16.0f;
                for (Module mod : bound) {
                    String kn = formatShortKey(mod.getKeyCode());
                    NarysultanDraw.roundedRectBorder(m, hotkeysX, ry, winW, 11.0f, 2.5f, 0.5f, colWinBg, colOutline);
                    NarysultanFont.draw(m, fMed65, mod.getName(), hotkeysX + 3.0f, ry + 2.5f, COL_TEXT);
                    NarysultanDraw.roundedRect(m, hotkeysX + winW - maxKeyW, ry + 2.0f, 0.5f, 7.0f, 0.0f, COL_SEP);
                    NarysultanFont.drawCentered(m, fMed65, kn, hotkeysX + winW - maxKeyW * 0.5f, ry + 2.5f, colLogo);
                    ry += 11.5f;
                }
            }
        }

        if (potions.isEnabled()) {
            Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
            List<StatusEffectInstance> visibleEffects = new ArrayList<>();
            for (StatusEffectInstance ef : effects) {
                if (ef.getEffectType().equals(StatusEffects.NIGHT_VISION) && ef.isAmbient() && !ef.shouldShowIcon()) {
                    continue;
                }
                visibleEffects.add(ef);
            }
            if (!visibleEffects.isEmpty() || chatOpen) {
                float winW = 92.0f;
                float durColW = 24.0f;
                for (StatusEffectInstance ef : visibleEffects) {
                    String name = ef.getEffectType().value().getName().getString() + " " + (ef.getAmplifier() + 1);
                    String dur = ef.isInfinite() ? "**" : StatusEffectUtil.getDurationText(ef, 1.0f, 20.0f).getString();
                    float dw = NarysultanFont.width(fMed65, dur) + 8.0f;
                    if (dw > durColW) durColW = dw;
                    float rw = 13.0f + NarysultanFont.width(fMed65, name) + durColW + 10.0f;
                    if (rw > winW) winW = rw;
                }
                if (down && !wasMouseDown && mx >= potionsX && mx <= potionsX + winW && my >= potionsY && my <= potionsY + 15.0f) {
                    draggingWidget = 3; dragOffX = (float) mx - potionsX; dragOffY = (float) my - potionsY;
                }
                drawWindowHeader(m, "E", "Active potions", potionsX, potionsY, winW);
                float ry = potionsY + 16.0f;
                for (StatusEffectInstance ef : visibleEffects) {
                    String name = ef.getEffectType().value().getName().getString() + " " + (ef.getAmplifier() + 1);
                    String dur = ef.isInfinite() ? "**" : StatusEffectUtil.getDurationText(ef, 1.0f, 20.0f).getString();
                    boolean harmful = ef.getEffectType().value().getCategory() == StatusEffectCategory.HARMFUL;
                    int effCol = 0xFF000000 | ef.getEffectType().value().getColor();

                    NarysultanDraw.roundedRectBorder(m, potionsX, ry, winW, 11.0f, 2.5f, 0.5f, colWinBg, colOutline);
                    NarysultanDraw.roundedRect(m, potionsX + 3.0f, ry + 3.0f, 5.0f, 5.0f, 2.5f, effCol);
                    NarysultanFont.draw(m, fMed65, name, potionsX + 11.0f, ry + 2.5f, harmful ? COL_BAD_EFFECT : COL_TEXT);
                    NarysultanDraw.roundedRect(m, potionsX + winW - durColW, ry + 2.0f, 0.5f, 7.0f, 0.0f, COL_SEP);
                    NarysultanFont.drawCentered(m, fMed65, dur, potionsX + winW - durColW * 0.5f, ry + 2.5f, COL_TEXT);
                    ry += 11.5f;
                }
            }
        }

        if (cooldowns.isEnabled()) {
            List<Item> activeCd = new ArrayList<>();
            Map<Item, Float> cdPct = new HashMap<>();
            for (Item it : TRACKED_COOLDOWN_ITEMS) {
                float pct = mc.player.getItemCooldownManager().getCooldownProgress(new ItemStack(it), event.getTickDelta());
                if (pct > 0.0f) {
                    activeCd.add(it);
                    cdPct.put(it, pct);
                }
            }
            if (!activeCd.isEmpty() || chatOpen) {
                float winW = 82.0f;
                for (Item it : activeCd) {
                    String iname = new ItemStack(it).getName().getString();
                    float rw = NarysultanFont.width(fMed65, iname) + 38.0f;
                    if (rw > winW) winW = rw;
                }
                if (down && !wasMouseDown && mx >= cooldownsX && mx <= cooldownsX + winW && my >= cooldownsY && my <= cooldownsY + 15.0f) {
                    draggingWidget = 6; dragOffX = (float) mx - cooldownsX; dragOffY = (float) my - cooldownsY;
                }
                drawWindowHeader(m, "T", "Cooldowns", cooldownsX, cooldownsY, winW);
                float ry = cooldownsY + 16.0f;
                for (Item it : activeCd) {
                    ItemStack st = new ItemStack(it);
                    String iname = st.getName().getString();
                    float pct = cdPct.getOrDefault(it, 0.0f);
                    String secStr = String.format(Locale.US, "%.1fs", pct * 15.0f);

                    NarysultanDraw.roundedRectBorder(m, cooldownsX, ry, winW, 11.0f, 2.5f, 0.5f, colWinBg, colOutline);
                    NarysultanFont.draw(m, fMed65, iname, cooldownsX + 3.0f, ry + 2.5f, COL_TEXT);
                    int swTxt = NarysultanFont.width(fMed65, secStr);
                    NarysultanFont.draw(m, fMed65, secStr, cooldownsX + winW - 16.0f - swTxt, ry + 2.5f, colLogo);
                    NarysultanDraw.roundedRect(m, cooldownsX + winW - 13.0f, ry + 2.0f, 0.5f, 7.0f, 0.0f, COL_SEP);
                    renderScaledItem(m, st, cooldownsX + winW - 10.5f, ry + 1.5f, 0.5f);
                    ry += 11.5f;
                }
            }
        }

        if (staffOnline.isEnabled()) {
            List<PlayerListEntry> onlineStaff = new ArrayList<>();
            if (mc.getNetworkHandler() != null) {
                Set<String> manualStaff = CommandManager.getStaffList();
                for (PlayerListEntry entry : mc.getNetworkHandler().getPlayerList()) {
                    String name = entry.getProfile().name();
                    String disp = entry.getDisplayName() != null ? entry.getDisplayName().getString() : name;
                    String teamPre = entry.getScoreboardTeam() != null ? entry.getScoreboardTeam().getPrefix().getString() : "";
                    String combined = (teamPre + " " + disp).toLowerCase(Locale.ROOT);
                    boolean isStaff = manualStaff.stream().anyMatch(s -> s.equalsIgnoreCase(name));
                    if (!isStaff) {
                        for (String kw : STAFF_KEYWORDS) {
                            if (combined.contains(kw)) {
                                isStaff = true;
                                break;
                            }
                        }
                    }
                    if (isStaff) onlineStaff.add(entry);
                }
            }
            if (!onlineStaff.isEmpty() || chatOpen) {
                float winW = 78.0f;
                for (PlayerListEntry entry : onlineStaff) {
                    String disp = entry.getDisplayName() != null ? entry.getDisplayName().getString() : entry.getProfile().name();
                    float rw = NarysultanFont.width(fMed65, disp) + 28.0f;
                    if (rw > winW) winW = rw;
                }
                if (down && !wasMouseDown && mx >= staffX && mx <= staffX + winW && my >= staffY && my <= staffY + 15.0f) {
                    draggingWidget = 7; dragOffX = (float) mx - staffX; dragOffY = (float) my - staffY;
                }
                drawWindowHeader(m, "O", "Staff online", staffX, staffY, winW);
                float ry = staffY + 16.0f;
                for (PlayerListEntry entry : onlineStaff) {
                    String disp = entry.getDisplayName() != null ? entry.getDisplayName().getString() : entry.getProfile().name();
                    NarysultanDraw.roundedRectBorder(m, staffX, ry, winW, 11.0f, 2.5f, 0.5f, colWinBg, colOutline);
                    Identifier skinTex = entry.getSkinTextures().body().texturePath();
                    NarysultanDraw.drawTextureRegion(m, skinTex, (int) (staffX + 2.5f), (int) (ry + 1.5f), 8, 8, 8.0f, 8.0f, 8, 8, 64, 64);
                    NarysultanFont.draw(m, fMed65, disp, staffX + 13.0f, ry + 2.5f, COL_TEXT);
                    NarysultanDraw.roundedRect(m, staffX + winW - 13.0f, ry + 2.0f, 0.5f, 7.0f, 0.0f, COL_SEP);
                    boolean spec = entry.getGameMode() == GameMode.SPECTATOR;
                    NarysultanDraw.roundedRect(m, staffX + winW - 8.5f, ry + 3.5f, 4.0f, 4.0f, 2.0f, spec ? 0xFFFFAA00 : 0xFF55FF55);
                    ry += 11.5f;
                }
            }
        }

        if (funtimeBinds.isEnabled()) {
            List<ItemBindEntry> itemBinds = collectItemBinds();
            if (!itemBinds.isEmpty() || chatOpen) {
                float curX = bindsX;
                for (ItemBindEntry ib : itemBinds) {
                    String kStr = formatShortKey(ib.keyCode);
                    float kw = NarysultanFont.width(fReg6, kStr);
                    float pillW = 16.0f + kw + 7.0f;
                    NarysultanDraw.roundedRectBorder(m, curX, bindsY, pillW, 13.0f, 3.0f, 0.5f, colWinBg, colOutline);
                    renderScaledItem(m, new ItemStack(ib.item), curX + 2.0f, bindsY + 2.5f, 0.5f);
                    NarysultanDraw.roundedRect(m, curX + 12.0f, bindsY + 2.5f, 0.5f, 8.0f, 0.0f, COL_SEP);
                    NarysultanFont.draw(m, fReg6, kStr, curX + 14.5f, bindsY + 3.5f, colLogo);
                    curX += pillW + 2.0f;
                }
                float totalW = Math.max(40.0f, curX - bindsX);
                if (down && !wasMouseDown && mx >= bindsX && mx <= bindsX + totalW && my >= bindsY && my <= bindsY + 13.0f) {
                    draggingWidget = 8; dragOffX = (float) mx - bindsX; dragOffY = (float) my - bindsY;
                }
            }
        }

        if (targetInfo.isEnabled()) {
            Aura aura = ModuleManager.getInstance().get(Aura.class);
            LivingEntity target = (aura != null && aura.isEnabled()) ? aura.getTarget() : null;
            if (target == null && mc.targetedEntity instanceof LivingEntity) {
                target = (LivingEntity) mc.targetedEntity;
            }
            if (target == null && chatOpen) {
                target = mc.player;
            }
            if (target != null && target.isAlive()) {
                float tw = 118.0f, th = 38.0f;
                if (down && !wasMouseDown && mx >= targetX && mx <= targetX + tw && my >= targetY && my <= targetY + th) {
                    draggingWidget = 4; dragOffX = (float) mx - targetX; dragOffY = (float) my - targetY;
                }
                float hp = Math.max(0.0f, target.getHealth());
                float maxHp = Math.max(1.0f, target.getMaxHealth());
                smoothHp += (hp - smoothHp) * 0.2f;
                float pct = Math.max(0.0f, Math.min(1.0f, smoothHp / maxHp));

                NarysultanDraw.roundedRectBorder(m, targetX, targetY, tw, th, 8.0f, 0.5f, colWinBg, colOutline);

                if (target instanceof AbstractClientPlayerEntity) {
                    float hurt = target.hurtTime > 0 ? (target.hurtTime / 10.0f) : 0.0f;
                    int gb = Math.max(0, Math.min(255, Math.round(255.0f * (1.0f - hurt * 0.6f))));
                    int tint = 0xFFFF0000 | (gb << 8) | gb;
                    Identifier skinTex = ((AbstractClientPlayerEntity) target).getSkin().body().texturePath();
                    m.drawTexture(RenderPipelines.GUI_TEXTURED, skinTex, (int) (targetX + 3.0f), (int) (targetY + 3.0f), 8.0f, 8.0f, 32, 32, 8, 8, 64, 64, tint);
                    m.drawTexture(RenderPipelines.GUI_TEXTURED, skinTex, (int) (targetX + 3.0f), (int) (targetY + 3.0f), 40.0f, 8.0f, 32, 32, 8, 8, 64, 64, tint);
                } else {
                    NarysultanDraw.roundedRect(m, targetX + 3.0f, targetY + 3.0f, 32.0f, 32.0f, 5.0f, 0x443B2A4C);
                    NarysultanFont.drawCentered(m, NarysultanFont.icons18(), "N", targetX + 19.0f, targetY + 10.0f, colLogo);
                }

                String tName = target.getName().getString();
                if (tName.length() > 13) tName = tName.substring(0, 13);
                NarysultanFont.draw(m, fMed9, tName, targetX + 38.0f, targetY + 4.5f, COL_TEXT);

                float eqX = targetX + 38.0f;
                float eqY = targetY + 16.0f;
                List<ItemStack> gear = new ArrayList<>();
                if (!target.getMainHandStack().isEmpty()) gear.add(target.getMainHandStack());
                if (!target.getOffHandStack().isEmpty()) gear.add(target.getOffHandStack());
                for (EquipmentSlot eq : new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
                    ItemStack ar = target.getEquippedStack(eq);
                    if (!ar.isEmpty()) gear.add(ar);
                }
                for (ItemStack st : gear) {
                    renderScaledItem(m, st, eqX, eqY, 0.5f);
                    eqX += 9.5f;
                }

                float barX = targetX + 38.0f;
                float barY = targetY + 27.0f;
                float barW = tw - 42.0f;
                NarysultanDraw.roundedRect(m, barX, barY, barW, 7.0f, 2.0f, 0x881E142B);
                if (pct > 0.01f) {
                    NarysultanDraw.roundedGradientH(m, barX, barY, Math.max(4.0f, barW * pct), 7.0f, 2.0f, colLogo, colLogoDark);
                }
                String hpText = String.format(Locale.US, "%.1f", hp + target.getAbsorptionAmount());
                NarysultanFont.drawCentered(m, fReg6, hpText, barX + barW * 0.5f, barY + 1.0f, COL_TEXT);
            }
        }

        if (armor.isEnabled()) {
            EquipmentSlot[] armorSlots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            boolean hasAnyArmor = false;
            for (EquipmentSlot eq : armorSlots) {
                if (!mc.player.getEquippedStack(eq).isEmpty()) {
                    hasAnyArmor = true;
                    break;
                }
            }
            if (hasAnyArmor || chatOpen) {
                if (down && !wasMouseDown && mx >= armorX && mx <= armorX + 76.0f && my >= armorY && my <= armorY + 24.0f) {
                    draggingWidget = 9; dragOffX = (float) mx - armorX; dragOffY = (float) my - armorY;
                }
                NarysultanDraw.roundedRectBorder(m, armorX, armorY, 76.0f, 24.0f, 4.0f, 0.5f, colWinBg, colOutline);
                for (int slotIdx = 0; slotIdx < armorSlots.length; slotIdx++) {
                    ItemStack st = mc.player.getEquippedStack(armorSlots[slotIdx]);
                    float ix = armorX + 3.0f + slotIdx * 18.0f;
                    float iy = armorY + 2.0f;
                    if (!st.isEmpty()) {
                        m.drawItem(st, (int) ix, (int) iy);
                        float maxD = Math.max(1, st.getMaxDamage());
                        float remD = Math.max(0, maxD - st.getDamage());
                        float dPct = MathHelper.clamp(remD / maxD, 0.0f, 1.0f);
                        NarysultanDraw.roundedRect(m, ix, armorY + 18.5f, 16.0f, 3.0f, 0.5f, 0x881E142B);
                        NarysultanDraw.roundedRect(m, ix, armorY + 18.5f, 16.0f * dPct, 3.0f, 0.5f, colLogo);
                    }
                }
            }
        }

        if (totems.isEnabled()) {
            int count = 0;
            for (int i = 0; i < mc.player.getInventory().size(); i++) {
                if (mc.player.getInventory().getStack(i).getItem() == Items.TOTEM_OF_UNDYING) {
                    count += mc.player.getInventory().getStack(i).getCount();
                }
            }
            if (count > 0) {
                int tx = sw / 2 - 110;
                int ty = sh - 55;
                NarysultanDraw.roundedRectBorder(m, tx - 2.0f, ty - 2.0f, 20.0f, 20.0f, 4.0f, 0.5f, colWinBg, colOutline);
                ItemStack totem = new ItemStack(Items.TOTEM_OF_UNDYING, count);
                m.drawItem(totem, tx, ty);
                m.drawStackOverlay(mc.textRenderer, totem, tx, ty);
            }
        }

        if (CommandManager.isGpsActive()) {
            double gx = CommandManager.getGpsX();
            double gz = CommandManager.getGpsZ();
            double dx = gx - mc.player.getX();
            double dz = gz - mc.player.getZ();
            double dist = Math.hypot(dx, dz);
            float yawToTarget = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0) - mc.player.getYaw();

            float cx = sw * 0.5f;
            float cy = sh * 0.5f - 38.0f;
            m.getMatrices().pushMatrix();
            m.getMatrices().translate(cx, cy);
            m.getMatrices().rotate((float) Math.toRadians(yawToTarget));
            NarysultanDraw.drawTintedTexture(m, GPS_ARROW_TEX, -9.0f, -9.0f, 18.0f, 18.0f, colLogo);
            m.getMatrices().popMatrix();

            String distTxt = String.format(Locale.US, "%.0fm", dist);
            NarysultanFont.drawCentered(m, fMed65, distTxt, cx, cy + 11.0f, COL_TEXT);
        }

        if (notifications.isEnabled()) {
            List<NotificationManager.Notification> list = NotificationManager.getNotifications();
            float ny = sh - 34.0f;
            for (int i = list.size() - 1; i >= 0; i--) {
                NotificationManager.Notification n = list.get(i);
                long age = System.currentTimeMillis() - n.createdAt;
                float k = Math.min(1.0f, age / 180.0f);
                String txt = n.title + " " + n.message;
                int nw = NarysultanFont.width(fMed75, txt) + 24;
                float nx = sw - (nw + 6) * k;
                NarysultanDraw.roundedRectBorder(m, nx, ny, nw, 15.0f, 3.0f, 0.5f, colWinBg, colOutline);
                NarysultanFont.draw(m, fIcons, n.enabled ? "P" : "N", nx + 4.0f, ny + 4.0f, n.enabled ? 0xFFBDFF00 : 0xFFFF4D4D);
                NarysultanDraw.roundedRect(m, nx + 15.5f, ny + 3.0f, 0.5f, 9.0f, 0.0f, COL_SEP);
                NarysultanFont.draw(m, fMed75, txt, nx + 18.0f, ny + 4.0f, COL_TEXT);
                ny -= 17.0f;
            }
        }

        wasMouseDown = down;
        wasMmbDown = mmb;
    }

    private static final class ItemBindEntry {
        final Item item;
        final int keyCode;
        ItemBindEntry(Item item, int keyCode) {
            this.item = item; this.keyCode = keyCode;
        }
    }

    private List<ItemBindEntry> collectItemBinds() {
        List<ItemBindEntry> list = new ArrayList<>();
        ClickPearl cp = ModuleManager.getInstance().get(ClickPearl.class);
        if (cp != null && cp.getKeyCode() > 0) list.add(new ItemBindEntry(Items.ENDER_PEARL, cp.getKeyCode()));
        ElytraHelper eh = ModuleManager.getInstance().get(ElytraHelper.class);
        if (eh != null && eh.getKeyCode() > 0) list.add(new ItemBindEntry(Items.ELYTRA, eh.getKeyCode()));
        AutoPotion ap = ModuleManager.getInstance().get(AutoPotion.class);
        if (ap != null && ap.getKeyCode() > 0) list.add(new ItemBindEntry(Items.SPLASH_POTION, ap.getKeyCode()));
        if (list.isEmpty()) {
            list.add(new ItemBindEntry(Items.ENDER_PEARL, GLFW.GLFW_KEY_G));
            list.add(new ItemBindEntry(Items.FIREWORK_ROCKET, GLFW.GLFW_KEY_V));
        }
        return list;
    }

    private static String formatShortKey(int code) {
        if (code <= 0) return "-";
        String kn = GLFW.glfwGetKeyName(code, 0);
        if (kn != null) return kn.toUpperCase(Locale.ROOT);
        if (code == GLFW.GLFW_KEY_RIGHT_SHIFT) return "RSH";
        if (code == GLFW.GLFW_KEY_LEFT_SHIFT) return "LSH";
        if (code == GLFW.GLFW_KEY_RIGHT_CONTROL) return "RCTL";
        if (code == GLFW.GLFW_KEY_LEFT_CONTROL) return "LCTL";
        if (code == GLFW.GLFW_KEY_LEFT_ALT) return "LALT";
        if (code == GLFW.GLFW_KEY_RIGHT_ALT) return "RALT";
        return "K" + code;
    }
}
