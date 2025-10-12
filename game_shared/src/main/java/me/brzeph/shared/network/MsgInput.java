package me.brzeph.shared.network;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;

@Serializable
public class MsgInput extends AbstractMessage {
    private String rawInp;
    private boolean isPressed;

    public MsgInput() {
    }

    public MsgInput(String msg, boolean isPressed) {
        this.rawInp = msg;
        this.isPressed = isPressed;
    }

    public String getRawInp() {
        return rawInp;
    }

    public boolean isPressed() {
        return isPressed;
    }
}