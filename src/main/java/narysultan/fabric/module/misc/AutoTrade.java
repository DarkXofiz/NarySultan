package narysultan.fabric.module.misc;

import net.minecraft.network.packet.c2s.play.SelectMerchantTradeC2SPacket;
import net.minecraft.screen.MerchantScreenHandler;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "AutoTrade", category = Category.MISC)
public class AutoTrade extends Module {
    public final SliderSetting tradeIndex = register(new SliderSetting("TradeIndex", 0, 0, 10, 1));

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        if (mc.player.currentScreenHandler instanceof MerchantScreenHandler) {
            MerchantScreenHandler handler = (MerchantScreenHandler) mc.player.currentScreenHandler;
            int idx = tradeIndex.getInt();
            if (idx >= 0 && idx < handler.getRecipes().size()) {
                handler.setRecipeIndex(idx);
                mc.getNetworkHandler().sendPacket(new SelectMerchantTradeC2SPacket(idx));
            }
        }
    }
}
