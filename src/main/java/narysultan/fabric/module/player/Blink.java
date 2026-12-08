package narysultan.fabric.module.player;

import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@ModuleInfo(name = "Blink", category = Category.PLAYER)
public class Blink extends Module {
    private final Queue<Packet<?>> queue = new ConcurrentLinkedQueue<>();

    @Override
    protected void onDisable() {
        if (mc.getNetworkHandler() != null) {
            while (!queue.isEmpty()) {
                mc.getNetworkHandler().sendPacket(queue.poll());
            }
        } else {
            queue.clear();
        }
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (event.isSend() && event.getPacket() instanceof PlayerMoveC2SPacket) {
            queue.add(event.getPacket());
            event.cancel();
        }
    }
}
