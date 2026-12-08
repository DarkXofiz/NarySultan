package narysultan.fabric.module.misc;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.BooleanSetting;

@ModuleInfo(name = "AuctionHelper", category = Category.MISC)
public class AuctionHelper extends Module {
    public final BooleanSetting highlightCheapest = register(new BooleanSetting("Cheapest", true));
    public final BooleanSetting highlightBestUnit = register(new BooleanSetting("BestPerItem", true));
}
