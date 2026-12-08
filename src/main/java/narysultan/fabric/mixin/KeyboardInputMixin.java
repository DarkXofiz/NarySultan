package narysultan.fabric.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import narysultan.fabric.module.ModuleManager;
import narysultan.fabric.module.combat.Aura;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends Input {
    @Inject(method = "tick", at = @At("TAIL"))
    private void onTickTail(CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.player.isGliding()) return;
        Aura aura = ModuleManager.getInstance().get(Aura.class);
        if (aura == null || !aura.isSilentMoveFixActive()) return;

        float forward = this.movementVector.y;
        float strafe = this.movementVector.x;
        if (forward == 0.0f && strafe == 0.0f) return;

        float desiredYaw = computeMoveYaw(mc.player.getYaw(), forward, strafe);
        float serverYaw = aura.getServerYaw();

        float bestForward = 0.0f;
        float bestStrafe = 0.0f;
        float bestDiff = Float.MAX_VALUE;

        for (float f = -1.0f; f <= 1.0f; f += 1.0f) {
            for (float s = -1.0f; s <= 1.0f; s += 1.0f) {
                if (f == 0.0f && s == 0.0f) continue;
                float candidateYaw = computeMoveYaw(serverYaw, f, s);
                float diff = Math.abs(MathHelper.wrapDegrees(desiredYaw - candidateYaw));
                if (diff < bestDiff) {
                    bestDiff = diff;
                    bestForward = f;
                    bestStrafe = s;
                }
            }
        }

        this.movementVector = new Vec2f(bestStrafe, bestForward).normalize();
        this.playerInput = new PlayerInput(
                bestForward > 0.0f,
                bestForward < 0.0f,
                bestStrafe > 0.0f,
                bestStrafe < 0.0f,
                this.playerInput.jump(),
                this.playerInput.sneak(),
                this.playerInput.sprint()
        );
    }

    private static float computeMoveYaw(float baseYaw, float forward, float strafe) {
        if (forward == 0.0f && strafe == 0.0f) return baseYaw;
        float offsetDeg = MathHelper.wrapDegrees((float) Math.toDegrees(Math.atan2(-strafe, forward)));
        return baseYaw + offsetDeg;
    }
}
