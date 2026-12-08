package narysultan.fabric.module.movement;

import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;
import narysultan.fabric.util.MoveUtil;

@ModuleInfo(name = "FreeCamera", category = Category.MOVEMENT)
public class FreeCamera extends Module {
    public final SliderSetting speedXZ = addSetting(new SliderSetting("SpeedXZ", 1.0, 0.1, 3.0, 0.1));
    public final SliderSetting speedY = addSetting(new SliderSetting("SpeedY", 0.6, 0.1, 1.0, 0.1));

    private Vec3d savedPos;
    private float savedYaw, savedPitch;

    @Override
    protected void onEnable() {
        if (mc.player == null) { setEnabled(false); return; }
        savedPos = mc.player.getEntityPos();
        savedYaw = mc.player.getYaw();
        savedPitch = mc.player.getPitch();
        mc.player.noClip = true;
    }

    @Override
    protected void onDisable() {
        if (mc.player == null) return;
        mc.player.noClip = false;
        if (savedPos != null) {
            mc.player.setPos(savedPos.x, savedPos.y, savedPos.z);
            mc.player.setYaw(savedYaw);
            mc.player.setPitch(savedPitch);
            mc.player.setVelocity(0, 0, 0);
        }
    }

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        mc.player.noClip = true;
        double vy = 0.0;
        if (mc.options.jumpKey.isPressed()) vy += speedY.getValue();
        if (mc.options.sneakKey.isPressed()) vy -= speedY.getValue();
        mc.player.setVelocity(0.0, vy, 0.0);
        if (MoveUtil.isMoving()) {
            MoveUtil.setSpeed(speedXZ.getValue() * 0.5);
        }
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (event.isSend() && event.getPacket() instanceof PlayerMoveC2SPacket) {
            event.cancel();
        }
    }
}
