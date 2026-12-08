package narysultan.fabric.module.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.Render2DEvent;
import narysultan.fabric.manager.FriendManager;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.SliderSetting;
import narysultan.fabric.ui.NarysultanDraw;

@ModuleInfo(name = "Arrows", category = Category.VISUAL)
public class Arrows extends Module {
    private static final Identifier ARROW_TEX = Identifier.of("narysultan-client", "icons/world_render/arrow.png");
    public final SliderSetting radius = addSetting(new SliderSetting("Radius", 42.0, 20.0, 100.0, 2.0));

    @EventTarget
    public void onRender2D(Render2DEvent event) {
        if (mc.player == null || mc.world == null) return;
        float cx = mc.getWindow().getScaledWidth() * 0.5f;
        float cy = mc.getWindow().getScaledHeight() * 0.5f;
        float rad = radius.getFloat();
        DrawContext ctx = event.getContext();

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof PlayerEntity) || e == mc.player || !e.isAlive()) continue;
            double dx = e.getX() - mc.player.getX();
            double dz = e.getZ() - mc.player.getZ();
            float angle = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(dz, dx)) - 90.0 - mc.player.getYaw());
            double aRad = Math.toRadians(angle);

            float ax = cx + (float) Math.sin(aRad) * rad;
            float ay = cy - (float) Math.cos(aRad) * rad;
            int col = FriendManager.getInstance().isFriend(e.getName().getString()) ? 0xFF55FF55 : 0xFFC685FF;

            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(ax, ay);
            ctx.getMatrices().rotate((float) Math.toRadians(angle));
            NarysultanDraw.drawTintedTexture(ctx, ARROW_TEX, -6.0f, -6.0f, 12.0f, 12.0f, col);
            ctx.getMatrices().popMatrix();
        }
    }
}
