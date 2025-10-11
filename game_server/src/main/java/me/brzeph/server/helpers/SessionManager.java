package me.brzeph.server.helpers;

import com.jme3.network.HostedConnection;
import org.jline.reader.LineReader;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static me.brzeph.server.helpers.InputConsole.logAbove;

public final class SessionManager {

    private static final Map<Integer, ClientSession> sessionsById = new ConcurrentHashMap<>(); // Holds connected sessions
    public static final Map<Integer, ClientSession> playersById = new ConcurrentHashMap<>(); // Holds connected player
    /*
        sessionById -> Connected Session to the server.
        playerById -> Connected player inside the world.
        player logs off -> session is closed by the character might remain.
     */

    private static final AtomicInteger nextSessionId = new AtomicInteger(0);

    public static void createFor(HostedConnection conn) {
        int sid = nextSessionId.getAndIncrement();
        ClientSession s = new ClientSession(conn, sid);
        sessionsById.put(sid, s);
        playersById.put(sid, s);
        conn.setAttribute("sessionId", sid);
        logAbove("Connected: " + sid);
    }

    public static ClientSession byConn(HostedConnection conn) {
        Integer sid = conn.getAttribute("sessionId");
        return sid != null ? sessionsById.get(sid) : null;
    }

    public static void remove(HostedConnection conn) {
        Integer sid = conn.getAttribute("sessionId");
        if (sid == null) return;
        remove(sid);
    }

    public static void remove(int conn){
        sessionsById.get(conn).getConn().close("Connection dropped by the server!");
        sessionsById.remove(conn);
    }

    public static void printStats(LineReader reader) {
        for (Integer i : sessionsById.keySet()) {
            reader.printAbove("Connection " + sessionsById.get(i).getConn().getId() + " has id " + sessionsById.get(i).getSessionId());
        }
        reader.printAbove("Connections: " + sessionsById.size());
        for (Integer i : playersById.keySet()) {
            reader.printAbove("Player " + playersById.get(i).getConn().getId() + " has id " + playersById.get(i).getSessionId());
        }
        reader.printAbove("Players: " + playersById.size());
    }
}
