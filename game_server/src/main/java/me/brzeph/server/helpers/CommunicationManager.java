package me.brzeph.server.helpers;

import com.jme3.network.HostedConnection;
import com.jme3.network.Message;
import com.jme3.network.Server;
import me.brzeph.shared.network.MsgInput;

import static me.brzeph.server.helpers.InputConsole.logAbove;

public class CommunicationManager {

    public static void onReceiveMessage(Server server, HostedConnection source, Message m) {
        if (m instanceof MsgInput in) {
            ClientSession p = SessionManager.byConn(source);
            if (p == null) return;
            logAbove("player " + p.getSessionId() + " input: " + in.getMsg());
        }
    }
}
