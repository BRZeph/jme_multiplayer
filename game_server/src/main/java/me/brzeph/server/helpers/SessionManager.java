package me.brzeph.server.helpers;

import com.jme3.network.HostedConnection;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class SessionManager {
    private final Map<Integer, ClientSession> sessionsById = new ConcurrentHashMap<>();
    private final AtomicInteger nextSessionId = new AtomicInteger(1);

    public ClientSession createFor(HostedConnection conn) {
        int sid = nextSessionId.getAndIncrement();
        ClientSession s = new ClientSession(conn, sid);
        sessionsById.put(sid, s);
        conn.setAttribute("sessionId", sid);     // lookup rápido pelo conn
        return s;
    }

    public ClientSession byConn(HostedConnection conn) {
        Integer sid = conn.getAttribute("sessionId");
        return sid != null ? sessionsById.get(sid) : null;
    }

    public void remove(HostedConnection conn) {
        Integer sid = conn.getAttribute("sessionId");
        if (sid != null) sessionsById.remove(sid);
    }
}
