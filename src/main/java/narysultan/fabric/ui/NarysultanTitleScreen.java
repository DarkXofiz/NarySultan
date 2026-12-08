package narysultan.fabric.ui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.time.LocalDateTime;

/** MerySultan main menu. Laid out in a virtual 1672x941 space (same as the design image). */
public class NarysultanTitleScreen extends Screen {
    private static final String NS = "narysultan-client";
    private static final Identifier BG_TEX = Identifier.of(NS, "icons/mainmenu/menu_bg.png");

    private static final String[] LABELS = {
        "Tek Oyunculu", "\u00C7ok Oyunculu", "Hesaplar", "Ayarlar", "Oyundan \u00C7\u0131k"
    };
    private static final String[] ICON_NAMES = {"play", "multi", "account", "settings", "exit"};
    private static final Identifier[] ICONS = new Identifier[ICON_NAMES.length];
    private static final int[][] ICON_SIZES = {{32, 36}, {42, 34}, {34, 36}, {37, 38}, {37, 37}};

    static {
        for (int i = 0; i < ICON_NAMES.length; i++) {
            ICONS[i] = Identifier.of(NS, "icons/mainmenu/btn_" + ICON_NAMES[i] + ".png");
        }
    }

    // design-image geometry (virtual pixels)
    private static final float VH = 941.0f;
    private static final float DESIGN_W = 1672.0f;
    private static final float BTN_W = 444.0f;
    private static final float BTN_H = 58.0f;
    private static final float BTN_STEP = 68.5f;
    private static final float BTN_Y0 = 358.0f;

    private long openTimeMs;

    public NarysultanTitleScreen() {
        super(Text.literal("MerySultan"));
    }

    @Override
    protected void init() {
        this.openTimeMs = System.currentTimeMillis();
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    private float scale() {
        return this.height / VH;
    }

    private float virtualWidth() {
        return this.width / scale();
    }

    private float btnX() {
        return Math.max(40.0f, virtualWidth() * (192.0f / DESIGN_W));
    }

    private float btnY(int i) {
        return BTN_Y0 + BTN_STEP * i;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (this.client == null) return;

        float s = scale();
        float vw = virtualWidth();
        float mx = mouseX / s;
        float my = mouseY / s;
        float fade = MathHelper.clamp((System.currentTimeMillis() - this.openTimeMs) / 350.0f, 0.0f, 1.0f);
        int a = Math.round(255.0f * fade) & 0xFF;

        NarysultanShader.setScaleOverride((float) this.client.getWindow().getFramebufferHeight() / VH);

        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale(s, s);

        // background: cover the window, with a gentle mouse parallax
        float cover = Math.max(vw / DESIGN_W, 1.0f) * 1.03f;
        float bw = DESIGN_W * cover;
        float bh = VH * cover;
        float px = (mx / vw - 0.5f) * -14.0f;
        float py = (my / VH - 0.5f) * -14.0f;
        NarysultanDraw.drawTintedTexture(ctx, BG_TEX, (vw - bw) / 2.0f + px, (VH - bh) / 2.0f + py, bw, bh, 0xFFFFFFFF);

        float bx = btnX();

        // title: "Mery" white + "Sultan" blue, vanilla pixel font
        float ts = 5.0f;
        String t1 = "Mery";
        String t2 = "Sultan";
        int w1 = this.textRenderer.getWidth(t1);
        int w2 = this.textRenderer.getWidth(t2);
        float titleX = bx + 38.0f;
        float titleY = 262.0f;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(titleX, titleY);
        ctx.getMatrices().scale(ts, ts);
        ctx.drawText(this.textRenderer, t1, 0, 0, (a << 24) | 0xE6E6EE, false);
        ctx.drawText(this.textRenderer, t2, w1, 0, (a << 24) | 0x2255FF, false);
        ctx.getMatrices().popMatrix();

        // buttons
        float labelScale = 2.25f;
        for (int i = 0; i < LABELS.length; i++) {
            float y = btnY(i);
            boolean hovered = mx >= bx && mx <= bx + BTN_W && my >= y && my <= y + BTN_H;
            int fill = hovered ? 0xFF131A2E : 0xFF0C0E15;
            int border = hovered ? 0xFF3B58C8 : 0xFF1B2133;
            if (fade < 1.0f) {
                fill = (a << 24) | (fill & 0xFFFFFF);
                border = (a << 24) | (border & 0xFFFFFF);
            }
            NarysultanDraw.roundedRectBorder(ctx, bx, y, BTN_W, BTN_H, 5.0f, 2.0f, fill, border);

            int iw = ICON_SIZES[i][0];
            int ih = ICON_SIZES[i][1];
            int tint = hovered ? 0xFFFFFFFF : 0xFFD8DDF5;
            tint = (a << 24) | (tint & 0xFFFFFF);
            NarysultanDraw.drawTintedTexture(ctx, ICONS[i], bx + 48.0f - iw / 2.0f, y + (BTN_H - ih) / 2.0f, iw, ih, tint);

            int textColor = ((hovered ? 0xFF : 0xC8) * a / 255 << 24) | (hovered ? 0xFFFFFF : 0xA9B8F0);
            int tw = this.textRenderer.getWidth(LABELS[i]);
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(bx + BTN_W / 2.0f + 7.0f - tw * labelScale / 2.0f,
                    y + (BTN_H - 9.0f * labelScale) / 2.0f + 1.0f);
            ctx.getMatrices().scale(labelScale, labelScale);
            ctx.drawText(this.textRenderer, LABELS[i], 0, 0, textColor, false);
            ctx.getMatrices().popMatrix();
        }

        String copy = "Copyright \u00A9 MerySultan " + LocalDateTime.now().getYear();
        NarysultanFont.drawCentered(ctx, NarysultanFont.regular6(), copy, vw * 0.5f, VH - 11.0f, 0x64DEDEDE);

        ctx.getMatrices().popMatrix();
        NarysultanShader.clearScaleOverride();
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0 || this.client == null) return super.mouseClicked(click, doubled);
        float s = scale();
        float mx = (float) click.x() / s;
        float my = (float) click.y() / s;
        float bx = btnX();

        for (int i = 0; i < LABELS.length; i++) {
            float y = btnY(i);
            if (mx >= bx && mx <= bx + BTN_W && my >= y && my <= y + BTN_H) {
                switch (i) {
                    case 0: this.client.setScreen(new SelectWorldScreen(this)); return true;
                    case 1: this.client.setScreen(new MultiplayerScreen(this)); return true;
                    case 2: this.client.setScreen(new NarysultanAltScreen(this)); return true;
                    case 3: this.client.setScreen(new OptionsScreen(this, this.client.options)); return true;
                    case 4: this.client.scheduleStop(); return true;
                    default: break;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
