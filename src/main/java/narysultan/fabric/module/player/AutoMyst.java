package narysultan.fabric.module.player;

import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "AutoMyst", category = Category.PLAYER, premium = true)
public class AutoMyst extends Module {
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.interactionManager == null) return;
        if (!(mc.currentScreen instanceof GenericContainerScreen)) return;
        String title = mc.currentScreen.getTitle().getString();
        if (title.contains("Мистический") || title.contains("Сундук") || title.contains("Сокровище") || title.contains("Myst")) {
            GenericContainerScreenHandler h = ((GenericContainerScreen) mc.currentScreen).getScreenHandler();
            for (int i = 0; i < h.getRows() * 9; i++) {
                if (!h.getSlot(i).getStack().isEmpty()) {
                    mc.interactionManager.clickSlot(h.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                    return;
                }
            }
        }
    }
}
