package narysultan.fabric.module;

import net.minecraft.client.MinecraftClient;
import narysultan.fabric.event.EventBus;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.KeyEvent;
import narysultan.fabric.manager.CommandManager;
import narysultan.fabric.module.combat.*;
import narysultan.fabric.module.misc.*;
import narysultan.fabric.module.movement.*;
import narysultan.fabric.module.player.*;
import narysultan.fabric.module.visual.*;
import org.lwjgl.glfw.GLFW;

import java.util.*;

public final class ModuleManager {
    private static final ModuleManager INSTANCE = new ModuleManager();
    private final List<Module> modules = new ArrayList<>();
    private final Map<Class<? extends Module>, Module> byClass = new HashMap<>();

    private ModuleManager() {}

    public static ModuleManager getInstance() {
        return INSTANCE;
    }

    public void init() {
        // Combat (14)
        register(new AimBot());
        register(new AntiBot());
        register(new Aura());
        register(new AutoExplosion());
        register(new AutoSwap());
        register(new AutoTotem());
        register(new HitBoxes());
        register(new NoFriendDamage());
        register(new NoSlotChange());
        register(new NoVelocity());
        register(new PacketCriticals());
        register(new TriggerBot());
        register(new WebTrap());
        register(new WTap());

        // Movement (23)
        register(new AirJump());
        register(new AirStuck());
        register(new AutoJump());
        register(new ElytraTarget());
        register(new Flight());
        register(new FreeCamera());
        register(new FTDisabler());
        register(new GuiMove());
        register(new HighJump());
        register(new MovementHelper());
        register(new NoFall());
        register(new NoJumpDelay());
        register(new NoPush());
        register(new NoSlow());
        register(new NoWeb());
        register(new Speed());
        register(new Sprint());
        register(new Strafe());
        register(new SuperFirework());
        register(new TargetStrafe());
        register(new narysultan.fabric.module.movement.Timer());
        register(new WallClimb());
        register(new WaterLeave());

        // Player (22)
        register(new AntiAFK());
        register(new AutoArmor());
        register(new AutoEat());
        register(new AutoEatGApple());
        register(new AutoFish());
        register(new AutoInvisible());
        register(new AutoJoin());
        register(new AutoMyst());
        register(new AutoPotion());
        register(new AutoRespawn());
        register(new AutoTool());
        register(new Blink());
        register(new ChestStealer());
        register(new ClickPearl());
        register(new FastBreak());
        register(new FastExp());
        register(new ItemRelease());
        register(new ItemScroller());
        register(new LockSlots());
        register(new NoEntityTrace());
        register(new NoInteract());
        register(new Nuker());

        // Visual (28 visible + 2 internal helpers)
        register(new Ambience());
        register(new Animations());
        register(new Arrows());
        register(new AspectRatio());
        register(new BlockESP());
        register(new Capes());
        register(new ChinaHat());
        register(new Crosshair());
        register(new EntityESP());
        register(new ExtendedTab());
        register(new FireworkESP());
        register(new FullBright());
        register(new Hands());
        Interface hud = new Interface();
        register(hud);
        register(new ItemPhysics());
        register(new JumpCircles());
        register(new Particles());
        register(new Prediction());
        register(new Removals());
        register(new SeeInvisibles());
        register(new ShulkerPreview());
        register(new SpawnerScanner());
        register(new SwordAnimations());
        register(new Tags());
        register(new TargetESP());
        register(new ThirdPerson());
        register(new Tracers());
        register(new Trails());
        register(new Trajectory());
        register(new ViewModel());

        // Misc (35 visible + 1 hidden ClickGui keybind)
        register(new AirPlace());
        register(new AuctionHelper());
        register(new AutoAccept());
        register(new AutoAuth());
        register(new AutoClanUpgrade());
        register(new AutoCreeperFarm());
        register(new AutoFarm());
        register(new AutoLeave());
        register(new AutoTrade());
        register(new ChatHelper());
        register(new ClickFriend());
        register(new ClickGui());
        register(new DiscordActivity());
        register(new ElytraHelper());
        register(new ExpCollect());
        register(new FarmBuilder());
        register(new FastPlace());
        register(new FuntimeHelper());
        register(new HolyWorldHelper());
        register(new InventoryPlus());
        register(new IRC());
        register(new ItemHelper());
        register(new KTLeave());
        register(new NoServerRotation());
        register(new OpenWalls());
        register(new PartyPoint());
        register(new PotionTracker());
        register(new ReallyWorldHelper());
        register(new ScoreboardHealth());
        register(new SRPSpoofer());
        register(new StreamerMode());
        register(new TapeMouse());
        register(new TickRateSync());
        register(new ToggleSounds());
        register(new UseTracker());
        register(new VoiceChat());

        EventBus.register(this);
    }

    public void register(Module module) {
        modules.add(module);
        byClass.put(module.getClass(), module);
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public List<Module> getByCategory(Category category) {
        List<Module> res = new ArrayList<>();
        for (Module m : modules) {
            if (m.getCategory() == category && !m.isHidden()) res.add(m);
        }
        res.sort(Comparator.comparing(Module::getName));
        return res;
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> clazz) {
        return (T) byClass.get(clazz);
    }

    public Module getByName(String name) {
        for (Module m : modules) {
            if (m.getName().equalsIgnoreCase(name)) return m;
        }
        return null;
    }

    @EventTarget
    public void onKey(KeyEvent event) {
        if (event.getAction() != GLFW.GLFW_PRESS) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.currentScreen != null) return;
        for (Module m : modules) {
            if (m.getKeyCode() != -1 && m.getKeyCode() > 0 && m.getKeyCode() == event.getKey()) {
                m.toggle();
            }
        }
        CommandManager.onKeyPress(event.getKey());
    }
}
