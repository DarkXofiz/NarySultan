package narysultan.fabric.module.combat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;
import narysultan.fabric.setting.SliderSetting;
import narysultan.fabric.util.InventoryUtil;

@ModuleInfo(name = "AutoExplosion", category = Category.COMBAT)
public class AutoExplosion extends Module {
    public final SliderSetting range = addSetting(new SliderSetting("Range", 4.5, 2.0, 6.0, 0.5));
    public final BooleanSetting keepCrystalInHand = addSetting(new BooleanSetting("KeepCrystalInHand", true));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        double maxDistSq = range.getValue() * range.getValue();

        for (Entity e : mc.world.getEntities()) {
            if (e instanceof EndCrystalEntity && e.isAlive() && mc.player.squaredDistanceTo(e) <= maxDistSq) {
                if (keepCrystalInHand.isEnabled() && mc.player.getMainHandStack().getItem() != Items.END_CRYSTAL) {
                    int slot = InventoryUtil.findItemInHotbar(Items.END_CRYSTAL);
                    if (slot != -1) mc.player.getInventory().setSelectedSlot(slot);
                }
                mc.interactionManager.attackEntity(mc.player, e);
                mc.player.swingHand(Hand.MAIN_HAND);
                break;
            }
        }
    }
}
