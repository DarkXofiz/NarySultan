package fun.narysultan;

import java.io.InputStream;
import java.nio.file.Files;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

public final class NaryLogo {
    public static final Identifier ID = Identifier.of("narysultan", "splash_logo");
    private static boolean ready;
    private static boolean failed;

    private NaryLogo() {}

    /** Loads the logo straight from the mod jar (the resource manager is not ready during the splash screen). */
    public static boolean ensure() {
        if (ready) return true;
        if (failed) return false;
        try {
            var path = FabricLoader.getInstance().getModContainer("narysultan").orElseThrow()
                    .findPath("assets/narysultan/textures/gui/splash_logo.png").orElseThrow();
            try (InputStream in = Files.newInputStream(path)) {
                NativeImage image = NativeImage.read(in);
                MinecraftClient.getInstance().getTextureManager()
                        .registerTexture(ID, new NativeImageBackedTexture(image));
            }
            ready = true;
        } catch (Throwable t) {
            failed = true;
            System.err.println("[Narysultan] splash logo could not be loaded: " + t);
        }
        return ready;
    }
}
