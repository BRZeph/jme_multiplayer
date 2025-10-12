package me.brzeph.server.helpers.communication;

import java.util.Objects;

public final class InputCommand {
    private final int playerId;
    private final String name; // TODO: After implementing the client, change this from String to KeyInput.
    private final boolean isPressed;
    private double tpf;

    public InputCommand(int playerId, String name, boolean isPressed) {
        this.playerId = playerId;
        this.name = name;
        this.isPressed = isPressed;
    }

    public int playerId() {
        return playerId;
    }

    public String name() {
        return name;
    }

    public boolean isPressed() {
        return isPressed;
    }

    public void setTpf(double tpf) {
        this.tpf = tpf;
    }

    public double tpf() {
        return tpf;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (InputCommand) obj;
        return this.playerId == that.playerId &&
                Objects.equals(this.name, that.name) &&
                this.isPressed == that.isPressed;
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerId, name, isPressed);
    }

    @Override
    public String toString() {
        return "InputCommand[" +
                "playerId=" + playerId + ", " +
                "name=" + name + ", " +
                "isPressed=" + isPressed + ']';
    }

}
