package narysultan.fabric.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import narysultan.fabric.event.EventBus;
import narysultan.fabric.event.impl.MotionEvent;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.module.movement.NoSlow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {
    @Unique private float savedYaw;
    @Unique private float savedPitch;
    @Unique private double savedX, savedY, savedZ;
    @Unique private boolean savedOnGround;

    @Redirect(method = "applyMovementSpeedFactors", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"))
    private boolean redirectIsUsingItem(ClientPlayerEntity player) {
        NoSlow noSlow = ModuleManager.getInstance().get(NoSlow.class);
        if (noSlow != null && noSlow.isEnabled()) {
            return false;
        }
        return player.isUsingItem();
    }

    @Inject(method = "sendMovementPackets", at = @At("HEAD"), cancellable = true)
    private void onSendMovementPre(CallbackInfo ci) {
        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
        savedX = self.getX();
        savedY = self.getY();
        savedZ = self.getZ();
        savedYaw = self.getYaw();
        savedPitch = self.getPitch();
        savedOnGround = self.isOnGround();

        MotionEvent event = new MotionEvent(savedX, savedY, savedZ, savedYaw, savedPitch, savedOnGround, MotionEvent.Phase.PRE);
        EventBus.post(event);
        if (event.isCancelled()) {
            ci.cancel();
            return;
        }
        self.setPos(event.getX(), event.getY(), event.getZ());
        self.setYaw(event.getYaw());
        self.setPitch(event.getPitch());
        self.setHeadYaw(event.getYaw());
        self.setBodyYaw(event.getYaw());
        self.setOnGround(event.isOnGround());
    }

    @Inject(method = "sendMovementPackets", at = @At("RETURN"))
    private void onSendMovementPost(CallbackInfo ci) {
        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
        self.setPos(savedX, savedY, savedZ);
        self.setYaw(savedYaw);
        self.setPitch(savedPitch);
        self.setOnGround(savedOnGround);

        EventBus.post(new MotionEvent(savedX, savedY, savedZ, savedYaw, savedPitch, savedOnGround, MotionEvent.Phase.POST));
    }
}
