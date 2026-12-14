package dk.mathmagicians.archie.atlassian;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class FromStorageTest {

    private static final String IMAGE =
            "<p><ac:image ac:alt=\"A hat\"%s><ri:attachment ri:filename=\"hat.png\"/></ac:image></p>";
    private static final Map<String, Integer> SIZES = Map.of("sm", 48, "lg", 640);

    private static String pulled(String storage) {
        return FromStorage.of(
                        storage,
                        Map.of(),
                        List.of("drawings/hat.png"),
                        "https://trench.example",
                        SIZES)
                .strip();
    }

    static Stream<Arguments> anImageOfConfluenceAndItsLine() {
        return Stream.of(
                Arguments.of(
                        "an image as wide as a size comes with the name of that size",
                        " ac:width=\"48\"",
                        "![A hat](drawings/hat.png \"sm\")"),
                Arguments.of(
                        "an image without a width comes without a size",
                        "",
                        "![A hat](drawings/hat.png)"),
                Arguments.of(
                        "a width no size has takes the name of the nearest",
                        " ac:width=\"400\"",
                        "![A hat](drawings/hat.png \"lg\")"),
                Arguments.of(
                        "of two sizes as near, the smaller is taken",
                        " ac:width=\"344\"",
                        "![A hat](drawings/hat.png \"sm\")"),
                Arguments.of(
                        "a width that is no whole number comes without a size",
                        " ac:width=\"50%\"",
                        "![A hat](drawings/hat.png)"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("anImageOfConfluenceAndItsLine")
    void anImageIsPulledWithTheNameOfItsSize(String rule, String width, String line) {
        assertEquals(line, pulled(IMAGE.formatted(width)));
    }
}
