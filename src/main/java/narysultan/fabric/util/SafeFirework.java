package narysultan.fabric.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import narysultan.fabric.event.EventBus;
import narysultan.fabric.event.EventTarget;
import narysultan.fabric.event.impl.TickEvent;

/**
 * Uses a firework rocket the way a player does, never with a same-tick "swap, use, swap back" (silent swap) which servers
 * detect and ban for.
 * - Rocket already in the offhand or in the main hand: used right away, no slot change at all.
 * - Rocket in another hotbar slot: the slot is selected, the rocket is used USE_DELAY ticks later and the old slot is
 *   selected again RETURN_DELAY ticks after the use, so the server sees a normal, human-paced slot change.
 * It ticks itself, so it works no matter which module asked for the rocket.
 */
public final class SafeFirework {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final SafeFirework INSTANCE = new SafeFirework();

    private static final int USE_DELAY = 2;
    private static final int RETURN_DELAY = 2;
    private static final int TIMEOUT = 12;

    private enum Stage { IDLE, SWAPPED, USED }

    private volatile Stage stage = Stage.IDLE;
    private int stageTick;
    private int prevSlot;
    private int rocketSlot;

    private SafeFirework() {}

    /** Starts a rocket use. Returns true when a rocket was used or a use is now in progress. */
    public static boolean request() {
        return INSTANCE.start();
    }

    /** True while a slot swap is in progress (sword is not in hand), other modules should not attack meanwhile. */
    public static boolean isBusy() {
        return INSTANCE.stage != Stage.IDLE;
    }

    /** Puts the old slot back and cancels a running use. */
    public static void abort() {
        INSTANCE.restore();
    }

    private boolean start() {
        if (mc.player == null || mc.interactionManager == null || stage != Stage.IDLE) return false;
        EventBus.register(this);
        if (mc.player.getOffHandStack().getItem() == Items.FIREWORK_ROCKET) {
            mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND);
            return true;
        }
        if (mc.player.getMainHandStack().getItem() == Items.FIREWORK_ROCKET) {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            return true;
        }
        int slot = InventoryUtil.findItemInHotbar(Items.FIREWORK_ROCKET);
        if (slot == -1) return false;
        PlayerInventory inventory = mc.player.getInventory();
        prevSlot = inventory.getSelectedSlot();
        rocketSlot = slot;
        inventory.setSelectedSlot(slot);
        stageTick = mc.player.age;
        stage = Stage.SWAPPED;
        return true;
    }

    @EventTarget
    public void onTick(TickEvent event) {
        if (stage == Stage.IDLE) return;
        if (mc.player == null || mc.interactionManager == null) {
            stage = Stage.IDLE;
            return;
        }
        int age = mc.player.age;
        int elapsed = age - stageTick;
        if (elapsed < 0 || elapsed > TIMEOUT) {
            restore();
            return;
        }
        if (stage == Stage.SWAPPED) {
            if (mc.player.getInventory().getSelectedSlot() != rocketSlot) {
                // the player changed slot on their own, leave it alone
                stage = Stage.IDLE;
                return;
            }
            if (elapsed >= USE_DELAY) {
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                stage = Stage.USED;
                stageTick = age;
            }
        } else if (stage == Stage.USED && elapsed >= RETURN_DELAY) {
            restore();
        }
    }

    private void restore() {
        if (stage != Stage.IDLE && mc.player != null) {
            PlayerInventory inventory = mc.player.getInventory();
            if (inventory.getSelectedSlot() == rocketSlot && prevSlot != rocketSlot) {
                inventory.setSelectedSlot(prevSlot);
            }
        }
        stage = Stage.IDLE;
    }
}
