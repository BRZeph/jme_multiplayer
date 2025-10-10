package me.brzeph.shared.network;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;

@Serializable
public class MsgSnapshot extends AbstractMessage {
    private String msg;

    public MsgSnapshot() {
    }

    public MsgSnapshot(String msg) {
        this.msg = msg;
    }

    public String getMsg() {
        return msg;
    }
}
