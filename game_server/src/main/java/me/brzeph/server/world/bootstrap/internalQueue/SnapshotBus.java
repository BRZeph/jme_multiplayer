package me.brzeph.server.world.bootstrap.internalQueue;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;

public final class SnapshotBus { // simulação -> rede
    private static final Queue<Object> OUT = new ConcurrentLinkedQueue<>();
    public static void publish(Object evt) { OUT.add(evt); }           // dentro dos sistemas
    public static void flush(Consumer<Object> sender){
        for (Object x; (x = OUT.poll()) != null; ) sender.accept(x);    // mapear para Msg* e enviar
    }
}
