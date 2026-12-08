package narysultan.fabric.module.misc;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "ScoreboardHealth", category = Category.MISC)
public class ScoreboardHealth extends Module {
    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.world == null || mc.player == null) return;
        Scoreboard sb = mc.world.getScoreboard();
        ScoreboardObjective obj = sb.getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME);
        if (obj == null) return;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            String name = p.getName().getString();
            for (ScoreboardEntry entry : sb.getScoreboardEntries(obj)) {
                if (entry.owner().equalsIgnoreCase(name)) {
                    int val = entry.value();
                    if (val > 0 && val <= 40) {
                        p.setHealth((float) val);
                    }
                    break;
                }
            }
        }
    }
}
