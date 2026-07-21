package dev.modular.showcase.presentation;

import dev.modular.showcase.bootstrap.ModularApplication;
import dev.modular.showcase.platform.time.FixedTimeProvider;
import dev.modular.showcase.presentation.console.MarketplaceConsole;
import dev.modular.showcase.testsupport.Assertions;
import dev.modular.showcase.testsupport.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

public final class MarketplaceConsoleTest {
    @Test
    void translatesCommandsIntoModuleApiCalls() {
        var application = ModularApplication.inMemory(new FixedTimeProvider(Instant.EPOCH));
        var bytes = new ByteArrayOutputStream();
        var console = new MarketplaceConsole(application.customers(), application.catalog(), application.orders(), application.notifications(), new PrintStream(bytes, true, StandardCharsets.UTF_8));
        console.execute("customer register \"Ada Lovelace\" ada@example.com");
        console.execute("product add \"Keyboard\" 10 USD 2");
        console.execute("order place customer-1 product-1:1");
        Assertions.assertEquals(1, application.orders().list().size());
        Assertions.assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("order-1"), "Console output should contain order id");
    }

    @Test
    void mapsBusinessErrorsToReadableOutput() {
        var application = ModularApplication.inMemory(new FixedTimeProvider(Instant.EPOCH));
        var bytes = new ByteArrayOutputStream();
        var console = new MarketplaceConsole(application.customers(), application.catalog(), application.orders(), application.notifications(), new PrintStream(bytes, true, StandardCharsets.UTF_8));
        console.execute("order place missing product-1:1");
        Assertions.assertTrue(bytes.toString(StandardCharsets.UTF_8).startsWith("ERROR:"), "Expected readable error");
    }
}
