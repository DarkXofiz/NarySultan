package narysultan.fabric.module.misc;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "ExpCollect", category = Category.MISC)
public class ExpCollect extends Module {
    public final SliderSetting range = register(new SliderSetting("Range", 5.0, 2.0, 12.0, 0.5));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.world == null || mc.player == null) return;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof ExperienceOrbEntity && mc.player.distanceTo(e) <= range.getValue()) {
                Vec3d dir = e.getEntityPos().subtract(mc.player.getEntityPos()).normalize().multiply(0.15);
                mc.player.setVelocity(mc.player.getVelocity().add(dir.x, 0.0, dir.z));
                break;
            }
        }
    }
}
