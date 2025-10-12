package me.brzeph.server.helpers.communication;

import com.jme3.network.HostedConnection;
import com.jme3.network.Message;
import com.jme3.network.Server;
import me.brzeph.server.helpers.ClientSession;
import me.brzeph.server.helpers.SessionManager;
import me.brzeph.server.world.bootstrap.internalQueue.CommandBus;
import me.brzeph.shared.network.MsgInput;

public class CommunicationManager { // This class is responsible for connecting the network thread with the JME thread.
    /*
    cliente --> MsgInput --> [threads de rede] CommunicationManager --enqueue--> CommandBus
                                                              (não toca o mundo)
                                            [thread jME] jmeGameState.update() --consume--> Systems/EventBus --> SnapshotBus --> SessionManager.send(...)
    CommandBus resolve concorrência (cross-thread) e ordenação de entrada.
    EventBus mantém o código da simulação modular, sem dependências diretas entre sistemas.
    SnapshotBus separa lógica de jogo da política de envio/redes (coalescer, AOI, confiável/UDP).
     */

    public static void onReceiveMessage(Server s, HostedConnection from, Message message) {
        if (message instanceof MsgInput in) {
            ClientSession sess = SessionManager.byConn(from);
            if (sess == null || !sess.isAuthenticated()) return;

            int playerId = sess.getPlayerId();
            if (playerId == -1) return; // Still not yet connected to the world.

            if (notValidInput(in)) return;

            InputCommand cmd = new InputCommand(
                    playerId, in.getRawInp(), in.isPressed()
            );

            CommandBus.enqueue(cmd);
        }
    }

    private static boolean notValidInput(Message m) {
        return true;
    }

    private static float clamp(float v, float min, float max) {
        return (v < min) ? min : Math.min(v, max);
    }
}
