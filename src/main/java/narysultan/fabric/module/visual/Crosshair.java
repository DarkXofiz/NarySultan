package narysultan.fabric.module.visual;

import net.minecraft.client.gui.DrawContext;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.Render2DEvent;
import narysultan.fabric.manager.ThemeManager;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.ui.NarysultanDraw;

@ModuleInfo(name = "Crosshair", category = Category.VISUAL)
public class Crosshair extends Module {
    @EventTarget
    public void onRender2D(Render2DEvent event) {
        if (mc.player == null || mc.getDebugHud().shouldShowDebugHud()) return;
        DrawContext m = event.getContext();
        int cx = mc.getWindow().getScaledWidth() / 2;
        int cy = mc.getWindow().getScaledHeight() / 2;
        int col = ThemeManager.getCurrent().primary;
        float cd = 1.0f - mc.player.getAttackCooldownProgress(0.0f);
        int gap = 3 + (int) (cd * 6);
        NarysultanDraw.roundedRect(m, cx - gap - 5, cy - 0.5f, 5, 1, 0.5f, col);
        NarysultanDraw.roundedRect(m, cx + gap, cy - 0.5f, 5, 1, 0.5f, col);
        NarysultanDraw.roundedRect(m, cx - 0.5f, cy - gap - 5, 1, 5, 0.5f, col);
        NarysultanDraw.roundedRect(m, cx - 0.5f, cy + gap, 1, 5, 0.5f, col);
    }
}
