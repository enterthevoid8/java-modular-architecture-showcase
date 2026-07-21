package dev.modular.showcase.architecture;

import dev.modular.showcase.testsupport.Assertions;
import dev.modular.showcase.testsupport.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ModuleBoundaryTest {
    private static final Path MAIN = Path.of("src/main/java");
    private static final Pattern IMPORT = Pattern.compile("^import\\s+([\\w.]+);", Pattern.MULTILINE);

    @Test
    void sharedCodeDoesNotDependOnFeatures() throws IOException {
        List<String> violations = new ArrayList<>();
        forEachJava(MAIN.resolve("dev/modular/showcase/shared"), source -> {
            for (String imported : imports(source.content())) {
                if (imported.startsWith("dev.modular.showcase.modules.")) {
                    violations.add(source.path() + " imports " + imported);
                }
            }
        });
        Assertions.assertTrue(violations.isEmpty(), String.join("\n", violations));
    }

    @Test
    void featuresUseOnlyOtherFeaturesPublicApis() throws IOException {
        Path modules = MAIN.resolve("dev/modular/showcase/modules");
        List<String> violations = new ArrayList<>();
        forEachJava(modules, source -> {
            String owner = moduleName(source.path());
            for (String imported : imports(source.content())) {
                String marker = "dev.modular.showcase.modules.";
                if (!imported.startsWith(marker)) {
                    continue;
                }
                String target = imported.substring(marker.length()).split("\\.")[0];
                if (!target.equals(owner) && !imported.startsWith(marker + target + ".api.")) {
                    violations.add(source.path() + " crosses into " + imported);
                }
            }
        });
        Assertions.assertTrue(violations.isEmpty(), String.join("\n", violations));
    }

    @Test
    void presentationDependsOnlyOnPublicContractsAndSharedCode() throws IOException {
        Path presentation = MAIN.resolve("dev/modular/showcase/presentation");
        List<String> violations = new ArrayList<>();
        forEachJava(presentation, source -> {
            for (String imported : imports(source.content())) {
                if (imported.contains(".internal.") || imported.matches("dev\\.modular\\.showcase\\.modules\\.[^.]+\\.[A-Z].*")) {
                    violations.add(source.path() + " imports non-public module surface " + imported);
                }
            }
        });
        Assertions.assertTrue(violations.isEmpty(), String.join("\n", violations));
    }

    @Test
    void featureDomainsDoNotDependOnApplicationOrInfrastructure() throws IOException {
        Path modules = MAIN.resolve("dev/modular/showcase/modules");
        List<String> violations = new ArrayList<>();
        forEachJava(modules, source -> {
            if (!source.path().toString().contains("/internal/domain/")) {
                return;
            }
            for (String imported : imports(source.content())) {
                if (imported.contains(".internal.application.") || imported.contains(".internal.infrastructure.")
                        || imported.contains(".presentation.") || imported.contains(".bootstrap.")) {
                    violations.add(source.path() + " imports " + imported);
                }
            }
        });
        Assertions.assertTrue(violations.isEmpty(), String.join("\n", violations));
    }


    @Test
    void publicApisDoNotDependOnInternalImplementations() throws IOException {
        Path modules = MAIN.resolve("dev/modular/showcase/modules");
        List<String> violations = new ArrayList<>();
        forEachJava(modules, source -> {
            String normalized = source.path().toString().replace('\\', '/');
            if (!normalized.contains("/api/")) {
                return;
            }
            for (String imported : imports(source.content())) {
                if (imported.contains(".internal.")) {
                    violations.add(source.path() + " exposes dependency on " + imported);
                }
            }
        });
        Assertions.assertTrue(violations.isEmpty(), String.join("\n", violations));
    }

    @Test
    void platformCodeIsBusinessFeatureAgnostic() throws IOException {
        Path platform = MAIN.resolve("dev/modular/showcase/platform");
        List<String> violations = new ArrayList<>();
        forEachJava(platform, source -> {
            for (String imported : imports(source.content())) {
                if (imported.startsWith("dev.modular.showcase.modules.")) {
                    violations.add(source.path() + " imports " + imported);
                }
            }
        });
        Assertions.assertTrue(violations.isEmpty(), String.join("\n", violations));
    }

    @Test
    void internalPackagesStayHiddenFromOtherFeatures() throws IOException {
        Path modules = MAIN.resolve("dev/modular/showcase/modules");
        List<String> violations = new ArrayList<>();
        forEachJava(modules, source -> {
            String owner = moduleName(source.path());
            for (String imported : imports(source.content())) {
                if (imported.contains(".internal.")) {
                    String target = imported.substring("dev.modular.showcase.modules.".length()).split("\\.")[0];
                    if (!target.equals(owner)) {
                        violations.add(source.path() + " imports internal implementation " + imported);
                    }
                }
            }
        });
        Assertions.assertTrue(violations.isEmpty(), String.join("\n", violations));
    }

    private static String moduleName(Path path) {
        String normalized = path.toString().replace('\\', '/');
        String marker = "/modules/";
        int start = normalized.indexOf(marker) + marker.length();
        return normalized.substring(start).split("/")[0];
    }

    private static List<String> imports(String source) {
        List<String> values = new ArrayList<>();
        Matcher matcher = IMPORT.matcher(source);
        while (matcher.find()) {
            values.add(matcher.group(1));
        }
        return values;
    }

    private static void forEachJava(Path root, SourceConsumer consumer) throws IOException {
        try (var paths = Files.walk(root)) {
            for (Path path : paths.filter(candidate -> candidate.toString().endsWith(".java")).toList()) {
                consumer.accept(new Source(path, Files.readString(path)));
            }
        }
    }

    private record Source(Path path, String content) {
    }

    @FunctionalInterface
    private interface SourceConsumer {
        void accept(Source source);
    }
}
