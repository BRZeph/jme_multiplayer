package me.brzeph.shared.network;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;

@Serializable
public class MsgJoin extends AbstractMessage {
    public String name;
    public MsgJoin() {}
    public MsgJoin(String n){ this.name = n; }
}