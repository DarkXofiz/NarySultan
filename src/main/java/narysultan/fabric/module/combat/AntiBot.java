package narysultan.fabric.module.combat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@ModuleInfo(name = "AntiBot", category = Category.COMBAT)
public class AntiBot extends Module {
    public final BooleanSetting disableBotInteraction = addSetting(new BooleanSetting("DisableBotInteraction", false));
    private final Set<UUID> bots = new HashSet<>();

    @Override
    protected void onDisable() {
        bots.clear();
    }

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.world == null || mc.getNetworkHandler() == null) return;
        bots.clear();
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            if (mc.getNetworkHandler().getPlayerListEntry(p.getUuid()) == null || p.getGameProfile().name().isEmpty()) {
                bots.add(p.getUuid());
            }
        }
    }

    public boolean isBot(Entity entity) {
        return isEnabled() && entity != null && bots.contains(entity.getUuid());
    }
}
