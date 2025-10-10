package me.brzeph.server.helpers;

import com.jme3.network.HostedConnection;

public class ClientSession {
    private final HostedConnection conn;
    private final int sessionId;

    public ClientSession(HostedConnection c, int sessionId){
        this.conn=c;
        this.sessionId = sessionId;
    }

    public HostedConnection getConn() {
        return conn;
    }

    public int getSessionId() {
        return sessionId;
    }
}
