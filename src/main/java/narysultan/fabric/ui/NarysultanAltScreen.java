package narysultan.fabric.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.session.Session;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import narysultan.fabric.mixin.MinecraftClientAccessor;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class NarysultanAltScreen extends Screen {
    private static final Identifier BG_TEX = Identifier.of("narysultan-client", "icons/mainmenu/background.png");
    private static final Identifier ALT_HEAD_TEX = Identifier.of("narysultan-client", "icons/mainmenu/alt.png");
    private static final Identifier COPY_TEX = Identifier.of("narysultan-client", "icons/alts/copy.png");
    private static final Identifier CLOSE_TEX = Identifier.of("narysultan-client", "icons/alts/close.png");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public static final class AltEntry {
        public final String username;
        public final String createdAt;
        public AltEntry(String username, String createdAt) {
            this.username = username;
            this.createdAt = createdAt;
        }
    }

    private final Screen parent;
    private final List<AltEntry> alts = new ArrayList<>();
    private final Random random = new Random();

    private float scroll = 0.0f;
    private String searchQuery = "";
    private boolean searchFocused = false;

    private boolean addModalOpen = false;
    private String modalNickname = "";

    public NarysultanAltScreen(Screen parent) {
        super(Text.literal("Accounts"));
        this.parent = parent;
        loadAlts();
    }

    @Override
    protected void init() {
        if (this.client != null) {
            String cur = this.client.getSession().getUsername();
            if (alts.isEmpty() && cur != null && !cur.isEmpty()) {
                alts.add(new AltEntry(cur, LocalDateTime.now().format(DATE_FMT)));
                saveAlts();
            }
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (this.client == null) return;

        float f7 = 540.0f;
        float aspect = (float) this.width / Math.max(1.0f, (float) this.height);
        float f6 = f7 * aspect;
        float cx = f6 * 0.5f;
        float cy = f7 * 0.5f;
        float scaleToGui = (float) this.height / f7;
        float mx = mouseX / scaleToGui;
        float my = mouseY / scaleToGui;

        float fbScale = (float) this.client.getWindow().getFramebufferHeight() / f7;
        NarysultanShader.setScaleOverride(fbScale);

        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale(scaleToGui, scaleToGui);

        NarysultanDraw.drawTintedTexture(ctx, BG_TEX, 0.0f, 0.0f, f6, f7, 0xFFFFFFFF);
        ctx.fill(0, 0, (int) Math.ceil(f6), (int) Math.ceil(f7), 0xC80B0B0B);

        float boxW = 380.0f;
        float boxH = 232.0f;
        float boxX = cx - boxW * 0.5f;
        float boxY = cy - boxH * 0.5f + 4.0f;

        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(cx, boxY - 40.0f);
        ctx.getMatrices().scale(1.5f, 1.5f);
        NarysultanFont.drawCentered(ctx, NarysultanFont.medium(), "Accounts", 0.0f, 0.0f, 0xFFDEDEDE);
        ctx.getMatrices().popMatrix();

        String current = this.client.getSession() != null ? this.client.getSession().getUsername() : "Narysultan";
        String subText = "Click any to log in (Current: \u00a7f" + current + "\u00a77)";
        NarysultanFont.drawCentered(ctx, NarysultanFont.medium(), subText, cx, boxY - 21.0f, 0xFF777777);

        float searchW = 110.0f, searchH = 16.0f;
        float searchX = boxX + boxW - searchW;
        float searchY = boxY - 20.0f;
        NarysultanDraw.roundedGradient4(ctx, searchX, searchY, searchW, searchH, 4.5f, 0xFF090909, 0xFF141414, 0xFF161616, 0xFF232323);
        String sDisp = searchQuery.isEmpty() && !searchFocused
                ? "Search"
                : searchQuery + (searchFocused && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "");
        NarysultanFont.draw(ctx, NarysultanFont.regular7(), sDisp, searchX + 6.0f, searchY + 4.5f,
                searchQuery.isEmpty() && !searchFocused ? 0xFF666666 : 0xFFDEDEDE);

        NarysultanDraw.roundedGradient4(ctx, boxX, boxY, boxW, boxH, 10.0f, 0xFF090909, 0xFF151515, 0xFF151515, 0xFF232323);

        String q = searchQuery.toLowerCase(Locale.ROOT).trim();
        List<AltEntry> filtered = new ArrayList<>();
        for (AltEntry a : alts) {
            if (q.isEmpty() || a.username.toLowerCase(Locale.ROOT).contains(q)) {
                filtered.add(a);
            }
        }

        float cardW = 175.0f;
        float cardH = 58.0f;
        float pad = 10.0f;
        int rows = (filtered.size() + 1) / 2;
        float contentH = rows * (cardH + pad);
        float maxScroll = Math.max(0.0f, contentH - (boxH - 20.0f));
        scroll = MathHelper.clamp(scroll, 0.0f, maxScroll);

        NarysultanDraw.scissorStart(ctx, boxX + 4.0, boxY + 6.0, boxW - 8.0, boxH - 12.0);
        for (int i = 0; i < filtered.size(); i++) {
            AltEntry entry = filtered.get(i);
            int col = i % 2;
            int row = i / 2;
            float cardX = boxX + pad + col * (cardW + pad);
            float cardY = boxY + pad + row * (cardH + pad) - scroll;
            if (cardY + cardH < boxY || cardY > boxY + boxH) continue;

            boolean isCurrent = entry.username.equalsIgnoreCase(current);
            boolean hovCard = !addModalOpen && mx >= cardX && mx <= cardX + cardW && my >= cardY && my <= cardY + cardH;

            NarysultanDraw.roundedRect(ctx, cardX, cardY, cardW, cardH, 6.5f, hovCard ? 0xFF1F1F1F : 0xFF161616);
            NarysultanDraw.drawTextureRegion(ctx, ALT_HEAD_TEX, (int) (cardX + 5.0f), (int) (cardY + 5.0f), 48, 48, 0f, 0f, 48, 48, 48, 48);

            float badgeX = cardX + cardW - 46.0f;
            float badgeY = cardY;
            NarysultanDraw.roundedRect(ctx, badgeX, badgeY, 46.0f, 18.0f, 6.0f, 0xFF258AE2);
            NarysultanDraw.drawTintedTexture(ctx, COPY_TEX, badgeX + 9.0f, badgeY + 4.0f, 10.0f, 10.0f, 0xFFFFFFFF);
            NarysultanDraw.roundedRect(ctx, badgeX + 23.0f, badgeY + 3.5f, 0.5f, 11.0f, 0.0f, 0x55FFFFFF);
            NarysultanDraw.drawTintedTexture(ctx, CLOSE_TEX, badgeX + 28.0f, badgeY + 4.5f, 9.0f, 9.0f, 0xFFFFFFFF);

            int nameColor = isCurrent ? 0xFF00E5FF : 0xFFDEDEDE;
            NarysultanFont.draw(ctx, NarysultanFont.semibold(), entry.username, cardX + 58.0f, cardY + 8.0f, nameColor);
            NarysultanFont.draw(ctx, NarysultanFont.regular7(), "Creation date", cardX + 58.0f, cardY + 27.0f, 0xFF555555);
            NarysultanFont.draw(ctx, NarysultanFont.regular7(), entry.createdAt, cardX + 58.0f, cardY + 38.0f, 0xFF888888);
        }
        NarysultanDraw.scissorEnd(ctx);

        String[] btns = {"Add", "Clear", "Random", "Close"};
        float btnW = 89.0f;
        float btnH = 24.0f;
        float btnGap = 8.0f;
        float btnY = boxY + boxH + 10.0f;
        for (int i = 0; i < btns.length; i++) {
            float bx = boxX + i * (btnW + btnGap);
            boolean hov = !addModalOpen && mx >= bx && mx <= bx + btnW && my >= btnY && my <= btnY + btnH;
            NarysultanDraw.roundedGradient4(ctx, bx, btnY, btnW, btnH, 5.0f, 0xFF080808, 0xFF141414, 0xFF161616, hov ? 0xFF2E2E2E : 0xFF232323);
            NarysultanFont.drawCentered(ctx, NarysultanFont.medium(), btns[i], bx + btnW * 0.5f, btnY + 7.5f, hov ? 0xFFDEDEDE : 0x80DEDEDE);
        }

        if (addModalOpen) {
            ctx.fill(0, 0, (int) Math.ceil(f6), (int) Math.ceil(f7), 0xAA050505);
            float mw = 190.0f, mh = 96.0f;
            float modX = cx - mw * 0.5f;
            float modY = cy - mh * 0.5f;
            NarysultanDraw.roundedGradient4(ctx, modX, modY, mw, mh, 8.0f, 0xFF090909, 0xFF151515, 0xFF151515, 0xFF232323);
            NarysultanFont.drawCentered(ctx, NarysultanFont.medium(), "Enter desired nickname", cx, modY + 12.0f, 0xFFDEDEDE);

            NarysultanDraw.roundedRect(ctx, modX + 14.0f, modY + 34.0f, mw - 28.0f, 20.0f, 4.5f, 0xFF141414);
            String nDisp = modalNickname.isEmpty()
                    ? "Nickname"
                    : modalNickname + ((System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "");
            NarysultanFont.draw(ctx, NarysultanFont.medium75(), nDisp, modX + 20.0f, modY + 40.5f,
                    modalNickname.isEmpty() ? 0xFF666666 : 0xFFDEDEDE);

            float abW = (mw - 34.0f) * 0.5f;
            float okX = modX + 14.0f;
            float canX = okX + abW + 6.0f;
            float abY = modY + 64.0f;
            boolean hovOk = mx >= okX && mx <= okX + abW && my >= abY && my <= abY + 20.0f;
            boolean hovCan = mx >= canX && mx <= canX + abW && my >= abY && my <= abY + 20.0f;

            NarysultanDraw.roundedGradient4(ctx, okX, abY, abW, 20.0f, 4.5f, 0xFF080808, 0xFF141414, 0xFF161616, hovOk ? 0xFF2E2E2E : 0xFF232323);
            NarysultanFont.drawCentered(ctx, NarysultanFont.medium75(), "Ok", okX + abW * 0.5f, abY + 6.5f, hovOk ? 0xFFDEDEDE : 0x80DEDEDE);

            NarysultanDraw.roundedGradient4(ctx, canX, abY, abW, 20.0f, 4.5f, 0xFF080808, 0xFF141414, 0xFF161616, hovCan ? 0xFF2E2E2E : 0xFF232323);
            NarysultanFont.drawCentered(ctx, NarysultanFont.medium75(), "Cancel", canX + abW * 0.5f, abY + 6.5f, hovCan ? 0xFFDEDEDE : 0x80DEDEDE);
        }

        ctx.getMatrices().popMatrix();
        NarysultanShader.clearScaleOverride();
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0 || this.client == null) return super.mouseClicked(click, doubled);

        float f7 = 540.0f;
        float aspect = (float) this.width / Math.max(1.0f, (float) this.height);
        float f6 = f7 * aspect;
        float cx = f6 * 0.5f;
        float cy = f7 * 0.5f;
        float scaleToGui = (float) this.height / f7;
        float mx = (float) click.x() / scaleToGui;
        float my = (float) click.y() / scaleToGui;

        if (addModalOpen) {
            float mw = 190.0f, mh = 96.0f;
            float modX = cx - mw * 0.5f;
            float modY = cy - mh * 0.5f;
            float abW = (mw - 34.0f) * 0.5f;
            float okX = modX + 14.0f;
            float canX = okX + abW + 6.0f;
            float abY = modY + 64.0f;

            if (mx >= okX && mx <= okX + abW && my >= abY && my <= abY + 20.0f) {
                commitAddModal();
                return true;
            }
            if (mx >= canX && mx <= canX + abW && my >= abY && my <= abY + 20.0f) {
                addModalOpen = false;
                modalNickname = "";
                return true;
            }
            return true;
        }

        float boxW = 380.0f;
        float boxH = 232.0f;
        float boxX = cx - boxW * 0.5f;
        float boxY = cy - boxH * 0.5f + 4.0f;

        float searchW = 110.0f, searchH = 16.0f;
        float searchX = boxX + boxW - searchW;
        float searchY = boxY - 20.0f;
        if (mx >= searchX && mx <= searchX + searchW && my >= searchY && my <= searchY + searchH) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;

        float btnW = 89.0f;
        float btnH = 24.0f;
        float btnGap = 8.0f;
        float btnY = boxY + boxH + 10.0f;
        for (int i = 0; i < 4; i++) {
            float bx = boxX + i * (btnW + btnGap);
            if (mx >= bx && mx <= bx + btnW && my >= btnY && my <= btnY + btnH) {
                switch (i) {
                    case 0: addModalOpen = true; modalNickname = ""; return true;
                    case 1: alts.clear(); saveAlts(); return true;
                    case 2: addAltAndLogin("Narysultan_" + (1000 + random.nextInt(9000))); return true;
                    case 3: close(); return true;
                }
            }
        }

        if (mx >= boxX && mx <= boxX + boxW && my >= boxY && my <= boxY + boxH) {
            String q = searchQuery.toLowerCase(Locale.ROOT).trim();
            List<AltEntry> filtered = new ArrayList<>();
            for (AltEntry a : alts) {
                if (q.isEmpty() || a.username.toLowerCase(Locale.ROOT).contains(q)) {
                    filtered.add(a);
                }
            }
            float cardW = 175.0f;
            float cardH = 58.0f;
            float pad = 10.0f;
            for (int i = 0; i < filtered.size(); i++) {
                AltEntry entry = filtered.get(i);
                int col = i % 2;
                int row = i / 2;
                float cardX = boxX + pad + col * (cardW + pad);
                float cardY = boxY + pad + row * (cardH + pad) - scroll;
                if (mx >= cardX && mx <= cardX + cardW && my >= cardY && my <= cardY + cardH) {
                    float badgeX = cardX + cardW - 46.0f;
                    float badgeY = cardY;
                    if (mx >= badgeX && mx < badgeX + 23.0f && my >= badgeY && my <= badgeY + 18.0f) {
                        this.client.keyboard.setClipboard(entry.username);
                        return true;
                    }
                    if (mx >= badgeX + 23.0f && mx <= badgeX + 46.0f && my >= badgeY && my <= badgeY + 18.0f) {
                        alts.remove(entry);
                        saveAlts();
                        return true;
                    }
                    applySession(entry.username);
                    return true;
                }
            }
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!addModalOpen) {
            scroll = Math.max(0.0f, scroll - (float) verticalAmount * 24.0f);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        if (addModalOpen) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) { addModalOpen = false; modalNickname = ""; return true; }
            if (keyCode == GLFW.GLFW_KEY_ENTER) { commitAddModal(); return true; }
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !modalNickname.isEmpty()) {
                modalNickname = modalNickname.substring(0, modalNickname.length() - 1);
                return true;
            }
            return true;
        }
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_ESCAPE) {
                searchFocused = false;
                return true;
            }
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        char chr = (char) input.codepoint();
        if (addModalOpen) {
            if (chr >= 33 && chr != 127 && modalNickname.length() < 16) modalNickname += chr;
            return true;
        }
        if (searchFocused && chr >= 32 && chr != 127) {
            searchQuery += chr;
            return true;
        }
        return super.charTyped(input);
    }

    private void commitAddModal() {
        String nick = modalNickname.trim();
        if (!nick.isEmpty()) addAltAndLogin(nick);
        addModalOpen = false;
        modalNickname = "";
    }

    private void addAltAndLogin(String nick) {
        boolean exists = false;
        for (AltEntry e : alts) {
            if (e.username.equalsIgnoreCase(nick)) { exists = true; break; }
        }
        if (!exists) {
            alts.add(0, new AltEntry(nick, LocalDateTime.now().format(DATE_FMT)));
            saveAlts();
        }
        applySession(nick);
    }

    private void applySession(String username) {
        if (username.isEmpty() || this.client == null) return;
        UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes(StandardCharsets.UTF_8));
        ((MinecraftClientAccessor) this.client).setSession(new Session(username, uuid, "0", Optional.empty(), Optional.empty()));
        this.client.getWindow().setTitle("Narysultan client (" + username + ")");
    }

    private Path getAltsPath() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("narysultan_alts.txt");
    }

    private void loadAlts() {
        try {
            Path p = getAltsPath();
            if (Files.exists(p)) {
                String fallbackDate = LocalDateTime.now().format(DATE_FMT);
                for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty()) continue;
                    String[] parts = trimmed.split("\\|", 2);
                    String name = parts[0].trim();
                    String date = parts.length > 1 ? parts[1].trim() : fallbackDate;
                    if (!name.isEmpty()) alts.add(new AltEntry(name, date));
                }
            }
        } catch (IOException ignored) {}
    }

    private void saveAlts() {
        try {
            List<String> lines = new ArrayList<>();
            for (AltEntry e : alts) lines.add(e.username + "|" + e.createdAt);
            Files.write(getAltsPath(), lines, StandardCharsets.UTF_8);
        } catch (IOException ignored) {}
    }
}
