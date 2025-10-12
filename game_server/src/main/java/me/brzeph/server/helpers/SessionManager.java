package me.brzeph.server.helpers;

import com.jme3.network.HostedConnection;
import com.jme3.network.Message;
import org.jline.reader.LineReader;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static me.brzeph.server.helpers.ServerInputConsole.logAbove;

public final class SessionManager {

    private static final Map<Integer, ClientSession> sessionsById = new ConcurrentHashMap<>();
    private static final Map<Integer, ClientSession> playersById  = new ConcurrentHashMap<>();
    private static final AtomicInteger nextSessionId = new AtomicInteger(0);
    private static final AtomicInteger nextPlayerId = new AtomicInteger(0);

    /*
        sessionById -> Connected Session to the server.
        playerById -> Connected player inside the world.
        player logs off -> session is closed by the character might remain.
     */

    // Only after actually entering the world.
    public static void enterWorld(HostedConnection conn){
        int pid = nextPlayerId.getAndIncrement();
        ClientSession s = byConn(conn);
        if (s == null) return;
        s.setPlayerId(pid);
        playersById.put(pid, s);      // agora sim!
        logAbove("Player entered world: playerId=" + pid + " (session " + s.getSessionId() + ")");
    }

    public static void createFor(HostedConnection conn) {
        int sid = nextSessionId.getAndIncrement();
        ClientSession s = new ClientSession(conn, sid);
        sessionsById.put(sid, s);
        conn.setAttribute("sessionId", sid);
        logAbove("Connected: " + sid);
        enterWorld(conn); // For now the player logs and instantly goes to the world, no loading screen.
    }

    public static ClientSession byConn(HostedConnection conn) {
        Integer sid = conn.getAttribute("sessionId");
        return sid != null ? sessionsById.get(sid) : null;
    }

    public static void leaveWorld(int playerId){
        ClientSession s = playersById.remove(playerId);
        if (s != null) s.setPlayerId(0);
        logAbove("Player left world: playerId=" + playerId);
    }

    public static void remove(HostedConnection conn) {
        Integer sid = conn.getAttribute("sessionId");
        if (sid == null) return;
        remove(sid);
    }

    public static void remove(int sid){
        ClientSession s = sessionsById.remove(sid);
        if (s != null) {
            int pid = s.getPlayerId();
            if (pid != 0) playersById.remove(pid);   // garante limpeza do índice de players
            try { s.getConn().close("Connection dropped by the server!"); } catch (Exception ignore) {}
        }
    }

    public static void printStats() {
        for (var s : sessionsById.values()) {
            logAbove("Session " + s.getSessionId() + " connId=" + s.getConn().getId());
        }
        logAbove("Connections: " + sessionsById.size());

        for (var e : playersById.entrySet()) {
            int playerId = e.getKey();
            var s = e.getValue();
            logAbove("Player " + playerId + " (session " + s.getSessionId() + ", connId=" + s.getConn().getId() + ")");
        }
        logAbove("Players: " + playersById.size());
    }

    public static ClientSession byPlayerId(int playerId){ return playersById.get(playerId); }
    public static void broadcast(Message msg){
        for (var s : sessionsById.values()) s.getConn().send(msg);
    }
}

