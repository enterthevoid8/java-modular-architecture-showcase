package dev.modular.showcase.shared;

import dev.modular.showcase.shared.text.CommandTokenizer;
import dev.modular.showcase.testsupport.Assertions;
import dev.modular.showcase.testsupport.Test;

import java.util.List;

public final class TextUtilitiesTest {
    @Test
    void tokenizesQuotedArguments() {
        Assertions.assertEquals(List.of("product", "add", "Mechanical Keyboard", "99.90"),
                CommandTokenizer.tokenize("product add \"Mechanical Keyboard\" 99.90"));
    }

    @Test
    void rejectsUnclosedQuotes() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> CommandTokenizer.tokenize("product \"broken"));
    }
}
