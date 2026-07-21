package dev.modular.showcase.testsupport;

import dev.modular.showcase.architecture.ModuleBoundaryTest;
import dev.modular.showcase.integration.EndToEndTest;
import dev.modular.showcase.modules.catalog.CatalogModuleTest;
import dev.modular.showcase.modules.customers.CustomersModuleTest;
import dev.modular.showcase.modules.notifications.NotificationsModuleTest;
import dev.modular.showcase.modules.ordering.OrderingModuleTest;
import dev.modular.showcase.presentation.MarketplaceConsoleTest;
import dev.modular.showcase.shared.MoneyTest;
import dev.modular.showcase.shared.TextUtilitiesTest;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class TestLauncher {
    private TestLauncher() {
    }

    public static void main(String[] args) throws Exception {
        String filter = args.length == 0 ? "" : args[0].toLowerCase();
        List<Class<?>> classes = List.of(
                MoneyTest.class,
                TextUtilitiesTest.class,
                CustomersModuleTest.class,
                CatalogModuleTest.class,
                OrderingModuleTest.class,
                NotificationsModuleTest.class,
                MarketplaceConsoleTest.class,
                EndToEndTest.class,
                ModuleBoundaryTest.class
        );
        int passed = 0;
        List<String> failures = new ArrayList<>();
        for (Class<?> type : classes) {
            if (!filter.isEmpty() && !type.getName().toLowerCase().contains(filter)) {
                continue;
            }
            Object instance = type.getDeclaredConstructor().newInstance();
            for (Method method : type.getDeclaredMethods()) {
                if (!method.isAnnotationPresent(Test.class)) {
                    continue;
                }
                String name = type.getSimpleName() + "." + method.getName();
                try {
                    method.setAccessible(true);
                    method.invoke(instance);
                    passed++;
                    System.out.println("PASS " + name);
                } catch (InvocationTargetException invocation) {
                    Throwable cause = invocation.getCause();
                    failures.add(name + ": " + cause);
                    System.out.println("FAIL " + name + " -> " + cause);
                }
            }
        }
        System.out.println("\nResult: " + passed + " passed, " + failures.size() + " failed, " + (passed + failures.size()) + " total");
        if (!failures.isEmpty()) {
            failures.forEach(System.out::println);
            System.exit(1);
        }
    }
}
