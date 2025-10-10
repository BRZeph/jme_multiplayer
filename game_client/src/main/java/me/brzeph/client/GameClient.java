package me.brzeph.client;


import com.jme3.network.Client;
import com.jme3.network.Network;
import com.jme3.network.serializing.Serializer;
import me.brzeph.shared.network.MsgInput;
import me.brzeph.shared.network.MsgJoin;
import me.brzeph.shared.network.MsgSnapshot;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class GameClient {
    private static volatile boolean running = true;

    private static List<String> queriedInputs = new ArrayList<>();

    public static void main(String[] args) {
        Serializer.registerClass(MsgJoin.class);
        Serializer.registerClass(MsgInput.class);
        Serializer.registerClass(MsgSnapshot.class);

        String host = "127.0.0.1";
        int tcp = 54555, udp = 54777;

        Client client = initClient(host, tcp, udp);

        initShutDownHook(client);
        initClientListener(client);

        client.start();
        client.send(new MsgJoin("Cliente_" + System.currentTimeMillis()));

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
                    for (String s : queriedInputs) {
                        client.send(new MsgInput(s));
                    }
                    queriedInputs.clear();
                }
            } catch (Exception e) {
                // Se a conexão caiu (ex.: já fechamos), encerra o loop
                break;
            }
            next += NS;
        }

        // Fecha o cliente (idempotente) e espera a thread de input
        try { client.close(); } catch (Exception ignored) {}
        try { inputThread.join(500); } catch (InterruptedException ignored) {}

        System.out.println("Cliente encerrado.");
    }

    private static void initClientListener(Client client) {
        client.addMessageListener((source, m) -> {
            if (m instanceof MsgSnapshot s) {
                System.out.println("Server message -> " + s.getMsg());
            }
        }, MsgSnapshot.class);
    }

    private static Client initClient(String host, int tcp, int udp) {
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
        return client;
    }

    private static Thread initInputThread(Client client) {
        Thread inputThread = new Thread(() -> {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(System.in))) {
                System.out.println("[WASD] + ENTER para direção | '/stop' ou 'q' para sair");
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

                    queriedInputs.add(line);
                }
            } catch (Exception ignored) {}
        });
        // pode ser daemon, mas vamos não-daemon e fazer join():
        inputThread.start();
        return inputThread;
    }

    private static void initShutDownHook(Client client) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try { client.close(); } catch (Exception ignored) {}
        }));
    }
}
