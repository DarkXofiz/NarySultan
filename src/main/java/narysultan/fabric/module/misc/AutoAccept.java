package narysultan.fabric.module.misc;

import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.PacketEvent;
import narysultan.fabric.manager.FriendManager;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;

@ModuleInfo(name = "AutoAccept", category = Category.MISC)
public class AutoAccept extends Module {
    public final BooleanSetting friendsOnly = addSetting(new BooleanSetting("FriendsOnly", true));

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (!event.isReceive() || mc.player == null) return;
        if (event.getPacket() instanceof GameMessageS2CPacket) {
            String msg = ((GameMessageS2CPacket) event.getPacket()).content().getString();
            String lower = msg.toLowerCase();
            if (lower.contains("телепортироваться") || lower.contains("tpa") || lower.contains("teleport")) {
                if (!friendsOnly.isEnabled() || FriendManager.getInstance().getFriends().stream().anyMatch(lower::contains)) {
                    if (mc.getNetworkHandler() != null) mc.getNetworkHandler().sendChatMessage("/tpaccept");
                }
            }
        }
    }
}
