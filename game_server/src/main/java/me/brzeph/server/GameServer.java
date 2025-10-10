package me.brzeph.server;

import com.jme3.network.*;
import com.jme3.network.serializing.Serializer;
import me.brzeph.server.helpers.ClientSession;
import me.brzeph.server.helpers.SessionManager;
import me.brzeph.shared.network.MsgInput;
import me.brzeph.shared.network.MsgJoin;
import me.brzeph.shared.network.MsgSnapshot;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GameServer {
    public static final Map<Integer, ClientSession> playersById = new ConcurrentHashMap<>();
    private static volatile boolean running = true;
    private static int nextId = 1;
    private static int frameCount = 0;

    private static LineReader reader;
    private static int playerInputCount = 0;
    private static Server jmeServer;

    private static final SessionManager sessionManager = new SessionManager();

    public static void main(String[] args) throws Exception {
        initJLine(args);
        initInputConsoleThread(args);
        registerSerializers(args);
        initJmeServer(args);
        serverLoop(args);
    }

    private static void serverLoop(String[] args) {
        final int TICK = 20;
        final long TICK_NS = 1_000_000_000L / TICK;
        long next = System.nanoTime();

        logAbove("Server running");

        while (running) {
            long now = System.nanoTime();
            if (now < next) { Thread.onSpinWait(); continue; }
            frameCount++;
            if (frameCount % 60 == 0){
                if (playersById.containsKey(1)) {
                    HostedConnection c = playersById.get(1).getConn();
                    MsgSnapshot snap = new MsgSnapshot("Server tick per second");
                    snap.setReliable(false);   // força UDP
                    c.send(snap);
                }
                frameCount = 0;
                logAbove("Player inputs: " + playerInputCount);
            }

            next += TICK_NS;
        }
        jmeServer.close();
    }

    private static void initJmeServer(String[] args) throws IOException {
        int tcp = 54555, udp = 54777;
        Server jmeServer = Network.createServer(tcp, udp);
        GameServer app = new GameServer();

        // 3) listeners básicos
        logAbove("Adding listeners...");
        jmeServer.addConnectionListener(new ConnectionListener() {
            @Override
            public void connectionAdded(Server s, HostedConnection c) {
                logAbove("Conectou: " + c.getId());

                MsgSnapshot snap = new MsgSnapshot("Bem vindo: " + c.getId() + ", " + c.getAddress());
                snap.setReliable(false);   // força UDP
                c.send(snap);
            }
            @Override
            public void connectionRemoved(Server s, HostedConnection c) {

                ClientSession p = sessionManager.byConn(c);
                if (p != null) {
                    playersById.remove(p.getSessionId());
                    logAbove("Saiu: id=" + p.getSessionId());
                }
            }
        });
        jmeServer.addMessageListener((source, m) -> {
                    app.onMessage(jmeServer, source, m);
                    playerInputCount++;
                }, MsgJoin.class, MsgInput.class
        );

        jmeServer.start();
        logAbove("Servidor on TCP " + tcp + " / UDP " + udp);
        GameServer.jmeServer = jmeServer;
    }

    private static void registerSerializers(String[] args) {
        logAbove("Starting server...");
        Serializer.registerClass(MsgJoin.class);
        Serializer.registerClass(MsgInput.class);
        Serializer.registerClass(MsgSnapshot.class);
    }

    private static void initInputConsoleThread(String[] args) {
        // Thread de comandos do servidor
        Thread cmd = new Thread(() -> {
            while (running) {
                String line = reader.readLine("> "); // JLine cuida de edição
                if (line == null) break;
                switch (line.trim()) {
                    case "quit", "exit", "/stop" -> running = false;
                    case "stats" -> reader.printAbove("Players: " + playersById.size());
                    default -> reader.printAbove("Comando desconhecido: " + line);
                }
            }
        }, "server-cli");
        cmd.start();
    }

    private static void initJLine(String[] args) throws IOException {
        Terminal terminal = TerminalBuilder.builder()
                .system(true)
                .jna(true)
                .build();
        reader = LineReaderBuilder.builder().terminal(terminal).build();
    }

    private void onMessage(Server server, HostedConnection source, Message m) {
        if (m instanceof MsgJoin join) {
            int id = nextId++;
            ClientSession p = sessionManager.createFor(source); //new ClientSession(source, id);
            playersById.put(id, p);
            logAbove("Join: "+join.name+" -> id="+id);
        } else if (m instanceof MsgInput in) {
            ClientSession p = sessionManager.byConn(source);
            if (p == null) return;
            logAbove("player " + p + " input: " + in.getMsg());
        }
    }

    static void logAbove(String msg) {
        LineReader r = reader;
        if (r != null) r.printAbove(msg);
        else System.out.println("[WARN] READER IS NULL!!!! message -> " + msg);
    }
}