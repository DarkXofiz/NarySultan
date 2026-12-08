package narysultan.fabric.setting;

public class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, boolean defaultValue) {
        super(name, defaultValue);
    }

    public boolean isEnabled() {
        return Boolean.TRUE.equals(value);
    }

    public void toggle() {
        setValue(!isEnabled());
    }
}
