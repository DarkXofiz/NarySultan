package narysultan.fabric.module.visual;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.ModeSetting;
import narysultan.fabric.setting.SliderSetting;

@ModuleInfo(name = "FullBright", category = Category.VISUAL)
public class FullBright extends Module {
    public final ModeSetting mode = addSetting(new ModeSetting("Mode", "Gamma", "Gamma", "Night vision"));
    public final SliderSetting brightness = addSetting(new SliderSetting("Brightness", 5.0, 1.0, 15.0, 0.1));

    @Override
    protected void onEnable() {
        applyFullBright();
    }

    @Override
    protected void onDisable() {
        if (mc.options != null) {
            mc.options.getGamma().setValue(1.0);
        }
        if (mc.player != null) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }

    @EventTarget
    public void onTick(TickEvent event) {
        applyFullBright();
    }

    private void applyFullBright() {
        if (mc.options != null) {
            // Never exceed 1.0 on mc.options.gamma in 1.16.5 (gamma > 1.0 causes LightmapTextureManager.easeOutQuart lerp to invert >1.0 light to negative/black!)
            mc.options.getGamma().setValue(1.0);
        }
        if (mc.player != null) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 520, 0, true, false, false));
        }
    }
}
