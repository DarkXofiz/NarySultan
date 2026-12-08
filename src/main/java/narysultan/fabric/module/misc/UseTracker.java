package narysultan.fabric.module.misc;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@ModuleInfo(name = "UseTracker", category = Category.MISC)
public class UseTracker extends Module {
    private final Set<UUID> activeUsers = new HashSet<>();

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.world == null || mc.player == null) return;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            if (p.isUsingItem()) {
                if (activeUsers.add(p.getUuid())) {
                    ItemStack stack = p.getActiveItem();
                    if (!stack.isEmpty() && mc.inGameHud != null) {
                        mc.inGameHud.getChatHud().addMessage(Text.literal(
                                "\u00a7b[UseTracker]\u00a7r " + p.getName().getString() + " using \u00a7a" + stack.getName().getString()));
                    }
                }
            } else {
                activeUsers.remove(p.getUuid());
            }
        }
    }
}
