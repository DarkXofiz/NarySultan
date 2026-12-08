package narysultan.fabric;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.io.InputStream;
import java.nio.file.Files;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/** Loads the MerySultan loading-screen images straight from the mod jar (the splash runs before resource reload ends). */
public final class NaryLogo {
    public static final Identifier ID = Identifier.of("narysultan-client", "splash_logo_dynamic");
    public static final Identifier BG_ID = Identifier.of("narysultan-client", "splash_bg_dynamic");

    /** Size of splash_bg.png; the progress bar position is expressed in these pixels. */
    public static final int BG_W = 1672;
    public static final int BG_H = 941;

    private static boolean ready;
    private static boolean failed;
    private static boolean bgReady;
    private static boolean bgFailed;

    private NaryLogo() {}

    public static boolean ensure() {
        if (ready) return true;
        if (failed) return false;
        if (load(ID, "assets/narysultan-client/textures/gui/splash_logo.png", "narysultan_splash_logo")) {
            ready = true;
        } else {
            failed = true;
        }
        return ready;
    }

    /** Full-screen MerySultan loading image (without the progress bar). */
    public static boolean ensureBackground() {
        if (bgReady) return true;
        if (bgFailed) return false;
        if (load(BG_ID, "assets/narysultan-client/textures/gui/splash_bg.png", "narysultan_splash_bg")) {
            bgReady = true;
        } else {
            bgFailed = true;
        }
        return bgReady;
    }

    private static boolean load(Identifier id, String assetPath, String name) {
        try {
            var path = FabricLoader.getInstance().getModContainer("narysultan").orElseThrow()
                    .findPath(assetPath).orElseThrow();
            try (InputStream in = Files.newInputStream(path)) {
                NativeImage image = NativeImage.read(in);
                NativeImageBackedTexture tex = new NativeImageBackedTexture(() -> name, image) {
                    @Override
                    public GpuSampler getSampler() {
                        return RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                    }
                };
                MinecraftClient.getInstance().getTextureManager().registerTexture(id, tex);
            }
            return true;
        } catch (Throwable t) {
            System.err.println("[MerySultan] could not load " + assetPath + ": " + t);
            return false;
        }
    }
}
