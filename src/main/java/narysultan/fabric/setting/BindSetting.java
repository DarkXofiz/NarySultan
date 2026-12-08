package narysultan.fabric.setting;

public class BindSetting extends Setting<Integer> {
    public BindSetting(String name, int keyCode) {
        super(name, keyCode);
    }

    public int getKeyCode() {
        return value != null ? value : -1;
    }
}
