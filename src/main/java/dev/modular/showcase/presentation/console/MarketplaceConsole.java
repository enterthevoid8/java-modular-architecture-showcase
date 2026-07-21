package dev.modular.showcase.presentation.console;

import dev.modular.showcase.modules.catalog.api.CatalogManagement;
import dev.modular.showcase.modules.catalog.api.ProductId;
import dev.modular.showcase.modules.customers.api.CustomerId;
import dev.modular.showcase.modules.customers.api.CustomerManagement;
import dev.modular.showcase.modules.notifications.api.NotificationQueries;
import dev.modular.showcase.modules.ordering.api.OrderItemRequest;
import dev.modular.showcase.modules.ordering.api.Ordering;
import dev.modular.showcase.modules.ordering.api.PlaceOrderCommand;
import dev.modular.showcase.shared.error.BusinessException;
import dev.modular.showcase.shared.kernel.Money;
import dev.modular.showcase.shared.text.CommandTokenizer;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

public final class MarketplaceConsole {
    private final CustomerManagement customers;
    private final CatalogManagement catalog;
    private final Ordering orders;
    private final NotificationQueries notifications;
    private final PrintStream output;

    public MarketplaceConsole(
            CustomerManagement customers,
            CatalogManagement catalog,
            Ordering orders,
            NotificationQueries notifications,
            PrintStream output
    ) {
        this.customers = customers;
        this.catalog = catalog;
        this.orders = orders;
        this.notifications = notifications;
        this.output = output;
    }

    public void execute(String commandLine) {
        try {
            List<String> tokens = CommandTokenizer.tokenize(commandLine);
            if (tokens.isEmpty()) {
                return;
            }
            switch (tokens.get(0)) {
                case "help" -> help();
                case "customer" -> customer(tokens);
                case "product" -> product(tokens);
                case "order" -> order(tokens);
                case "notifications" -> notifications.list().forEach(output::println);
                default -> output.println("Unknown command. Type 'help'.");
            }
        } catch (BusinessException | IllegalArgumentException exception) {
            output.println("ERROR: " + exception.getMessage());
        }
    }

    public void demo() {
        output.println("=== Modular Architecture Showcase ===");
        execute("customer register \"Ada Lovelace\" ada@example.com");
        execute("product add \"Mechanical Keyboard\" 99.90 USD 8");
        execute("product add \"USB-C Dock\" 149.50 USD 4");
        execute("order place customer-1 product-1:2,product-2:1");
        output.println("\nCustomers:");
        execute("customer list");
        output.println("\nCatalog:");
        execute("product list");
        output.println("\nOrders:");
        execute("order list");
        output.println("\nNotifications generated through module events:");
        execute("notifications");
    }

    private void customer(List<String> tokens) {
        require(tokens, 2, "customer register|list");
        switch (tokens.get(1)) {
            case "register" -> {
                require(tokens, 4, "customer register <name> <email>");
                output.println(customers.register(tokens.get(2), tokens.get(3)));
            }
            case "list" -> customers.list().forEach(output::println);
            default -> throw new IllegalArgumentException("Usage: customer register|list");
        }
    }

    private void product(List<String> tokens) {
        require(tokens, 2, "product add|list|restock");
        switch (tokens.get(1)) {
            case "add" -> {
                require(tokens, 6, "product add <name> <amount> <currency> <stock>");
                output.println(catalog.addProduct(tokens.get(2), Money.of(tokens.get(3), tokens.get(4)), Integer.parseInt(tokens.get(5))));
            }
            case "list" -> catalog.list().forEach(output::println);
            case "restock" -> {
                require(tokens, 4, "product restock <productId> <quantity>");
                catalog.restock(new ProductId(tokens.get(2)), Integer.parseInt(tokens.get(3)));
                output.println("Restocked " + tokens.get(2));
            }
            default -> throw new IllegalArgumentException("Usage: product add|list|restock");
        }
    }

    private void order(List<String> tokens) {
        require(tokens, 2, "order place|list");
        switch (tokens.get(1)) {
            case "place" -> {
                require(tokens, 4, "order place <customerId> <productId:qty,...>");
                List<OrderItemRequest> items = Arrays.stream(tokens.get(3).split(","))
                        .map(this::parseItem)
                        .toList();
                output.println(orders.place(new PlaceOrderCommand(new CustomerId(tokens.get(2)), items)));
            }
            case "list" -> orders.list().forEach(output::println);
            default -> throw new IllegalArgumentException("Usage: order place|list");
        }
    }

    private OrderItemRequest parseItem(String token) {
        String[] parts = token.split(":", -1);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Item must be productId:quantity");
        }
        return new OrderItemRequest(new ProductId(parts[0]), Integer.parseInt(parts[1]));
    }

    private void help() {
        output.println("customer register \"Name\" email@example.com");
        output.println("customer list");
        output.println("product add \"Product name\" 19.99 USD 10");
        output.println("product list");
        output.println("product restock product-1 5");
        output.println("order place customer-1 product-1:2,product-2:1");
        output.println("order list");
        output.println("notifications");
    }

    private static void require(List<String> tokens, int minimumSize, String usage) {
        if (tokens.size() < minimumSize) {
            throw new IllegalArgumentException("Usage: " + usage);
        }
    }
}
