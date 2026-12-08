package narysultan.fabric.module.player;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "AutoArmor", category = Category.PLAYER)
public class AutoArmor extends Module {
    public final SliderSetting delay = addSetting(new SliderSetting("Delay", 2.0, 0.0, 10.0, 1.0));
    private int timer;

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.interactionManager == null || mc.currentScreen != null) return;
        if (timer++ < delay.getInt()) return;
        timer = 0;

        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int[] armorContainerSlots = {5, 6, 7, 8};

        for (int s = 0; s < 4; s++) {
            EquipmentSlot eq = slots[s];
            int bestSlot = -1;
            int bestScore = getScore(mc.player.getEquippedStack(eq), eq);
            for (int i = 0; i < 36; i++) {
                ItemStack st = mc.player.getInventory().getStack(i);
                EquippableComponent eqComp = st.get(DataComponentTypes.EQUIPPABLE);
                if (eqComp != null && eqComp.slot() == eq && !st.contains(DataComponentTypes.GLIDER)) {
                    int sc = getScore(st, eq);
                    if (sc > bestScore) {
                        bestScore = sc;
                        bestSlot = i;
                    }
                }
            }
            if (bestSlot != -1) {
                int cSlot = bestSlot < 9 ? bestSlot + 36 : bestSlot;
                int syncId = mc.player.currentScreenHandler.syncId;
                mc.interactionManager.clickSlot(syncId, cSlot, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(syncId, armorContainerSlots[s], 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(syncId, cSlot, 0, SlotActionType.PICKUP, mc.player);
                return;
            }
        }
    }

    private int getScore(ItemStack stack, EquipmentSlot slot) {
        if (stack.isEmpty()) return -1;
        EquippableComponent eqComp = stack.get(DataComponentTypes.EQUIPPABLE);
        if (eqComp == null || eqComp.slot() != slot) return -1;
        AttributeModifiersComponent attrs = stack.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
        double armor = attrs.applyOperations(EntityAttributes.ARMOR, 0.0, slot);
        int enchCount = stack.getEnchantments().getSize();
        return (int) Math.round(armor * 10.0) + enchCount * 2;
    }
}
