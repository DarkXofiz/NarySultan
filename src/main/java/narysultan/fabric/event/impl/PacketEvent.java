package narysultan.fabric.event.impl;

import net.minecraft.network.packet.Packet;
import narysultan.fabric.event.Event;

public class PacketEvent extends Event {
    public enum Direction { SEND, RECEIVE }

    private Packet<?> packet;
    private final Direction direction;

    public PacketEvent(Packet<?> packet, Direction direction) {
        this.packet = packet;
        this.direction = direction;
    }

    public Packet<?> getPacket() { return packet; }
    public void setPacket(Packet<?> packet) { this.packet = packet; }
    public Direction getDirection() { return direction; }
    public boolean isSend() { return direction == Direction.SEND; }
    public boolean isReceive() { return direction == Direction.RECEIVE; }
}
