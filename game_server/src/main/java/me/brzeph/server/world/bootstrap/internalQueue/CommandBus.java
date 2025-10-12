package me.brzeph.server.world.bootstrap.internalQueue;

import me.brzeph.server.helpers.communication.InputCommand;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;

public final class CommandBus { // rede -> simulação.
    private static final Queue<InputCommand> IN = new ConcurrentLinkedQueue<>();
    public static void enqueue(InputCommand cmd) { IN.add(cmd); }              // chamado na thread de rede
    public static void consumeAll(Consumer<InputCommand> c){                   // chamado no tick da simulação
        for (InputCommand x; (x = IN.poll()) != null; ) c.accept(x);
    }
}

