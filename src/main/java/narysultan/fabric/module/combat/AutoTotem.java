package narysultan.fabric.module.combat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;
import narysultan.fabric.setting.SliderSetting;
import narysultan.fabric.util.InventoryUtil;

@ModuleInfo(name = "AutoTotem", category = Category.COMBAT)
public class AutoTotem extends Module {
    public final SliderSetting health = addSetting(new SliderSetting("Health", 6.0, 1.0, 20.0, 0.5));
    public final BooleanSetting checkCrystal = addSetting(new BooleanSetting("CrystalCheck", true));
    public final BooleanSetting checkFall = addSetting(new BooleanSetting("FallCheck", true));
    public final BooleanSetting checkElytra = addSetting(new BooleanSetting("ElytraCheck", true));

    private int swapBackSlot = -1;

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;

        boolean needTotem = mc.player.getHealth() + mc.player.getAbsorptionAmount() <= health.getFloat();
        if (!needTotem && checkFall.isEnabled() && mc.player.fallDistance > 5.0f) {
            needTotem = true;
        }
        if (!needTotem && checkElytra.isEnabled() && mc.player.isGliding()) {
            needTotem = true;
        }
        if (!needTotem && checkCrystal.isEnabled()) {
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof EndCrystalEntity && mc.player.squaredDistanceTo(e) <= 36.0) {
                    needTotem = true;
                    break;
                }
            }
        }

        ItemStack offhand = mc.player.getOffHandStack();
        if (needTotem) {
            if (offhand.getItem() != Items.TOTEM_OF_UNDYING) {
                int slot = InventoryUtil.findItemInInventory(Items.TOTEM_OF_UNDYING);
                if (slot != -1) {
                    if (swapBackSlot == -1 && !offhand.isEmpty()) {
                        swapBackSlot = slot;
                    }
                    InventoryUtil.moveToOffhand(slot);
                }
            }
        } else if (swapBackSlot != -1) {
            InventoryUtil.moveToOffhand(swapBackSlot);
            swapBackSlot = -1;
        }
    }
}
