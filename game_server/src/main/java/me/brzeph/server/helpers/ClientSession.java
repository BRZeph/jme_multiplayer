package me.brzeph.server.helpers;

import com.jme3.network.HostedConnection;

public class ClientSession {
    private final HostedConnection conn;
    private final int sessionId;
    private boolean authenticated = false;
    private int playerId = 0;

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

    public boolean isAuthenticated() {
        return authenticated;
    }

    public void setAuthenticated(boolean authenticated) {
        this.authenticated = authenticated;
    }

    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }
}
