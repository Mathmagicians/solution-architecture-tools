package dk.mathmagicians.archie;

/// How a case of a test with parameters is named in a report, in the words JUnit reads.
public final class Cases {

    /// a case is named by its first argument: the rule it proves
    public static final String BY_ITS_RULE = "{0}";

    /// a case is named by its first two arguments: a file, and what it holds
    public static final String BY_ITS_FIRST_TWO = "{0}: {1}";

    private Cases() {}
}
