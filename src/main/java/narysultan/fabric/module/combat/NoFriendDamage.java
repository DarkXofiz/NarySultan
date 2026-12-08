package narysultan.fabric.module.combat;

import net.minecraft.entity.player.PlayerEntity;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.AttackEvent;
import narysultan.fabric.manager.FriendManager;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;

@ModuleInfo(name = "NoFriendDamage", category = Category.COMBAT)
public class NoFriendDamage extends Module {
    @EventTarget
    public void onAttack(AttackEvent event) {
        if (event.getTarget() instanceof PlayerEntity) {
            PlayerEntity p = (PlayerEntity) event.getTarget();
            if (FriendManager.getInstance().isFriend(p.getGameProfile().name())) {
                event.cancel();
            }
        }
    }
}
