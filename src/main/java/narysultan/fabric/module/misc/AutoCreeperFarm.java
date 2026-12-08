package narysultan.fabric.module.misc;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.util.Hand;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "AutoCreeperFarm", category = Category.MISC)
public class AutoCreeperFarm extends Module {
    public final SliderSetting range = register(new SliderSetting("Range", 3.8, 2.5, 5.0, 0.1));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.world == null || mc.player == null || mc.interactionManager == null) return;
        if (mc.player.getAttackCooldownProgress(0.5f) < 0.92f) return;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof CreeperEntity && e.isAlive() && mc.player.distanceTo(e) <= range.getValue()) {
                mc.interactionManager.attackEntity(mc.player, e);
                mc.player.swingHand(Hand.MAIN_HAND);
                break;
            }
        }
    }
}
