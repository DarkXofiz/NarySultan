package narysultan.fabric.module.visual;

import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.AttackEvent;
import narysultan.fabric.event.impl.Render3DEvent;
import narysultan.fabric.event.impl.TickEvent;
import narysultan.fabric.module.Category;
import narysultan.fabric.module.Module;
import narysultan.fabric.module.ModuleInfo;
import narysultan.fabric.setting.ModeSetting;
import narysultan.fabric.setting.SliderSetting;
import narysultan.fabric.ui.Render3DUtil;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Ported from original Narysultan Particles using world_render textures (star.png, heart.png, snowflake.png, dollar.png, glow.png).
 */
@ModuleInfo(name = "Particles", category = Category.VISUAL)
public class Particles extends Module {
    private static final Identifier STAR_TEX = Identifier.of("narysultan-client", "icons/world_render/star.png");
    private static final Identifier HEART_TEX = Identifier.of("narysultan-client", "icons/world_render/heart.png");
    private static final Identifier SNOW_TEX = Identifier.of("narysultan-client", "icons/world_render/snowflake.png");
    private static final Identifier DOLLAR_TEX = Identifier.of("narysultan-client", "icons/world_render/dollar.png");

    public final ModeSetting icon = addSetting(new ModeSetting("Icon", "Star", "Star", "Heart", "Snowflake", "Dollar"));
    public final SliderSetting count = addSetting(new SliderSetting("Count", 10.0, 2.0, 25.0, 1.0));

    private static final class Dot {
        Vec3d pos;
        Vec3d vel;
        final long start = System.currentTimeMillis();
        Dot(Vec3d pos, Vec3d vel) { this.pos = pos; this.vel = vel; }
    }

    private final List<Dot> dots = new CopyOnWriteArrayList<>();

    @EventTarget
    public void onAttack(AttackEvent event) {
        if (event.getTarget() == null) return;
        Vec3d base = event.getTarget().getEntityPos().add(0.0, event.getTarget().getHeight() * 0.6, 0.0);
        for (int i = 0; i < count.getInt(); i++) {
            Vec3d v = new Vec3d((Math.random() - 0.5) * 0.16, Math.random() * 0.12 + 0.03, (Math.random() - 0.5) * 0.16);
            dots.add(new Dot(base, v));
        }
    }

    @EventTarget
    public void onTick(TickEvent event) {
        for (Dot d : dots) {
            d.pos = d.pos.add(d.vel);
            d.vel = new Vec3d(d.vel.x * 0.96, d.vel.y - 0.006, d.vel.z * 0.96);
        }
        long now = System.currentTimeMillis();
        dots.removeIf(d -> now - d.start > 1500L);
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (dots.isEmpty()) return;
        Identifier tex = STAR_TEX;
        if (icon.is("Heart")) tex = HEART_TEX;
        else if (icon.is("Snowflake")) tex = SNOW_TEX;
        else if (icon.is("Dollar")) tex = DOLLAR_TEX;

        long now = System.currentTimeMillis();
        for (Dot d : dots) {
            float life = 1.0f - Math.min(1.0f, (now - d.start) / 1500.0f);
            int alpha = (int) (255 * life);
            Render3DUtil.drawBillboardTexture(event.getMatrices(), tex, d.pos, 0.28f, 0.0f, (alpha << 24) | 0x00C685FF);
        }
    }
}
