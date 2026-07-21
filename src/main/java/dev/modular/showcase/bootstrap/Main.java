package dev.modular.showcase.bootstrap;

import dev.modular.showcase.presentation.console.MarketplaceConsole;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws IOException {
        ModularApplication application = ModularApplication.inMemory();
        MarketplaceConsole console = new MarketplaceConsole(
                application.customers(),
                application.catalog(),
                application.orders(),
                application.notifications(),
                System.out
        );

        String mode = args.length == 0 ? "demo" : args[0];
        switch (mode) {
            case "demo" -> console.demo();
            case "command" -> console.execute(String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length)));
            case "shell" -> shell(console);
            default -> {
                System.err.println("Usage: run.sh [demo|shell|command <command...>]");
                System.exit(2);
            }
        }
    }

    private static void shell(MarketplaceConsole console) throws IOException {
        console.execute("help");
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        while (true) {
            System.out.print("modular> ");
            String line = reader.readLine();
            if (line == null || line.equalsIgnoreCase("exit") || line.equalsIgnoreCase("quit")) {
                return;
            }
            console.execute(line);
        }
    }
}
