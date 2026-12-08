package narysultan.fabric.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import narysultan.fabric.event.EventBus;
import narysultan.fabric.event.impl.PushEvent;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.module.combat.Aura;
import narysultan.fabric.module.combat.HitBoxes;
import narysultan.fabric.module.visual.SeeInvisibles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @ModifyArg(
            method = "updateVelocity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;movementInputToVelocity(Lnet/minecraft/util/math/Vec3d;FF)Lnet/minecraft/util/math/Vec3d;"),
            index = 2
    )
    private float modifyUpdateVelocityYaw(float yaw) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if ((Object) this == mc.player && mc.player != null && !mc.player.isGliding()) {
            Aura aura = ModuleManager.getInstance().get(Aura.class);
            if (aura != null && aura.isSilentMoveFixActive()) {
                return aura.getServerYaw();
            }
        }
        return yaw;
    }

    @Inject(method = "pushAwayFrom", at = @At("HEAD"), cancellable = true)
    private void onPushAway(Entity entity, CallbackInfo ci) {
        if (EventBus.post(new PushEvent(PushEvent.Type.ENTITY)).isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "isPushedByFluids", at = @At("HEAD"), cancellable = true)
    private void onPushByFluids(CallbackInfoReturnable<Boolean> cir) {
        if (EventBus.post(new PushEvent(PushEvent.Type.WATER)).isCancelled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getTargetingMargin", at = @At("RETURN"), cancellable = true)
    private void onTargetingMargin(CallbackInfoReturnable<Float> cir) {
        HitBoxes hitBoxes = ModuleManager.getInstance().get(HitBoxes.class);
        if (hitBoxes != null && hitBoxes.isEnabled()) {
            cir.setReturnValue(cir.getReturnValue() + hitBoxes.size.getFloat());
        }
    }

    @Inject(method = "isInvisibleTo", at = @At("HEAD"), cancellable = true)
    private void onIsInvisibleTo(PlayerEntity player, CallbackInfoReturnable<Boolean> cir) {
        SeeInvisibles si = ModuleManager.getInstance().get(SeeInvisibles.class);
        if (si != null && si.isEnabled()) {
            cir.setReturnValue(false);
        }
    }
}
