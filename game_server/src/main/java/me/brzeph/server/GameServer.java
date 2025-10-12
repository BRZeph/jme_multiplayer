package me.brzeph.server;

import com.jme3.network.*;
import me.brzeph.server.helpers.ClientSession;
import me.brzeph.server.helpers.communication.CommunicationManager;
import me.brzeph.server.helpers.SessionManager;
import me.brzeph.server.world.bootstrap.GameServerApp;
import me.brzeph.shared.network.MsgInput;
import me.brzeph.shared.network.MsgSnapshot;

import java.io.IOException;

import static me.brzeph.server.helpers.ServerInputConsole.initInputConsoleThread;
import static me.brzeph.server.helpers.ServerInputConsole.logAbove;
import static me.brzeph.server.helpers.SessionManager.remove;
import static me.brzeph.shared.MainShared.registerSerializers;

public class GameServer {
    public static volatile boolean running = true;

    private static Server jmeServer;
    private static GameServerApp gameLoop;
    public static volatile boolean finishedLoadingGameLoop = false;

    public static void main(String[] args) throws Exception {
        initInputConsoleThread(args);
        registerSerializers(args);
        initJmeWorld(args);
        initJmeServer(args);
    }

    private static void initJmeWorld(String[] args) {
        gameLoop = GameServerApp.startHeadless();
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

        while (!finishedLoadingGameLoop) {
            Thread.onSpinWait();
        }

        jmeServer.start();
        logAbove("Server running on TCP " + tcp + " / UDP " + udp);
        GameServer.jmeServer = jmeServer;
    }
}