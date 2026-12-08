package narysultan.fabric.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import narysultan.fabric.manager.ProxyManager;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NarysultanProxyScreen extends Screen {
    private static final Pattern CLIPBOARD_PATTERN = Pattern.compile("^(\\S+):(\\S+)@(\\S+):(\\d{2,5})$");
    private final Screen parent;

    private int centerX;
    private int[] rowY;
    private boolean isSocks4;

    private TextFieldWidget ipPortField;
    private TextFieldWidget userField;
    private TextFieldWidget passField;
    private CheckboxWidget enabledCheckbox;
    private String statusMsg = "";

    public NarysultanProxyScreen(Screen parent) {
        super(Text.literal("Proxy Server"));
        this.parent = parent;
    }

    private void computeRows(int count, int widgetW, int step) {
        this.centerX = this.width / 2 - widgetW / 2;
        this.rowY = new int[count];
        int bottom = (this.height + count * step) / 2;
        int top = bottom - count * step;
        for (int i = 0; i < count; i++) {
            this.rowY[i] = top + step * i;
        }
    }

    @Override
    protected void init() {
        if (this.client == null) return;

        int s = 160;
        computeRows(10, s, 26);
        this.isSocks4 = "Socks 4".equalsIgnoreCase(ProxyManager.getProxyType());

        this.addDrawableChild(ButtonWidget.builder(
                        Text.literal(this.isSocks4 ? "Socks 4" : "Socks 5"),
                        btn -> {
                            this.isSocks4 = !this.isSocks4;
                            btn.setMessage(Text.literal(this.isSocks4 ? "Socks 4" : "Socks 5"));
                        })
                .dimensions(this.centerX, this.rowY[1], s, 20)
                .build());

        this.ipPortField = new TextFieldWidget(this.textRenderer, this.centerX, this.rowY[2], s, 20, Text.literal(""));
        this.ipPortField.setMaxLength(1024);
        this.ipPortField.setText(ProxyManager.getIpPort());
        this.ipPortField.setFocused(true);
        this.addDrawableChild(this.ipPortField);

        this.userField = new TextFieldWidget(this.textRenderer, this.centerX, this.rowY[4], s, 20, Text.literal(""));
        this.userField.setMaxLength(255);
        this.userField.setText(ProxyManager.getUsername());
        this.addDrawableChild(this.userField);

        this.passField = new TextFieldWidget(this.textRenderer, this.centerX, this.rowY[5], s, 20, Text.literal(""));
        this.passField.setMaxLength(255);
        this.passField.setText(ProxyManager.getPassword());
        this.addDrawableChild(this.passField);

        this.enabledCheckbox = CheckboxWidget.builder(Text.literal("Proxy Enabled"), this.textRenderer)
                .pos(this.centerX, this.rowY[6])
                .checked(ProxyManager.isEnabled())
                .build();
        this.addDrawableChild(this.enabledCheckbox);

        int n3 = this.width / 2 - (s / 2 * 3) / 2;
        int btnW = s / 2 - 3;
        int btnStep = s / 2 + 3;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Apply"), btn -> {
            if (this.enabledCheckbox.isChecked() && !ProxyManager.isValidIpPort(this.ipPortField.getText())) {
                this.statusMsg = Formatting.RED + "Invalid IP:Port!";
                this.ipPortField.setFocused(true);
                return;
            }
            ProxyManager.setProxyType(this.isSocks4 ? "Socks 4" : "Socks 5");
            ProxyManager.setIpPort(this.ipPortField.getText());
            ProxyManager.setUsername(this.userField.getText());
            ProxyManager.setPassword(this.passField.getText());
            ProxyManager.setEnabled(this.enabledCheckbox.isChecked());
            ProxyManager.save();
            close();
        }).dimensions(n3, this.rowY[8], btnW, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Import"), btn -> {
            String clip = this.client.keyboard.getClipboard().trim();
            Matcher m = CLIPBOARD_PATTERN.matcher(clip);
            if (m.matches()) {
                this.userField.setText(m.group(1));
                this.passField.setText(m.group(2));
                this.ipPortField.setText(m.group(3) + ":" + m.group(4));
                this.statusMsg = "";
            } else if (ProxyManager.isValidIpPort(clip)) {
                this.ipPortField.setText(clip);
                this.statusMsg = "";
            } else {
                this.statusMsg = Formatting.RED + "Invalid clipboard (use user:pass@ip:port)";
            }
        }).dimensions(n3 + btnStep, this.rowY[8], btnW, 20)
                .tooltip(Tooltip.of(Text.literal("Format: user:pass@ip:port")))
                .build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), btn -> close())
                .dimensions(n3 + btnStep * 2, this.rowY[8], btnW, 20)
                .build());
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (this.passField != null) {
            this.passField.visible = !this.isSocks4;
        }
        super.render(ctx, mouseX, mouseY, delta);

        ctx.drawTextWithShadow(this.textRenderer, "Proxy Type:", this.width / 2 - 150, this.rowY[1] + 5, 0xFFA0A0A0);
        ctx.drawTextWithShadow(this.textRenderer, "IP:Port:", this.width / 2 - 150, this.rowY[2] + 5, 0xFFA0A0A0);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Authentication"), this.width / 2, this.rowY[3] + 8, 0xFFFFFFFF);

        if (this.isSocks4) {
            ctx.drawTextWithShadow(this.textRenderer, "User ID:", this.width / 2 - 150, this.rowY[4] + 5, 0xFFA0A0A0);
        } else {
            ctx.drawTextWithShadow(this.textRenderer, "Username:", this.width / 2 - 150, this.rowY[4] + 5, 0xFFA0A0A0);
            ctx.drawTextWithShadow(this.textRenderer, "Password:", this.width / 2 - 150, this.rowY[5] + 5, 0xFFA0A0A0);
        }

        if (!this.statusMsg.isEmpty()) {
            ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(this.statusMsg), this.width / 2, this.rowY[7] + 5, 0xFFA0A0A0);
        }
    }
}
