package dk.mathmagicians.archie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/// Every fact has one home, held by the build: the tool lints the repository it is built in, and a
/// test class holds no constant and types no markup.
class DryTest {

    @Test
    void theToolLintsItsOwnRepositoryAndHasNoFinding() {
        Printed err = new Printed();

        assertEquals(Archie.OK, Lint.run(TestClasses.TOP, err.stream()), err.text());
    }

    @Test
    void aTestClassHoldsNoConstantOfItsOwn() {
        nothing(TestClasses.constants());
    }

    @Test
    void aTestTypesNoMarkup() {
        nothing(TestClasses.markup());
    }

    private static void nothing(List<String> places) {
        assertTrue(places.isEmpty(), () -> String.join(System.lineSeparator(), places));
    }
}
