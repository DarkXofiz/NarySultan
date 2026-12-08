package narysultan.fabric.module.combat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.setting.BooleanSetting;

@ModuleInfo(name = "TriggerBot", category = Category.COMBAT)
public class TriggerBot extends Module {
    public final BooleanSetting attackOnlyWithWeapon = addSetting(new BooleanSetting("AttackOnlyWithWeapon", false));
    public final BooleanSetting resetSprint = addSetting(new BooleanSetting("ResetSprint", true));
    public final BooleanSetting attackCritsOnly = addSetting(new BooleanSetting("AttackCritsOnly", true));
    public final BooleanSetting onlyWhileSpaceHolding = addSetting(new BooleanSetting("OnlyWhileSpaceHolding", false).visibleIf(attackCritsOnly::isEnabled));
    public final BooleanSetting dontAttackWhileUsing = addSetting(new BooleanSetting("DontAttackWhileUsing", false));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.interactionManager == null || mc.crosshairTarget == null) return;
        if (mc.crosshairTarget.getType() != HitResult.Type.ENTITY) return;
        if (dontAttackWhileUsing.isEnabled() && mc.player.isUsingItem()) return;
        if (attackOnlyWithWeapon.isEnabled() && !(mc.player.getMainHandStack().isIn(ItemTags.SWORDS) || mc.player.getMainHandStack().isIn(ItemTags.AXES))) {
            return;
        }

        Entity target = ((EntityHitResult) mc.crosshairTarget).getEntity();
        if (!(target instanceof LivingEntity) || !target.isAlive()) return;
        AntiBot antiBot = ModuleManager.getInstance().get(AntiBot.class);
        if (antiBot != null && antiBot.isBot(target)) return;

        if (mc.player.getAttackCooldownProgress(0.5f) < 0.9f) return;
        if (attackCritsOnly.isEnabled()) {
            if (onlyWhileSpaceHolding.isEnabled() && !mc.options.jumpKey.isPressed()) return;
            if (mc.player.isOnGround() || mc.player.fallDistance <= 0.0f) return;
        }

        boolean wasSprinting = mc.player.isSprinting();
        if (resetSprint.isEnabled() && wasSprinting) {
            mc.player.setSprinting(false);
        }
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
    }
}
