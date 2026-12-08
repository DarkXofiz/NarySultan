package narysultan.fabric.module.player;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "NoInteract", category = Category.PLAYER)
public class NoInteract extends Module {
    @EventTarget
    public void onPacket(PacketEvent event) {
        if (!event.isSend() || mc.world == null) return;
        if (event.getPacket() instanceof PlayerInteractBlockC2SPacket) {
            PlayerInteractBlockC2SPacket pkt = (PlayerInteractBlockC2SPacket) event.getPacket();
            Block b = mc.world.getBlockState(pkt.getBlockHitResult().getBlockPos()).getBlock();
            if (b == Blocks.CHEST || b == Blocks.TRAPPED_CHEST || b == Blocks.ENDER_CHEST || b == Blocks.FURNACE || b == Blocks.ANVIL || b == Blocks.CRAFTING_TABLE) {
                event.cancel();
            }
        }
    }
}
