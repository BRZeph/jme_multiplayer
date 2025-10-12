package me.brzeph.server.helpers;

import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import static me.brzeph.server.GameServer.running;

public class ServerInputConsole {

    public static LineReader reader;
    private static Thread cmd;

    /*
    Threads:
        1 -> cmd is a thread only for inputs.
        2 -> consoleIo is a thread only for output.
     */

    private static final ExecutorService consoleIo = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "console-io");
        t.setDaemon(true);
        return t;
    });

    private static final Map<String, Consumer<String[]>> actions = Map.of(
            "default", ServerInputConsole::defaultConsoleInput,
            "stop", ServerInputConsole::stop,
            "stats", ServerInputConsole::stats,
            "drop", ServerInputConsole::drop
    );

    private static void defaultConsoleInput(String[] args) {
        StringBuilder sb = new StringBuilder("Input inválido. Possíveis inputs:\n");
        int count = 0;
        for (String s : actions.keySet()){
            if ("default".equals(s)) continue;
            sb.append(++count).append(": ").append(s).append('\n');
        }
        logAbove(sb.toString());
    }

    private static void stop(String[] args){
//        running = false;
        logAbove("Not implemented yet lmao");
    }

    private static void stats(String[] strings) {
        SessionManager.printStats();
    }

    private static void drop(String[] args) {
        if (args.length < 2) {
            logAbove("USAGE ERROR: args.length is less than 2");
            logAbove("Correct usage: drop [connectionId]");
            return;
        }
        int i;
        try {
            i = Integer.parseInt(args[1]);
            SessionManager.remove(i);
            logAbove("Connection dropped: " + i);
        } catch (NumberFormatException _) {
            logAbove("USAGE ERROR: " + args[1] + " cannot be interpreted as integer.");
            logAbove("Correct usage: drop [connectionId]");
        }
    }

    public static void initInputConsoleThread(String[] args) throws IOException {
        initJLine();

        cmd = new Thread(() -> {
            while (running) {
                String line = reader.readLine("> ");
                if (line == null) break;

                String[] consoleInput = line.trim().split("\\s+");
                if (consoleInput.length == 0 || consoleInput[0].isEmpty()) continue;

                String key = consoleInput[0].toLowerCase(Locale.ROOT);
                Consumer<String[]> action = actions.getOrDefault(key, actions.get("default"));
                try {
                    action.accept(consoleInput);
                } catch (Throwable t) {
                    logAbove("[ERROR] Exception while handling command '" + key + "': " + t.getMessage());
                }
            }
        }, "console-read");
        cmd.setDaemon(true);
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
        consoleIo.execute(() -> {
            try {
                reader.printAbove(msg);
//                reader.callWidget(LineReader.REDRAW_LINE);
//                reader.callWidget(LineReader.REDISPLAY);
            } catch (Throwable e) {
                System.out.println(msg);
            }
        });
    }
}
