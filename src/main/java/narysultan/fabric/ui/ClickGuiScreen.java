package narysultan.fabric.ui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import narysultan.fabric.manager.ConfigManager;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.module.visual.Interface;
import narysultan.fabric.setting.*;
import org.lwjgl.glfw.GLFW;

import java.util.*;

public class ClickGuiScreen extends Screen {
    private static final Identifier CHECK_TEX = Identifier.of("narysultan-client", "icons/gui/check.png");
    private static final Identifier XMARK_TEX = Identifier.of("narysultan-client", "icons/gui/xmark.png");

    private static int colBasic = 0xE1131019;
    private static int colOutline = 0x32673199;
    private static int colFieldActive = 0x3356317F;
    private static int colFieldInactive = 0x0A56397F;
    private static final int COL_TEXT = 0xFFFFFFFF;
    private static final int COL_INACTIVE_TEXT = 0xAFFFFFFF;
    private static final int COL_PREMIUM_TEXT = 0xFFBDA966;
    private static int colSlider = 0xFF764899;
    private static final int COL_SLIDER_CIRCLE = 0xFFFFFFFF;
    private static final int COL_SWITCH_ON = 0xFFBDFF00;
    private static final int COL_SWITCH_OFF = 0xFFFF0000;
    private static int colBtnActive = 0xFF4E3366;
    private static int colBtnInactive = 0x783B2A4C;
    private static int colScrollbar = 0x1EB376FD;

    private static final String[] THEME_NAMES = {
        "Narysultan Purple", "Narysultan Cyan", "Crimson Night", "Emerald Dark", "Royal Gold"
    };

    private static final float PANEL_W = 120.0f;
    private static final float PANEL_H = 275.0f;
    private static final float HEADER_H = 24.0f;
    private static final float MOD_X_OFF = 9.0f;
    private static final float MOD_W = 102.0f;
    private static final float MOD_H = 17.0f;
    private static final float MOD_GAP = 3.0f;

    private final Map<Category, float[]> panelPos = new EnumMap<>(Category.class);
    private final Map<Category, Float> panelScroll = new EnumMap<>(Category.class);
    private final Set<Module> expanded = new HashSet<>();

    private boolean positionsInitialized = false;
    private int lastInitW = -1, lastInitH = -1;
    private float uiScale = 1.0f;
    private SliderSetting draggingSlider = null;
    private float sliderX, sliderW;
    private Category draggingPanel = null;
    private float dragOffsetX, dragOffsetY;

    private BindSetting listeningBind = null;
    private Module listeningModule = null;

    private String searchQuery = "";
    private boolean searchFocused = false;

    private float colorEdX = 10.0f, colorEdY = 50.0f;
    private float configEdX = 140.0f, configEdY = 50.0f;
    private int draggingEditor = 0;
    private int activeThemeIndex = 0;
    private String newConfigName = "";
    private boolean configNameFocused = false;

    public ClickGuiScreen() {
        super(Text.literal("Narysultan ClickGUI"));
        for (Category cat : Category.values()) {
            panelPos.put(cat, new float[]{0f, 0f});
            panelScroll.put(cat, 0.0f);
        }
    }

    private void applyThemePreset(int idx) {
        activeThemeIndex = idx;
        switch (idx) {
            case 1:
                colBasic = 0xE10E151C; colOutline = 0x3800B4D8; colFieldActive = 0x380077B6;
                colFieldInactive = 0x0E0077B6; colSlider = 0xFF00B4D8; colBtnActive = 0xFF005F88;
                colBtnInactive = 0x78182C3C; colScrollbar = 0x2800E5FF;
                Interface.colWinBg = 0xA70C1319; Interface.colOutline = 0x3800B4D8;
                Interface.colLogo = 0xFF00E5FF; Interface.colLogoDark = 0xFF0077B6;
                break;
            case 2:
                colBasic = 0xE1190E12; colOutline = 0x38D90429; colFieldActive = 0x389B0828;
                colFieldInactive = 0x0E9B0828; colSlider = 0xFFE63946; colBtnActive = 0xFF6E1423;
                colBtnInactive = 0x783A1821; colScrollbar = 0x28FF4D6D;
                Interface.colWinBg = 0xA7190C10; Interface.colOutline = 0x38D90429;
                Interface.colLogo = 0xFFFF4D6D; Interface.colLogoDark = 0xFFA4133C;
                break;
            case 3:
                colBasic = 0xE10E1814; colOutline = 0x382EC4B6; colFieldActive = 0x381B7F6E;
                colFieldInactive = 0x0E1B7F6E; colSlider = 0xFF2EC4B6; colBtnActive = 0xFF1A5E53;
                colBtnInactive = 0x78193832; colScrollbar = 0x2852B788;
                Interface.colWinBg = 0xA70C1813; Interface.colOutline = 0x382EC4B6;
                Interface.colLogo = 0xFF52B788; Interface.colLogoDark = 0xFF2D6A4F;
                break;
            case 4:
                colBasic = 0xE118150E; colOutline = 0x38E09F3E; colFieldActive = 0x389E6B24;
                colFieldInactive = 0x0E9E6B24; colSlider = 0xFFE09F3E; colBtnActive = 0xFF6B4C1E;
                colBtnInactive = 0x78382B19; colScrollbar = 0x28FFD166;
                Interface.colWinBg = 0xA718140C; Interface.colOutline = 0x38E09F3E;
                Interface.colLogo = 0xFFFFD166; Interface.colLogoDark = 0xFFB5832A;
                break;
            default:
                colBasic = 0xE1131019; colOutline = 0x32673199; colFieldActive = 0x3356317F;
                colFieldInactive = 0x0A56397F; colSlider = 0xFF764899; colBtnActive = 0xFF4E3366;
                colBtnInactive = 0x783B2A4C; colScrollbar = 0x1EB376FD;
                Interface.colWinBg = 0xA7130C19; Interface.colOutline = 0x32673199;
                Interface.colLogo = 0xFFC685FF; Interface.colLogoDark = 0xFF8B47CC;
                break;
        }
    }

    private float computeUiScale() {
        Category[] cats = Category.values();
        float neededW = cats.length * PANEL_W + (cats.length - 1) * 6.0f + 20.0f;
        float neededH = PANEL_H + 68.0f;
        float sx = this.width / neededW;
        float sy = this.height / neededH;
        return MathHelper.clamp(Math.min(1.0f, Math.min(sx, sy)), 0.45f, 1.0f);
    }

    private float virtW() { return this.width / uiScale; }
    private float virtH() { return this.height / uiScale; }

    @Override
    protected void init() {
        uiScale = computeUiScale();
        if (!positionsInitialized || lastInitW != this.width || lastInitH != this.height) {
            Category[] cats = Category.values();
            float vw = virtW();
            float vh = virtH();
            float gap = 6.0f;
            float totalW = cats.length * PANEL_W + (cats.length - 1) * gap;
            float startX = Math.max(8.0f, (vw - totalW) * 0.5f);
            float startY = Math.max(24.0f, (vh - PANEL_H) * 0.5f - 8.0f);
            for (int i = 0; i < cats.length; i++) {
                panelPos.put(cats[i], new float[]{startX + i * (PANEL_W + gap), startY});
            }
            colorEdX = 10.0f;
            colorEdY = Math.max(24.0f, startY);
            configEdX = Math.max(140.0f, vw - 130.0f);
            configEdY = Math.max(24.0f, startY);
            positionsInitialized = true;
            lastInitW = this.width;
            lastInitH = this.height;
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private float getSettingHeight(Setting<?> s) {
        if (s instanceof BooleanSetting || s instanceof BindSetting) return 15.0f;
        if (s instanceof SliderSetting) return 24.0f;
        if (s instanceof ModeSetting) {
            ModeSetting ms = (ModeSetting) s;
            NarysultanFont f = NarysultanFont.regular6();
            float rowX = 4.0f;
            int rows = 1;
            for (String mode : ms.getModes()) {
                float chipW = NarysultanFont.width(f, mode) + 8.0f;
                if (rowX + chipW > MOD_W - 4.0f && rowX > 4.0f) {
                    rows++;
                    rowX = 4.0f;
                }
                rowX += chipW + 2.5f;
            }
            return 14.0f + rows * 12.5f + 2.0f;
        }
        return 15.0f;
    }

    private float getModuleCardHeight(Module m) {
        if (!expanded.contains(m)) return MOD_H;
        float h = MOD_H;
        for (Setting<?> s : m.getSettings()) {
            if (s.isVisible()) h += getSettingHeight(s);
        }
        return h + 2.0f;
    }

    private boolean isShiftPressed() {
        if (this.client == null) return false;
        long h = this.client.getWindow().getHandle();
        return GLFW.glfwGetKey(h, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(h, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        uiScale = computeUiScale();
        float vw = virtW();
        float vh = virtH();
        float mX = mouseX / uiScale;
        float mY = mouseY / uiScale;

        Interface hudMod = ModuleManager.getInstance().get(Interface.class);
        if (hudMod == null || hudMod.blur.isEnabled()) {
            ctx.fill(0, 0, this.width, this.height, 0x6606050A);
        }

        double winScale = this.client != null ? this.client.getWindow().getScaleFactor() : 1.0;
        NarysultanShader.setScaleOverride((float) (winScale * uiScale));
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale(uiScale, uiScale);

        if (draggingSlider != null) {
            updateSlider(mX);
        }
        if (draggingPanel != null) {
            float[] pos = panelPos.get(draggingPanel);
            pos[0] = mX - dragOffsetX;
            pos[1] = mY - dragOffsetY;
        }
        if (draggingEditor == 1) {
            colorEdX = mX - dragOffsetX;
            colorEdY = mY - dragOffsetY;
        } else if (draggingEditor == 2) {
            configEdX = mX - dragOffsetX;
            configEdY = mY - dragOffsetY;
        }

        NarysultanFont titleFont = NarysultanFont.medium12();
        NarysultanFont modFont = NarysultanFont.regular85();
        NarysultanFont dotsFont = NarysultanFont.semibold();
        NarysultanFont setFont = NarysultanFont.regular7();
        NarysultanFont smallFont = NarysultanFont.regular6();

        String q = searchQuery.toLowerCase(Locale.ROOT).trim();
        Module hoveredModule = null;

        for (Category cat : Category.values()) {
            float[] pos = panelPos.get(cat);
            float px = pos[0], py = pos[1];
            float scroll = panelScroll.getOrDefault(cat, 0.0f);

            List<Module> mods = new ArrayList<>();
            for (Module m : ModuleManager.getInstance().getByCategory(cat)) {
                if (q.isEmpty() || m.getName().toLowerCase(Locale.ROOT).contains(q)) {
                    mods.add(m);
                }
            }

            float totalContentH = 0.0f;
            for (Module m : mods) {
                totalContentH += getModuleCardHeight(m) + MOD_GAP;
            }
            float viewH = PANEL_H - HEADER_H - 5.0f;
            float maxScroll = Math.max(0.0f, totalContentH - viewH + 5.0f);
            if (scroll > maxScroll) {
                scroll = maxScroll;
                panelScroll.put(cat, scroll);
            }

            NarysultanDraw.roundedRectBorder(ctx, px, py, PANEL_W, PANEL_H, 8.5f, 0.5f, colBasic, colOutline);
            NarysultanFont.drawCentered(ctx, titleFont, cat.getDisplayName(), px + PANEL_W * 0.5f, py + 6.5f, COL_TEXT);

            if (maxScroll > 0.0f) {
                float trackH = 239.0f;
                float thumbH = Math.max(18.0f, trackH * (viewH / Math.max(1.0f, totalContentH)));
                float thumbY = py + 28.0f + (trackH - thumbH) * (scroll / maxScroll);
                NarysultanDraw.roundedRect(ctx, px + PANEL_W - 5.5f, thumbY, 2.0f, thumbH, 1.0f, colScrollbar);
            }

            NarysultanDraw.scissorStart(ctx, px + 5.0, py + HEADER_H, PANEL_W - 10.0, viewH);
            float curY = py + 28.0f - scroll;
            float mx = px + MOD_X_OFF;

            for (Module m : mods) {
                float cardH = getModuleCardHeight(m);
                if (curY + cardH >= py + HEADER_H && curY <= py + PANEL_H) {
                    if (mX >= mx && mX <= mx + MOD_W && mY >= Math.max(py + HEADER_H, curY) && mY <= Math.min(py + PANEL_H, curY + MOD_H)) {
                        hoveredModule = m;
                    }

                    int cardFill = m.isEnabled() ? colFieldActive : colFieldInactive;
                    NarysultanDraw.roundedRectBorder(ctx, mx, curY, MOD_W, cardH, 3.5f, 0.5f, cardFill, colOutline);

                    int nameCol = m.isEnabled() ? COL_TEXT : COL_INACTIVE_TEXT;
                    String label = (listeningModule == m) ? "Press any button..." : m.getName();
                    NarysultanFont.draw(ctx, modFont, label, mx + 4.0f, curY + 4.5f, nameCol);

                    boolean hasSettings = !m.getSettings().isEmpty();
                    if (m.isPremium() && listeningModule != m) {
                        int premW = NarysultanFont.width(smallFont, "PREMIUM");
                        float premX = mx + MOD_W - premW - 3.5f - (hasSettings ? 9.5f : 0.0f);
                        NarysultanFont.draw(ctx, smallFont, "PREMIUM", premX, curY + 5.5f, COL_PREMIUM_TEXT);
                    } else if (m.getKeyCode() > 0 && listeningModule != m && !m.isPremium()) {
                        String kStr = "[" + formatKey(m.getKeyCode()) + "]";
                        int kw = NarysultanFont.width(smallFont, kStr);
                        float kx = mx + MOD_W - kw - 4.0f - (hasSettings ? 9.5f : 0.0f);
                        NarysultanFont.draw(ctx, smallFont, kStr, kx, curY + 5.5f, COL_INACTIVE_TEXT);
                    }

                    if (hasSettings) {
                        int dotsW = NarysultanFont.width(dotsFont, "...");
                        NarysultanFont.draw(ctx, dotsFont, "...", mx + MOD_W - dotsW - 6.0f, curY + 2.5f, COL_TEXT);
                    }

                    if (expanded.contains(m)) {
                        float sy = curY + MOD_H;
                        for (Setting<?> s : m.getSettings()) {
                            if (!s.isVisible()) continue;
                            float sh = getSettingHeight(s);

                            if (s instanceof BooleanSetting) {
                                BooleanSetting bs = (BooleanSetting) s;
                                NarysultanFont.draw(ctx, setFont, s.getName(), mx + 4.0f, sy + 4.0f, COL_TEXT);
                                float cbX = mx + MOD_W - 14.0f;
                                float cbY = sy + sh * 0.5f - 5.0f;
                                NarysultanDraw.roundedRectBorder(ctx, cbX, cbY, 10.0f, 10.0f, 2.5f, 0.5f, 0x00000000, colOutline);
                                if (bs.isEnabled()) {
                                    NarysultanDraw.drawTintedTexture(ctx, CHECK_TEX, cbX + 2.0f, cbY + 2.0f, 6.0f, 6.0f, COL_SWITCH_ON);
                                } else {
                                    NarysultanDraw.drawTintedTexture(ctx, XMARK_TEX, cbX + 3.0f, cbY + 3.0f, 4.0f, 4.0f, COL_SWITCH_OFF);
                                }
                            } else if (s instanceof SliderSetting) {
                                SliderSetting ss = (SliderSetting) s;
                                boolean isInt = Math.floor(ss.getStep()) == ss.getStep();
                                String valStr = isInt ? String.valueOf((int) Math.round(ss.getValue())) : String.format(Locale.US, "%.2f", ss.getValue());
                                NarysultanFont.draw(ctx, setFont, s.getName(), mx + 4.0f, sy + 4.0f, COL_TEXT);

                                int valW = NarysultanFont.width(smallFont, valStr);
                                NarysultanDraw.roundedRectBorder(ctx, mx + MOD_W - 8.0f - valW, sy + 3.0f, valW + 4.0f, 10.0f, 2.0f, 0.5f, colSlider, colOutline);
                                NarysultanFont.draw(ctx, smallFont, valStr, mx + MOD_W - 6.0f - valW, sy + 4.5f, COL_TEXT);

                                float pct = (float) ((ss.getValue() - ss.getMin()) / Math.max(1e-6, ss.getMax() - ss.getMin()));
                                pct = MathHelper.clamp(pct, 0.0f, 1.0f);
                                float trackW = MOD_W - 10.0f;
                                float fillW = pct * trackW;

                                NarysultanDraw.roundedRectBorder(ctx, mx + 5.0f, sy + sh - 8.0f, trackW, 4.0f, 2.0f, 0.5f, 0x00000000, colOutline);
                                if (fillW > 1.0f) {
                                    NarysultanDraw.roundedRect(ctx, mx + 5.5f, sy + sh - 7.5f, Math.max(1.5f, fillW - 1.0f), 3.0f, 1.5f, colSlider);
                                }
                                float thumbX = MathHelper.clamp(mx + fillW, mx + 4.0f, mx + MOD_W - 12.0f);
                                NarysultanDraw.roundedRect(ctx, thumbX + 0.5f, sy + sh - 9.5f, 7.0f, 7.0f, 3.5f, COL_SLIDER_CIRCLE);
                            } else if (s instanceof ModeSetting) {
                                ModeSetting ms = (ModeSetting) s;
                                NarysultanFont.draw(ctx, setFont, s.getName(), mx + 4.0f, sy + 3.0f, COL_TEXT);
                                float chipX = mx + 4.0f;
                                float chipY = sy + 13.0f;
                                for (String mode : ms.getModes()) {
                                    float chipW = NarysultanFont.width(smallFont, mode) + 8.0f;
                                    if (chipX + chipW > mx + MOD_W - 4.0f && chipX > mx + 4.0f) {
                                        chipX = mx + 4.0f;
                                        chipY += 12.5f;
                                    }
                                    boolean active = mode.equalsIgnoreCase(ms.getValue());
                                    NarysultanDraw.roundedRectBorder(ctx, chipX, chipY, chipW, 10.5f, 2.5f, 0.5f,
                                            active ? colBtnActive : colBtnInactive, colOutline);
                                    NarysultanFont.drawCentered(ctx, smallFont, mode, chipX + chipW * 0.5f, chipY + 2.0f,
                                            active ? COL_TEXT : COL_INACTIVE_TEXT);
                                    chipX += chipW + 2.5f;
                                }
                            } else if (s instanceof BindSetting) {
                                BindSetting ks = (BindSetting) s;
                                String kName = listeningBind == ks ? "..." : formatKey(ks.getKeyCode());
                                NarysultanFont.draw(ctx, setFont, s.getName(), mx + 4.0f, sy + 4.0f, COL_TEXT);
                                int kw = NarysultanFont.width(smallFont, kName);
                                NarysultanDraw.roundedRectBorder(ctx, mx + MOD_W - 8.0f - kw, sy + 2.5f, kw + 4.0f, 10.0f, 2.0f, 0.5f, colBtnInactive, colOutline);
                                NarysultanFont.draw(ctx, smallFont, kName, mx + MOD_W - 6.0f - kw, sy + 4.0f, COL_TEXT);
                            }
                            sy += sh;
                        }
                    }
                }
                curY += cardH + MOD_GAP;
            }
            NarysultanDraw.scissorEnd(ctx);
        }

        if (hudMod != null && hudMod.openColorEditor.isEnabled()) {
            float ew = 120.0f, eh = 138.0f;
            NarysultanDraw.roundedRectBorder(ctx, colorEdX, colorEdY, ew, eh, 8.5f, 0.5f, colBasic, colOutline);
            NarysultanFont.drawCentered(ctx, dotsFont, "Color Editor", colorEdX + ew * 0.5f, colorEdY + 7.0f, COL_TEXT);
            for (int i = 0; i < THEME_NAMES.length; i++) {
                float ty = colorEdY + 24.0f + i * 21.0f;
                boolean act = activeThemeIndex == i;
                NarysultanDraw.roundedRectBorder(ctx, colorEdX + 8.0f, ty, ew - 16.0f, 18.0f, 3.5f, 0.5f,
                        act ? colFieldActive : colFieldInactive, colOutline);
                NarysultanFont.drawCentered(ctx, setFont, THEME_NAMES[i], colorEdX + ew * 0.5f, ty + 5.5f, act ? COL_TEXT : COL_INACTIVE_TEXT);
            }
        }

        if (hudMod != null && hudMod.openConfigEditor.isEnabled()) {
            List<String> cfgs = ConfigManager.listConfigs();
            float ew = 120.0f;
            float eh = Math.max(115.0f, 68.0f + cfgs.size() * 19.0f);
            NarysultanDraw.roundedRectBorder(ctx, configEdX, configEdY, ew, eh, 8.5f, 0.5f, colBasic, colOutline);
            NarysultanFont.drawCentered(ctx, dotsFont, "Config Manager", configEdX + ew * 0.5f, configEdY + 7.0f, COL_TEXT);

            NarysultanDraw.roundedRectBorder(ctx, configEdX + 8.0f, configEdY + 24.0f, 68.0f, 16.0f, 3.0f, 0.5f, colFieldInactive, colOutline);
            String cname = newConfigName.isEmpty() && !configNameFocused ? "Name..." : newConfigName + (configNameFocused && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "");
            NarysultanFont.draw(ctx, smallFont, cname, configEdX + 11.0f, configEdY + 29.0f, newConfigName.isEmpty() ? COL_INACTIVE_TEXT : COL_TEXT);

            NarysultanDraw.roundedRectBorder(ctx, configEdX + 79.0f, configEdY + 24.0f, 33.0f, 16.0f, 3.0f, 0.5f, colBtnActive, colOutline);
            NarysultanFont.drawCentered(ctx, smallFont, "Create", configEdX + 95.5f, configEdY + 29.0f, COL_TEXT);

            float cy = configEdY + 45.0f;
            if (cfgs.isEmpty()) {
                NarysultanFont.drawCentered(ctx, smallFont, "No saved configs", configEdX + ew * 0.5f, cy + 12.0f, COL_INACTIVE_TEXT);
            } else {
                for (String c : cfgs) {
                    NarysultanDraw.roundedRectBorder(ctx, configEdX + 8.0f, cy, ew - 16.0f, 16.0f, 3.0f, 0.5f, colFieldInactive, colOutline);
                    NarysultanFont.draw(ctx, smallFont, c, configEdX + 12.0f, cy + 5.0f, COL_TEXT);
                    NarysultanDraw.roundedRectBorder(ctx, configEdX + ew - 46.0f, cy + 2.5f, 22.0f, 11.0f, 2.0f, 0.5f, colBtnActive, colOutline);
                    NarysultanFont.drawCentered(ctx, smallFont, "Load", configEdX + ew - 35.0f, cy + 4.5f, COL_TEXT);
                    NarysultanDraw.roundedRectBorder(ctx, configEdX + ew - 22.0f, cy + 2.5f, 11.0f, 11.0f, 2.0f, 0.5f, 0x88992222, colOutline);
                    NarysultanFont.drawCentered(ctx, smallFont, "X", configEdX + ew - 16.5f, cy + 4.5f, COL_TEXT);
                    cy += 18.5f;
                }
            }
        }

        if (hoveredModule != null) {
            String desc = hoveredModule.getDescription();
            if (desc != null && !desc.isEmpty()) {
                float dw = NarysultanFont.width(NarysultanFont.medium75(), desc);
                float pillW = dw + 14.0f;
                float pillX = (vw - pillW) * 0.5f;
                NarysultanDraw.roundedRectBorder(ctx, pillX, 6.0f, pillW, 17.0f, 8.0f, 0.5f, colBasic, colOutline);
                NarysultanFont.drawCentered(ctx, NarysultanFont.medium75(), desc, vw * 0.5f, 11.0f, COL_TEXT);
            }
        }

        float searchW = 136.0f;
        float searchH = 18.0f;
        float searchX = (vw - searchW) * 0.5f;
        float searchY = vh - 34.0f;
        NarysultanDraw.roundedRectBorder(ctx, searchX, searchY, searchW, searchH, 4.5f, 0.5f, colBasic, colOutline);
        String searchTxt = searchQuery.isEmpty() && !searchFocused
                ? "Search..."
                : searchQuery + (searchFocused && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "");
        NarysultanFont.draw(ctx, setFont, searchTxt, searchX + 7.0f, searchY + 5.5f,
                searchQuery.isEmpty() && !searchFocused ? COL_INACTIVE_TEXT : COL_TEXT);

        boolean ctrlG = this.client != null
                && (GLFW.glfwGetKey(this.client.getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
                    || GLFW.glfwGetKey(this.client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS)
                && GLFW.glfwGetKey(this.client.getWindow().getHandle(), GLFW.GLFW_KEY_G) == GLFW.GLFW_PRESS;
        if (ctrlG) {
            String[] tips = {
                "Bind module key - Middle click / Shift + Left click on module",
                "Reset module setting - Middle click on setting",
                "Search modules - CTRL + F",
                "Move HUD windows - Open Chat (T) and drag with mouse"
            };
            float ty = searchY - tips.length * 11.0f - 4.0f;
            for (String tip : tips) {
                NarysultanFont.drawCentered(ctx, smallFont, tip, vw * 0.5f, ty, COL_TEXT);
                ty += 11.0f;
            }
        } else {
            NarysultanFont.drawCentered(ctx, smallFont, "Additional options - CTRL + G (Hold)", vw * 0.5f, searchY + 21.0f, COL_INACTIVE_TEXT);
        }

        float profY = vh - 36.0f;
        NarysultanDraw.roundedRect(ctx, 4.0f, profY - 0.5f, 33.0f, 33.0f, 5.0f, 0xFF000000);
        if (this.client != null) {
            Identifier skinTex = Identifier.of("narysultan-client", "icons/mainmenu/icon.png");
            boolean isSkin = false;
            if (this.client.player instanceof AbstractClientPlayerEntity) {
                skinTex = ((AbstractClientPlayerEntity) this.client.player).getSkin().body().texturePath();
                isSkin = true;
            }
            if (isSkin) {
                NarysultanDraw.drawTextureRegion(ctx, skinTex, 5, (int) profY, 32, 32, 8.0f, 8.0f, 8, 8, 64, 64);
            } else {
                NarysultanDraw.drawTextureRegion(ctx, skinTex, 5, (int) profY, 32, 32, 0f, 0f, 32, 32, 32, 32);
            }
            String user = this.client.getSession() != null ? this.client.getSession().getUsername() : "Narysultan";
            NarysultanFont.draw(ctx, dotsFont, user, 42.0f, profY + 5.0f, COL_TEXT);
            NarysultanFont.draw(ctx, setFont, "UID: 1448", 42.0f, profY + 18.0f, COL_INACTIVE_TEXT);
        }

        ctx.getMatrices().popMatrix();
        NarysultanShader.clearScaleOverride();

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        uiScale = computeUiScale();
        double mouseX = click.x() / uiScale;
        double mouseY = click.y() / uiScale;
        int button = click.button();
        float vw = virtW();
        float vh = virtH();
        Interface hudMod = ModuleManager.getInstance().get(Interface.class);

        if (hudMod != null && hudMod.openColorEditor.isEnabled()) {
            float ew = 120.0f, eh = 138.0f;
            if (mouseX >= colorEdX && mouseX <= colorEdX + ew && mouseY >= colorEdY && mouseY <= colorEdY + eh) {
                if (mouseY < colorEdY + 22.0f && button == 0) {
                    draggingEditor = 1;
                    dragOffsetX = (float) mouseX - colorEdX;
                    dragOffsetY = (float) mouseY - colorEdY;
                    return true;
                }
                for (int i = 0; i < THEME_NAMES.length; i++) {
                    float ty = colorEdY + 24.0f + i * 21.0f;
                    if (mouseX >= colorEdX + 8.0f && mouseX <= colorEdX + ew - 8.0f && mouseY >= ty && mouseY <= ty + 18.0f) {
                        applyThemePreset(i);
                        return true;
                    }
                }
                return true;
            }
        }

        if (hudMod != null && hudMod.openConfigEditor.isEnabled()) {
            List<String> cfgs = ConfigManager.listConfigs();
            float ew = 120.0f;
            float eh = Math.max(115.0f, 68.0f + cfgs.size() * 19.0f);
            if (mouseX >= configEdX && mouseX <= configEdX + ew && mouseY >= configEdY && mouseY <= configEdY + eh) {
                if (mouseY < configEdY + 22.0f && button == 0) {
                    draggingEditor = 2;
                    dragOffsetX = (float) mouseX - configEdX;
                    dragOffsetY = (float) mouseY - configEdY;
                    return true;
                }
                if (mouseX >= configEdX + 8.0f && mouseX <= configEdX + 76.0f && mouseY >= configEdY + 24.0f && mouseY <= configEdY + 40.0f) {
                    configNameFocused = true;
                    searchFocused = false;
                    return true;
                }
                if (mouseX >= configEdX + 79.0f && mouseX <= configEdX + 112.0f && mouseY >= configEdY + 24.0f && mouseY <= configEdY + 40.0f) {
                    String n = newConfigName.trim();
                    if (!n.isEmpty()) {
                        ConfigManager.saveNamed(n);
                        newConfigName = "";
                        configNameFocused = false;
                    }
                    return true;
                }
                float cy = configEdY + 45.0f;
                for (String c : cfgs) {
                    if (mouseX >= configEdX + ew - 46.0f && mouseX <= configEdX + ew - 24.0f && mouseY >= cy + 2.5f && mouseY <= cy + 13.5f) {
                        ConfigManager.loadNamed(c);
                        return true;
                    }
                    if (mouseX >= configEdX + ew - 22.0f && mouseX <= configEdX + ew - 11.0f && mouseY >= cy + 2.5f && mouseY <= cy + 13.5f) {
                        ConfigManager.removeNamed(c);
                        return true;
                    }
                    cy += 18.5f;
                }
                return true;
            }
        }
        configNameFocused = false;

        float searchW = 136.0f;
        float searchH = 18.0f;
        float searchX = (vw - searchW) * 0.5f;
        float searchY = vh - 34.0f;
        if (mouseX >= searchX && mouseX <= searchX + searchW && mouseY >= searchY && mouseY <= searchY + searchH) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;

        NarysultanFont smallFont = NarysultanFont.regular6();
        String q = searchQuery.toLowerCase(Locale.ROOT).trim();

        for (Category cat : Category.values()) {
            float[] pos = panelPos.get(cat);
            float px = pos[0], py = pos[1];
            if (mouseX >= px && mouseX <= px + PANEL_W && mouseY >= py && mouseY < py + HEADER_H && button == 0) {
                draggingPanel = cat;
                dragOffsetX = (float) mouseX - px;
                dragOffsetY = (float) mouseY - py;
                return true;
            }

            if (mouseX < px || mouseX > px + PANEL_W || mouseY < py + HEADER_H || mouseY > py + PANEL_H) {
                continue;
            }

            float scroll = panelScroll.getOrDefault(cat, 0.0f);
            float curY = py + 28.0f - scroll;
            float mx = px + MOD_X_OFF;

            for (Module m : ModuleManager.getInstance().getByCategory(cat)) {
                if (!q.isEmpty() && !m.getName().toLowerCase(Locale.ROOT).contains(q)) continue;
                float cardH = getModuleCardHeight(m);

                if (mouseX >= mx && mouseX <= mx + MOD_W && mouseY >= curY && mouseY < curY + MOD_H) {
                    if (button == 2 || (button == 0 && isShiftPressed())) {
                        listeningModule = (listeningModule == m) ? null : m;
                        return true;
                    }
                    if (button == 0) m.toggle();
                    else if (button == 1 && !m.getSettings().isEmpty()) {
                        if (expanded.contains(m)) expanded.remove(m);
                        else expanded.add(m);
                    }
                    ConfigManager.save();
                    return true;
                }

                if (expanded.contains(m)) {
                    float sy = curY + MOD_H;
                    for (Setting<?> s : m.getSettings()) {
                        if (!s.isVisible()) continue;
                        float sh = getSettingHeight(s);
                        if (mouseX >= mx && mouseX <= mx + MOD_W && mouseY >= sy && mouseY < sy + sh) {
                            if (s instanceof BooleanSetting && button == 0) {
                                ((BooleanSetting) s).toggle();
                                ConfigManager.save();
                                return true;
                            } else if (s instanceof SliderSetting && button == 0) {
                                draggingSlider = (SliderSetting) s;
                                sliderX = mx + 5.0f;
                                sliderW = MOD_W - 10.0f;
                                updateSlider((float) mouseX);
                                return true;
                            } else if (s instanceof ModeSetting && button == 0) {
                                ModeSetting ms = (ModeSetting) s;
                                float chipX = mx + 4.0f;
                                float chipY = sy + 13.0f;
                                boolean matchedChip = false;
                                for (String mode : ms.getModes()) {
                                    float chipW = NarysultanFont.width(smallFont, mode) + 8.0f;
                                    if (chipX + chipW > mx + MOD_W - 4.0f && chipX > mx + 4.0f) {
                                        chipX = mx + 4.0f;
                                        chipY += 12.5f;
                                    }
                                    if (mouseX >= chipX && mouseX <= chipX + chipW && mouseY >= chipY && mouseY <= chipY + 10.5f) {
                                        ms.setValue(mode);
                                        matchedChip = true;
                                        break;
                                    }
                                    chipX += chipW + 2.5f;
                                }
                                if (!matchedChip) ms.cycle();
                                ConfigManager.save();
                                return true;
                            } else if (s instanceof BindSetting && button == 0) {
                                listeningBind = (BindSetting) s;
                                return true;
                            }
                        }
                        sy += sh;
                    }
                }
                curY += cardH + MOD_GAP;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (draggingSlider != null) ConfigManager.save();
        draggingSlider = null;
        draggingPanel = null;
        draggingEditor = 0;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double rawMouseX, double rawMouseY, double horizontalAmount, double verticalAmount) {
        uiScale = computeUiScale();
        double mouseX = rawMouseX / uiScale;
        double mouseY = rawMouseY / uiScale;
        for (Category cat : Category.values()) {
            float[] pos = panelPos.get(cat);
            float px = pos[0], py = pos[1];
            if (mouseX >= px && mouseX <= px + PANEL_W && mouseY >= py && mouseY <= py + PANEL_H) {
                float cur = panelScroll.getOrDefault(cat, 0.0f);
                panelScroll.put(cat, Math.max(0.0f, cur - (float) verticalAmount * 24.0f));
                return true;
            }
        }
        return super.mouseScrolled(rawMouseX, rawMouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        int modifiers = input.modifiers();
        if (listeningModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                listeningModule.setKeyCode(-1);
            } else {
                listeningModule.setKeyCode(keyCode);
            }
            listeningModule = null;
            ConfigManager.save();
            return true;
        }
        if (listeningBind != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                listeningBind.setValue(-1);
            } else {
                listeningBind.setValue(keyCode);
            }
            listeningBind = null;
            ConfigManager.save();
            return true;
        }
        if (configNameFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !newConfigName.isEmpty()) {
                newConfigName = newConfigName.substring(0, newConfigName.length() - 1);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER) {
                if (!newConfigName.trim().isEmpty()) {
                    ConfigManager.saveNamed(newConfigName.trim());
                    newConfigName = "";
                }
                configNameFocused = false;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                configNameFocused = false;
                return true;
            }
        }
        if (keyCode == GLFW.GLFW_KEY_F && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
            searchFocused = true;
            return true;
        }
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_ESCAPE) {
                searchFocused = false;
                if (keyCode == GLFW.GLFW_KEY_ESCAPE && !searchQuery.isEmpty()) {
                    searchQuery = "";
                    return true;
                }
            }
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        char chr = (char) input.codepoint();
        if (configNameFocused && chr >= 32 && chr != 127 && newConfigName.length() < 18) {
            newConfigName += chr;
            return true;
        }
        if (searchFocused && chr >= 32 && chr != 127) {
            searchQuery += chr;
            return true;
        }
        return super.charTyped(input);
    }

    private void updateSlider(float mouseX) {
        double pct = Math.max(0.0, Math.min(1.0, (mouseX - sliderX) / (double) sliderW));
        double val = draggingSlider.getMin() + pct * (draggingSlider.getMax() - draggingSlider.getMin());
        draggingSlider.setValue(val);
    }

    private static String formatKey(int code) {
        if (code <= 0) return "NONE";
        String kName = GLFW.glfwGetKeyName(code, 0);
        if (kName != null) return kName.toUpperCase(Locale.ROOT);
        if (code == GLFW.GLFW_KEY_RIGHT_SHIFT) return "RSHIFT";
        if (code == GLFW.GLFW_KEY_LEFT_SHIFT) return "LSHIFT";
        if (code == GLFW.GLFW_KEY_RIGHT_CONTROL) return "RCTRL";
        if (code == GLFW.GLFW_KEY_LEFT_CONTROL) return "LCTRL";
        if (code == GLFW.GLFW_KEY_INSERT) return "INS";
        return "K" + code;
    }
}
