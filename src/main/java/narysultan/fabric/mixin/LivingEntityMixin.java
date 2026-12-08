package narysultan.fabric.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.module.combat.Aura;
import narysultan.fabric.module.movement.NoJumpDelay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Shadow private int jumpingCooldown;

    @Redirect(method = "jump", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;getYaw()F"))
    private float redirectJumpYaw(LivingEntity self) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (self == mc.player && mc.player != null && !mc.player.isGliding()) {
            Aura aura = ModuleManager.getInstance().get(Aura.class);
            if (aura != null && aura.isSilentMoveFixActive()) {
                return aura.getServerYaw();
            }
        }
        return self.getYaw();
    }

    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void onTickMovement(CallbackInfo ci) {
        NoJumpDelay njd = ModuleManager.getInstance().get(NoJumpDelay.class);
        if (njd != null && njd.isEnabled()) {
            this.jumpingCooldown = 0;
        }
    }

    @Inject(method = "tickMovement", at = @At("TAIL"))
    private void onTickMovementTail(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self == MinecraftClient.getInstance().player) {
            Aura aura = ModuleManager.getInstance().get(Aura.class);
            if (aura != null && aura.hasActiveRotation()) {
                self.setHeadYaw(aura.getServerYaw());
                self.setBodyYaw(aura.getServerYaw());
            }
        }
    }
}
