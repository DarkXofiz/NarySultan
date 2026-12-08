package narysultan.fabric.module.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.ui.NarysultanDraw;

import java.util.ArrayList;
import java.util.List;

@ModuleInfo(name = "ShulkerPreview", category = Category.VISUAL)
public class ShulkerPreview extends Module {
    public void renderPreview(DrawContext ctx, ItemStack stack, int mouseX, int mouseY) {
        if (stack == null || stack.isEmpty()) return;
        if (!(stack.getItem() instanceof BlockItem)) return;
        ContainerComponent container = stack.get(DataComponentTypes.CONTAINER);
        if (container == null) return;

        List<ItemStack> items = new ArrayList<>(27);
        container.stream().limit(27).forEach(items::add);
        if (items.isEmpty()) return;

        int x = mouseX + 8;
        int y = mouseY - 12;
        int w = 9 * 18 + 6;
        int h = 3 * 18 + 6;
        NarysultanDraw.roundedRectBorder(ctx, x, y, w, h, 4.0f, 0.5f, 0xCC130C19, 0x88673199);
        for (int i = 0; i < items.size(); i++) {
            ItemStack st = items.get(i);
            if (!st.isEmpty()) {
                int ix = x + 3 + (i % 9) * 18;
                int iy = y + 3 + (i / 9) * 18;
                ctx.drawItem(st, ix, iy);
                ctx.drawStackOverlay(mc.textRenderer, st, ix, iy);
            }
        }
    }
}
