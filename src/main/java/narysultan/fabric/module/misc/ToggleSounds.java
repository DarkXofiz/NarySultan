package narysultan.fabric.module.misc;

import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.ModeSetting;
import narysultan.fabric.setting.SliderSetting;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;

@ModuleInfo(name = "ToggleSounds", category = Category.MISC)
public class ToggleSounds extends Module {
    public final ModeSetting pack = addSetting(new ModeSetting("Pack", "Default", "Default", "Pack1", "Pack2", "Pack3", "Pack4"));
    public final SliderSetting volume = addSetting(new SliderSetting("Volume", 0.6, 0.1, 1.0, 0.05));

    public ToggleSounds() {
        setEnabled(true);
    }

    public void playToggle(boolean enabled) {
        if (!isEnabled()) return;
        String suffix = pack.is("Default") ? "" : pack.getValue().replace("Pack", "");
        String file = (enabled ? "enable" : "disable") + suffix + ".wav";
        String path = "assets/narysultan-client/sounds/" + file;
        float vol = volume.getFloat();

        Thread t = new Thread(() -> {
            try (InputStream is = ToggleSounds.class.getClassLoader().getResourceAsStream(path)) {
                if (is == null) return;
                try (AudioInputStream ais = AudioSystem.getAudioInputStream(new BufferedInputStream(is))) {
                    Clip clip = AudioSystem.getClip();
                    clip.open(ais);
                    if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                        float dB = (float) (Math.log(Math.max(0.01, vol)) / Math.log(10.0) * 20.0);
                        gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB)));
                    }
                    clip.addLineListener(ev -> {
                        if (ev.getType() == LineEvent.Type.STOP) clip.close();
                    });
                    clip.start();
                }
            } catch (Throwable ignored) {}
        }, "Narysultan-Sound");
        t.setDaemon(true);
        t.start();
    }
}
