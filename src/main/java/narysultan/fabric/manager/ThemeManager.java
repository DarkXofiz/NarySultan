package narysultan.fabric.manager;

public final class ThemeManager {
    public enum Theme {
        NARYSULTAN("Narysultan", 0xFF7B61FF, 0xFF00D2FF),
        OCEAN("Ocean", 0xFF2563EB, 0xFF38BDF8),
        CRIMSON("Crimson", 0xFFDC2626, 0xFFF97316),
        EMERALD("Emerald", 0xFF10B981, 0xFF34D399),
        SUNSET("Sunset", 0xFFEC4899, 0xFFF59E0B);

        public final String name;
        public final int primary;
        public final int secondary;

        Theme(String name, int primary, int secondary) {
            this.name = name;
            this.primary = primary;
            this.secondary = secondary;
        }
    }

    private static Theme current = Theme.NARYSULTAN;

    private ThemeManager() {}

    public static Theme getCurrent() {
        return current;
    }

    public static void cycle() {
        Theme[] vals = Theme.values();
        current = vals[(current.ordinal() + 1) % vals.length];
    }

    public static int lerpColor(int c1, int c2, float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        int a1 = (c1 >>> 24) & 0xFF, r1 = (c1 >>> 16) & 0xFF, g1 = (c1 >>> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >>> 24) & 0xFF, r2 = (c2 >>> 16) & 0xFF, g2 = (c2 >>> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = (int) (a1 + (a2 - a1) * t);
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int withAlpha(int argb, int alpha) {
        return (argb & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }
}
