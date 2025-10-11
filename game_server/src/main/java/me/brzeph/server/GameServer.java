package me.brzeph.server;

import com.jme3.network.*;
import com.jme3.network.serializing.Serializer;
import me.brzeph.server.helpers.ClientSession;
import me.brzeph.server.helpers.CommunicationManager;
import me.brzeph.server.helpers.SessionManager;
import me.brzeph.shared.network.MsgInput;
import me.brzeph.shared.network.MsgSnapshot;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static me.brzeph.server.helpers.InputConsole.initInputConsoleThread;
import static me.brzeph.server.helpers.InputConsole.logAbove;
import static me.brzeph.server.helpers.SessionManager.remove;
import static me.brzeph.shared.MainShared.registerSerializers;

public class GameServer {
    public static volatile boolean running = true;

    private static Server jmeServer;

    public static void main(String[] args) throws Exception {
        initInputConsoleThread(args);
        registerSerializers(args);
        initJmeServer(args);
        serverLoop(args);
    }

    private static void initJmeServer(String[] args) throws IOException {
        int tcp = 54555, udp = 54777;
        Server jmeServer = Network.createServer(tcp, udp);

        // 3) listeners básicos
        logAbove("Adding listeners...");

        jmeServer.addConnectionListener(new ConnectionListener() {
            @Override
            public void connectionAdded(Server s, HostedConnection c) {
                SessionManager.createFor(c);

                MsgSnapshot snap = new MsgSnapshot("Bem vindo: " + c.getId() + ", " + c.getAddress());
                snap.setReliable(false);   // força UDP
                c.send(snap);
            }
            @Override
            public void connectionRemoved(Server s, HostedConnection c) {

                ClientSession p = SessionManager.byConn(c);
                if (p != null) {

                    remove(p.getSessionId());
                    logAbove("Saiu: id=" + p.getSessionId());
                }
            }
        });

        jmeServer.addMessageListener((source, m) -> CommunicationManager.onReceiveMessage(jmeServer, source, m),
                MsgSnapshot.class, MsgInput.class
        );

        jmeServer.start();
        logAbove("Servidor on TCP " + tcp + " / UDP " + udp);
        GameServer.jmeServer = jmeServer;
    }

    private static void serverLoop(String[] args) {
        final int TICK = 60;
        final long TICK_NS = 1_000_000_000L / TICK;
        long next = System.nanoTime();

        logAbove("Server running");

        while (running) {
            long now = System.nanoTime();
            if (now < next) { Thread.onSpinWait(); continue; }
            frameTick();
            next += TICK_NS;
        }

        jmeServer.close();
    }


    private static void frameTick() {
//        reader.printAbove("Frame tick.");
    }
}