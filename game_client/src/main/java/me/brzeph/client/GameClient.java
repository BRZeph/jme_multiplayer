package me.brzeph.client;


import com.jme3.network.*;
import com.jme3.network.serializing.Serializer;
import me.brzeph.shared.network.MsgInput;
import me.brzeph.shared.network.MsgSnapshot;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import static me.brzeph.shared.MainShared.registerSerializers;

public class GameClient {
    private static volatile boolean running = true;

    private static List<MsgInput> queriedInputs = new ArrayList<>();

    private static Client client;

    public static void main(String[] args) {
        registerSerializers(args);
        initClient();
        initShutDownHook(client);
        initClientListener(client);

        client.start();

        Thread inputThread = initInputThread(client);

        // Loop de envio de input 20 Hz
        final int HZ = 20;
        final long NS = 1_000_000_000L / HZ;
        long next = System.nanoTime();
        while (running) {
            long now = System.nanoTime();
            if (now < next) { Thread.onSpinWait(); continue; }
            try {
                if (!queriedInputs.isEmpty()) {
                    for (MsgInput s : queriedInputs) {
                        client.send(s);
                    }
                    queriedInputs.clear();
                }
            } catch (Exception e) {
                break;
            }
            next += NS;
        }

        System.out.println("stopped running");

        // Fecha o cliente (idempotente) e espera a thread de input
        try { client.close(); } catch (Exception ignored) {}
        try { inputThread.join(500); } catch (InterruptedException ignored) {}

        System.out.println("Cliente encerrado.");
    }

    private static void initClientListener(Client client) {
        client.addMessageListener(GameClient::onReceiveMessage, MsgSnapshot.class);
    }

    public static void onReceiveMessage(Client source, Message m) {
        System.out.println("Unhandled message: " + m);
    }

    private static void initClient() {
        String host = "127.0.0.1";
        int tcp = 54555, udp = 54777;

        Client client = null;

        while(client == null){
            try {
                client = Network.connectToServer(host, tcp, udp);
                System.out.println("Attempting to connect to " + host + ":" + udp);
            } catch (IOException e){
                System.out.println("Failed connection, waiting for connection");
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ex) {
                    throw new RuntimeException(ex);
                }
            }
        }
        GameClient.client = client;
    }

    private static Thread initInputThread(Client client) {
        Thread inputThread = new Thread(() -> {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(System.in))) {
                System.out.println("'/stop' ou 'q' para sair");
                while (running) {
                    String line = br.readLine();
                    if (line == null) break;
                    line = line.trim().toLowerCase();

                    // Comandos de saída
                    if (line.equals("q") || line.equals("/stop") || line.equals("exit")) {
                        running = false;
                        try { client.close(); } catch (Exception ignored) {}
                        break;
                    }

                    queriedInputs.add(new MsgInput(line, true));
                    /*
                    Replace this with <? implements ActionListener>
                    captar mensagem no cliente como "nome" e converter para InputAction e fazer MsgInput receber InputAction.
                     */
                }
                System.out.println("Connection dropped");
            } catch (Exception ignored) {}
        });
        System.out.println("esrkngsakgnawkegn");
        inputThread.start();
        return inputThread;
    }

    private static void initShutDownHook(Client client) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try { client.close(); } catch (Exception ignored) {}
        }));
    }
}
