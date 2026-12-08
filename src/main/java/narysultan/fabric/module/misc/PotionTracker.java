package narysultan.fabric.module.misc;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@ModuleInfo(name = "PotionTracker", category = Category.MISC)
public class PotionTracker extends Module {
    private final Map<UUID, Set<String>> trackedEffects = new HashMap<>();

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.world == null || mc.player == null) return;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            Set<String> prev = trackedEffects.computeIfAbsent(p.getUuid(), k -> new HashSet<>());
            Set<String> current = new HashSet<>();
            for (StatusEffectInstance eff : p.getStatusEffects()) {
                String key = eff.getEffectType().value().getName().getString() + " " + (eff.getAmplifier() + 1);
                current.add(key);
                if (!prev.contains(key) && mc.inGameHud != null) {
                    int sec = eff.getDuration() / 20;
                    mc.inGameHud.getChatHud().addMessage(Text.literal(
                            "\u00a7b[PotionTracker]\u00a7r " + p.getName().getString() + " -> \u00a7e" + key + " (" + sec + "s)"));
                }
            }
            trackedEffects.put(p.getUuid(), current);
        }
    }
}
