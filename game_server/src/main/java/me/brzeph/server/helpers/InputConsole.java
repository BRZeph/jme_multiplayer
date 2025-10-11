package me.brzeph.server.helpers;

import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.IOException;
import java.util.Map;
import java.util.function.Consumer;

import static me.brzeph.server.GameServer.running;
import static me.brzeph.server.helpers.SessionManager.playersById;

public class InputConsole {

    public static LineReader reader;

    private static final Map<String, Consumer<String[]>> actions = Map.of(
            "default", InputConsole::defaultConsoleInput,
            "stop", InputConsole::stop,
            "stats", InputConsole::stats,
            "drop", InputConsole::drop
    );

    private static void defaultConsoleInput(String[] args) {
        String output = "Input inválido. Possíveis inputs:\n";
        int count = 0;
        for (String s : actions.keySet()){
            if (s.equals("default")) continue;
            count++;
            output = output.concat(
                    count + ": " + s + "\n"
            );
        }
        reader.printAbove(output);
    }

    private static void stop(String[] args){
        running = false;
    }

    private static void stats(String[] strings) {
        SessionManager.printStats(reader);
    }

    private static void drop(String[] args) {
        if (args.length < 2) {
            reader.printAbove("USAGE ERROR: args.length is less than 2");
            reader.printAbove("Correct usage: drop [connectionId]");
            return;
        }
        int i;
        try {
            i = Integer.parseInt(args[1]);
            SessionManager.remove(i);
            reader.printAbove("Connection dropped: " + i);
        } catch (NumberFormatException _) {
            reader.printAbove("USAGE ERROR: " + args[1] + " cannot be interpreted as integer.");
            reader.printAbove("Correct usage: drop [connectionId]");
        }
    }

    public static void initInputConsoleThread(String[] args) throws IOException {
        initJLine();
        Thread cmd = new Thread(() -> {
            while (running) {
                String line = reader.readLine("> ");
                if (line == null) break;
                String[] consoleInput = line.split(" ");
                boolean contains = actions.containsKey(consoleInput[0].toLowerCase()) || actions.containsKey(consoleInput[0].toUpperCase());
                if (contains) {
                    actions.get(consoleInput[0]).accept(consoleInput);
                } else {
                    actions.get("default").accept(consoleInput);
                }
            }
        }, "server-cli");
        cmd.start();
    }

    private static void initJLine() throws IOException {
        Terminal terminal = TerminalBuilder.builder()
                .system(true)
                .jna(true)
                .build();
        reader = LineReaderBuilder.builder().terminal(terminal).build();
    }

    public static void logAbove(String msg) {
        LineReader r = reader;
        if (r != null) r.printAbove(msg);
        else System.out.println("[WARN] READER IS NULL!!!! message -> " + msg);
    }
}
