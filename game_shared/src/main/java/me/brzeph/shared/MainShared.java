package me.brzeph.shared;

import com.jme3.network.serializing.Serializer;
import me.brzeph.shared.network.MsgInput;
import me.brzeph.shared.network.MsgSnapshot;

public class MainShared {
    public static void registerSerializers(String[] args) {
        Serializer.registerClass(MsgInput.class);
        Serializer.registerClass(MsgSnapshot.class);
    }
}