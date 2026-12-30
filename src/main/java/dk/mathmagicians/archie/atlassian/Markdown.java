package dk.mathmagicians.archie.atlassian;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/// The Markdown a page and an issue are written in, as both renderers read it: what a link, a
/// heading, an item, and a row of a table look like.
public final class Markdown {

    /// A link: its words hold a pair of square brackets, as a numbered note does, and are never one
    /// pair alone, which is a name in double brackets.
    static final Pattern LINK =
            Pattern.compile(
                    "\\[(?!\\[[^\\[\\]]*\\]\\])(?:\\[[^\\[\\]]*\\](?!\\()|[^\\]])+\\]\\([^)]+\\)");

    static final Pattern BOLD = Pattern.compile("\\*\\*[^*]+\\*\\*");
    static final Pattern HEADING = Pattern.compile("^#+ .*");
    static final Pattern ITEM = Pattern.compile("^ *(-|[0-9]+\\.) .*");

    /// the row under the head of a table, `|---|---|`, read without its outer bars
    static final Pattern SEPARATOR = Pattern.compile("^[-:| ]+$");

    public static final String FENCE = "```";
    public static final String BAR = "|";

    /// the mark of a heading under the title
    public static final String HEADING_MARK = "## ";

    /// a name in double brackets, a link to the page of that name
    static final String IN_BRACKETS = "[[%s]]";

    /// a fold, as a browser folds it: its first and its last line, and the line of its title
    static final String FOLD = "<details>";

    static final String FOLD_END = "</details>";
    static final String SUMMARY = "<summary>%s</summary>";
    static final Pattern SUMMARY_OF = Pattern.compile("^<summary>(.*)</summary>$");

    /// an anchor, the place of a page a link leads to, as a browser reads one
    static final String ANCHOR = "<a name=\"%s\"></a>";

    /// before the name of an anchor, where a link leads to one
    static final String AT_ANCHOR = "#";

    /// an anchor as a file places it: its name is the first group
    static final Pattern PLACED = anchor(ANCHOR);

    /// what a line holds whole: a link, with an image, and an anchor
    private static final Pattern WHOLE = Pattern.compile(LINK.pattern() + "|" + PLACED.pattern());

    /// stands in for a space of what a line holds whole, while a paragraph is broken into lines
    private static final String HELD_SPACE = "\u001d";

    /// the marks a link cannot hold in the title of a page, each with what an address writes in its
    /// place: the percent first, which opens each of them
    private static final String[][] AS_AN_ADDRESS = {
        {"%", "%25"}, {")", "%29"}, {AT_ANCHOR, "%23"}, {"/", "%2F"}
    };

    /// what a line of a quote opens with; alone on a line, the quote goes on over an empty line
    static final String QUOTE = ">";

    static final String QUOTED = QUOTE + " ";

    /// the backslashes before a mark: the first makes text of the mark, as GitHub shows it
    private static final String AS_TEXT = "(\\\\*)";

    /// a word that opens a block where it opens a line, in three parts: what stands before the
    /// backslashes, the backslashes, and the mark. The mark of an item, of a heading, and of a
    /// quote, what opens with a bar, and what opens with a fence; and the number of an item, whose
    /// backslashes stand before its dot
    private static final List<Pattern> OPENS_A_BLOCK =
            List.of(
                    Pattern.compile(
                            "()" + AS_TEXT + "(-|#+|" + QUOTE + "|\\" + BAR + ".*|" + FENCE
                                    + ".*)"),
                    Pattern.compile("([0-9]+)" + AS_TEXT + "(\\.)"));

    public static final String COMMENT_OPENS = "<!--";
    public static final String COMMENT_CLOSES = "-->";

    /// the language of a fence that holds Mermaid, which Kroki draws by the same name
    public static final String MERMAID = "mermaid";

    /// a run of spaces and line breaks, as a pattern
    private static final String SPACES = "\\s+";

    private static final char CODE = '`';

    /// the marks around a block edited in its file and in Confluence, as git writes them: the
    /// file's lines after the first, the page's after the second
    static final String OURS_MARK = "<<<<<<< " + Pull.OURS;

    static final String BETWEEN_MARK = "=======";
    static final String THEIRS_MARK = ">>>>>>> " + Pull.THEIRS;
    private static final Pattern CLOSING_COMMENT = Pattern.compile("^[ \\t]*<!--[ \\t]*/");

    /// makes text of the mark it stands before
    private static final String ESCAPE = "\\";

    /// a bar a cell holds, as a row writes it
    private static final String BAR_OF_A_CELL = ESCAPE + BAR;

    /// stands in for `\|`, a bar a cell holds, while a row is split at its bars
    static final String ESCAPED_BAR = "\u001c";

    private static final Pattern BLANK = Pattern.compile("^[ \\t]*$");
    private static final Pattern WEB = Pattern.compile("^https?:.*");
    private static final Pattern NOT_OF_A_LANGUAGE = Pattern.compile("[^A-Za-z0-9]");
    private static final Pattern OUTER_SPACE = Pattern.compile("^[ \\t]+|[ \\t]+$");
    private static final Pattern OPENING_BAR = Pattern.compile("^\\| ?");
    private static final Pattern CLOSING_BAR = Pattern.compile(" ?\\|[ \\t]*$");
    private static final Pattern BULLET = Pattern.compile("^- ");
    private static final Pattern NUMBER = Pattern.compile("^[0-9]+\\. ");

    private Markdown() {}

    static boolean blank(String line) {
        return BLANK.matcher(line).matches();
    }

    /// Whether the line is one of a quote: the mark alone, or the mark and what the line says.
    static boolean quoted(String line) {
        return line.equals(QUOTE) || line.startsWith(QUOTED);
    }

    /// The line of a quote as it reads without its mark.
    static String unquoted(String line) {
        return line.length() < QUOTED.length() ? "" : line.substring(QUOTED.length());
    }

    /// The line as one of a quote: behind the mark, which stands alone where the line is empty.
    static String inQuote(String line) {
        return line.isEmpty() ? QUOTE : QUOTED + line;
    }

    /// An anchor as a pattern, its name the first group: of the line as it is typed, or as a
    /// renderer holds it.
    static Pattern anchor(String written) {
        return Pattern.compile(Pattern.quote(written).replace("%s", "\\E([^\"]+)\\Q"));
    }

    /// Where a link leads: what stands between its round brackets.
    static String leadsTo(String link) {
        return link.substring(link.indexOf("](") + 2, link.length() - 1);
    }

    /// What a link names before its anchor: the file of a page, its title, or nothing for the page
    /// that links. null where the link leads to no anchor.
    static String namedIn(String leadsTo) {
        int at = leadsTo.indexOf(AT_ANCHOR);
        return at < 0 ? null : leadsTo.substring(0, at);
    }

    /// The anchor a link leads to.
    static String anchorIn(String leadsTo) {
        return leadsTo.substring(leadsTo.indexOf(AT_ANCHOR) + 1);
    }

    /// The title of a page as a link names it, before its anchor: each mark of [#AS_AN_ADDRESS] as
    /// an address writes it, so the link ends at its own bracket, splits at its own anchor, and is
    /// no path.
    static String asALinkNamesIt(String title) {
        String named = title;
        for (String[] mark : AS_AN_ADDRESS) {
            named = named.replace(mark[0], mark[1]);
        }
        return named;
    }

    /// The title a link names a page by, as the page has it.
    static String asThePageHasIt(String named) {
        String title = named;
        for (int at = AS_AN_ADDRESS.length - 1; at >= 0; at--) {
            title = title.replace(AS_AN_ADDRESS[at][1], AS_AN_ADDRESS[at][0]);
        }
        return title;
    }

    /// The words a paragraph is broken into lines at: a link, an image, and an anchor are one word
    /// each, with what stands against them.
    static List<String> wordsToBreakAt(String paragraph) {
        String held =
                WHOLE.matcher(paragraph)
                        .replaceAll(
                                whole ->
                                        Matcher.quoteReplacement(
                                                whole.group().replace(" ", HELD_SPACE)));
        List<String> words = new ArrayList<>();
        for (String word : wordsOf(held)) {
            words.add(word.replace(HELD_SPACE, " "));
        }
        return words;
    }

    /// Whether a word that opens a line holds the mark of a block there, an item, a heading, a
    /// quote, a row, or a fence: as the mark, or as text behind a backslash.
    static boolean opensABlock(String word) {
        return marked(word) != null;
    }

    /// The word in its three parts where it opens a line with the mark of a block, or else null.
    private static Matcher marked(String word) {
        for (Pattern mark : OPENS_A_BLOCK) {
            Matcher marked = mark.matcher(word);
            if (marked.matches()) {
                return marked;
            }
        }
        return null;
    }

    /// The word a paragraph opens with, as a file writes it: with a backslash before the mark of a
    /// block, so the line stays the paragraph it is.
    static String asText(String word) {
        Matcher marked = marked(word);
        return marked == null ? word : marked.group(1) + ESCAPE + marked.group(2) + marked.group(3);
    }

    /// The line of a paragraph as its page shows it: without the backslash that makes text of the
    /// mark it opens with.
    static String shown(String line) {
        int ends = line.indexOf(' ');
        String word = ends < 0 ? line : line.substring(0, ends);
        Matcher marked = marked(word);
        return marked == null || marked.group(2).isEmpty()
                ? line
                : marked.group(1)
                        + marked.group(2).substring(ESCAPE.length())
                        + marked.group(3)
                        + line.substring(word.length());
    }

    /// What each line says as text, a line each: nothing of the header, of a fence, and of a
    /// comment, and a line without its `code`. A line of a quote is read without its mark.
    static List<String> text(List<String> lines) {
        List<String> text = new ArrayList<>();
        int body = Pages.body(lines);
        boolean inFence = false;
        for (Line line : read(lines)) {
            String shown = text.size() < body || !line.isShown() ? "" : line.shown();
            shown = quoted(shown) ? unquoted(shown) : shown;
            boolean fence = shown.startsWith(FENCE);
            inFence ^= fence;
            text.add(inFence || fence ? "" : withoutCode(shown));
        }
        return text;
    }

    private static String withoutCode(String line) {
        String[] parts = line.split(String.valueOf(CODE), -1);
        StringBuilder text = new StringBuilder();
        for (int at = 0; at < parts.length; at += 2) {
            text.append(parts[at]).append(' ');
        }
        return text.toString();
    }

    /// The lines a reader of the Markdown is shown: without its comments, `<!-- -->`. A line that
    /// held a comment and nothing else is left out, as if it was never written. The header, a
    /// fence, and `code` keep what they hold.
    static List<String> shown(List<String> lines) {
        return read(lines).stream().filter(Line::isShown).map(Line::shown).toList();
    }

    /// A line as it is written, as a reader is shown it, and the comments it holds. A line that
    /// held a comment and nothing else is shown as nothing, null.
    private record Line(String written, String shown, String comments) {

        boolean isShown() {
            return shown != null;
        }

        /// The comment of a line of its own closes what one before it opened, as `<!-- /nugget
        /// -->`.
        boolean closes() {
            return CLOSING_COMMENT.matcher(written).find();
        }

        boolean isShownAs(String line) {
            return isShown() && shown.stripTrailing().equals(line.stripTrailing());
        }
    }

    private static List<Line> read(List<String> lines) {
        List<Line> read = new ArrayList<>();
        int body = Pages.body(lines);
        boolean inFence = false;
        boolean inComment = false;
        for (int number = 0; number < lines.size(); number++) {
            String line = lines.get(number);
            if (number < body) {
                read.add(new Line(line, line, ""));
                continue;
            }
            if (!inComment && line.startsWith(FENCE)) {
                inFence = !inFence;
                read.add(new Line(line, line, ""));
                continue;
            }
            if (inFence) {
                read.add(new Line(line, line, ""));
                continue;
            }
            StringBuilder kept = new StringBuilder();
            StringBuilder comments = new StringBuilder();
            boolean commented = inComment;
            boolean inCode = false;
            int at = 0;
            while (at < line.length()) {
                if (inComment) {
                    int closes = line.indexOf(COMMENT_CLOSES, at);
                    inComment = closes < 0;
                    int end = inComment ? line.length() : closes + COMMENT_CLOSES.length();
                    comments.append(line, at, end);
                    at = end;
                } else if (!inCode && line.startsWith(COMMENT_OPENS, at)) {
                    inComment = true;
                    commented = true;
                    comments.append(COMMENT_OPENS);
                    at += COMMENT_OPENS.length();
                } else {
                    inCode ^= line.charAt(at) == CODE;
                    kept.append(line.charAt(at++));
                }
            }
            boolean shown = !commented || !blank(kept.toString());
            read.add(new Line(line, shown ? kept.toString() : null, comments.toString()));
        }
        return read;
    }

    /// The lines of a page as they are pulled, with the comments its file holds: a page never holds
    /// one. A line the page still has is the line of the file. A comment on a line of its own stays
    /// before the line it stood before, and one that closes after the line it stood after. Where
    /// the text between was edited, the comments stay around the new text, and a comment within a
    /// line that is gone stands on a line of its own after it.
    static List<String> withTheCommentsOf(List<String> file, List<String> pulled) {
        List<Line> ours = read(file).subList(Pages.body(file), file.size());
        int[][] common = common(ours, pulled);
        List<String> kept = new ArrayList<>();
        List<String> before = new ArrayList<>();
        List<String> after = new ArrayList<>();
        boolean edited = false;
        int our = 0;
        int their = 0;
        while (our < ours.size() || their < pulled.size()) {
            Line line = our < ours.size() ? ours.get(our) : null;
            if (line != null && !line.isShown()) {
                if (edited) {
                    after.add(line.written());
                } else if (line.closes()) {
                    kept.add(line.written());
                } else {
                    before.add(line.written());
                }
                our++;
            } else if (line != null && their < pulled.size() && line.isShownAs(pulled.get(their))) {
                move(before, kept);
                move(after, kept);
                edited = false;
                kept.add(line.written());
                our++;
                their++;
            } else if (line == null
                    || (their < pulled.size() && common[our][their + 1] > common[our + 1][their])) {
                kept.add(pulled.get(their++));
            } else {
                move(before, kept);
                if (!blank(line.comments())) {
                    after.add(line.comments().strip());
                }
                edited = true;
                our++;
            }
        }
        move(before, kept);
        move(after, kept);
        return kept;
    }

    /// The lines of a page as they are pulled, with each block of the file that says what a block
    /// of the page says as the file writes it: its line breaks, its links, and its comments. A
    /// block is what stands between two empty lines, and a fence and a fold are one each. `says` is
    /// what a pull reads of lines of the file once a push wrote them, null where it reads none.
    /// `unanchored` is what lines of the page say without their anchors, null where a block with an
    /// anchor is the page's: a file that holds no anchor says such a block too.
    static List<String> withTheBlocksOf(
            List<String> file,
            List<String> pulled,
            Function<List<String>, String> says,
            Function<List<String>, String> unanchored) {
        List<List<String>> ours = blocks(file);
        List<List<String>> theirs = blocks(pulled);
        List<String> written = ours.stream().map(Markdown::said).toList();
        List<String> pushed = ours.stream().map(says).toList();
        List<String> held = theirs.stream().map(Markdown::said).toList();
        List<String> bare = theirs.stream().map(unanchored).toList();
        boolean[][] same = new boolean[ours.size()][theirs.size()];
        int[][] common = new int[ours.size() + 1][theirs.size() + 1];
        for (int our = ours.size() - 1; our >= 0; our--) {
            for (int their = theirs.size() - 1; their >= 0; their--) {
                same[our][their] =
                        isOneOf(held.get(their), written.get(our), pushed.get(our))
                                || isOneOf(bare.get(their), written.get(our), pushed.get(our));
                common[our][their] =
                        same[our][their]
                                ? 1 + common[our + 1][their + 1]
                                : Math.max(common[our + 1][their], common[our][their + 1]);
            }
        }
        List<String> kept = new ArrayList<>();
        boolean asTheFileEnds = false;
        int our = 0;
        int their = 0;
        while (their < theirs.size()) {
            if (our < ours.size() && same[our][their]) {
                asTheFileEnds = our == ours.size() - 1;
                their++;
                block(ours.get(our++), kept);
            } else if ("".equals(bare.get(their))) {
                // its anchors are all it says: a file that holds none writes no block for it
                their++;
            } else if (our < ours.size() && common[our + 1][their] >= common[our][their + 1]) {
                our++;
            } else {
                asTheFileEnds = false;
                block(theirs.get(their++), kept);
            }
        }
        while (!asTheFileEnds && !kept.isEmpty() && blank(kept.get(kept.size() - 1))) {
            kept.remove(kept.size() - 1);
        }
        return kept;
    }

    /// The lines of a page as they are pulled into a file that changed too, as git merges: `base`
    /// is the page as the file last held it. A block only the page changed is the page's, a block
    /// only the file changed is the file's, and a block both changed stands between the marks.
    /// `unanchored` is what lines of the page say without their anchors, null where it says none: a
    /// block of the file that says so is one the file did not change.
    static List<String> merged(
            List<String> file,
            List<String> base,
            List<String> pulled,
            Function<List<String>, String> says,
            Function<List<String>, String> unanchored) {
        return new Merge(blocks(file), blocks(base), blocks(pulled), says, unanchored).lines();
    }

    /// Whether what a block of the page says is what a block of the file says, as it is written or
    /// as a push writes it.
    private static boolean isOneOf(String page, String written, String pushed) {
        return page != null && (page.equals(written) || page.equals(pushed));
    }

    /// The three sides of a merge, block by block: the file, the page as the file last held it, and
    /// the page as it is.
    private static final class Merge {
        private final List<List<String>> ours;
        private final List<List<String>> theirs;

        /// what a block says: of the file as it is written and as a push writes it, of the page as
        /// it was, with its anchors and without, and of the page as it is
        private final List<String> written;

        private final List<String> pushed;
        private final List<String> then;
        private final List<String> bare;
        private final List<String> held;

        /// for each block of the page as it was, the block of a side that says the same, and for
        /// each block of a side, the block it was; -1 where there is none
        private final int[] inOurs;

        private final int[] inTheirs;
        private final int[] ofOurs;
        private final int[] ofTheirs;

        Merge(
                List<List<String>> ours,
                List<List<String>> was,
                List<List<String>> theirs,
                Function<List<String>, String> says,
                Function<List<String>, String> unanchored) {
            this.ours = ours;
            this.theirs = theirs;
            written = ours.stream().map(Markdown::said).toList();
            pushed = ours.stream().map(says).toList();
            then = was.stream().map(Markdown::said).toList();
            bare = was.stream().map(unanchored).toList();
            held = theirs.stream().map(Markdown::said).toList();
            inOurs = along(then.size(), ours.size(), this::oursIsAsItWas);
            inTheirs = along(then.size(), theirs.size(), this::theirsIsAsItWas);
            ofOurs = back(inOurs, ours.size());
            ofTheirs = back(inTheirs, theirs.size());
        }

        private boolean oursSays(int our, String page) {
            return isOneOf(page, written.get(our), pushed.get(our));
        }

        /// A block of the file that says what the page said without its anchors is as it was: a
        /// file that holds no anchor took none off.
        private boolean oursIsAsItWas(int our, int at) {
            return oursSays(our, then.get(at)) || oursSays(our, bare.get(at));
        }

        /// The merged lines: a block neither side changed as the file writes it, and between two of
        /// them what the sides made of the blocks there.
        List<String> lines() {
            List<String> kept = new ArrayList<>();
            List<String> last = ours.isEmpty() ? null : ours.get(ours.size() - 1);
            boolean asTheFileEnds = false;
            int our = 0;
            int their = 0;
            int at = 0;
            while (at <= then.size()) {
                int both = at;
                while (both < then.size() && (inOurs[both] < 0 || inTheirs[both] < 0)) {
                    both++;
                }
                int ourEnd = both < then.size() ? inOurs[both] : ours.size();
                int theirEnd = both < then.size() ? inTheirs[both] : theirs.size();
                List<List<String>> settled = settled(our, ourEnd, at, both, their, theirEnd);
                if (ourEnd < ours.size()) {
                    settled.add(ours.get(ourEnd));
                }
                for (List<String> block : settled) {
                    asTheFileEnds = block == last;
                    block(block, kept);
                }
                our = ourEnd + 1;
                their = theirEnd + 1;
                at = both + 1;
            }
            while (!asTheFileEnds && !kept.isEmpty() && blank(kept.get(kept.size() - 1))) {
                kept.remove(kept.size() - 1);
            }
            return kept;
        }

        /// What the sides made of the blocks between two that neither changed. A side that changed
        /// its blocks in place gives each to the block the other side still has; where both changed
        /// a block, or both moved blocks, the two sides stand between the marks.
        private List<List<String>> settled(
                int our, int ourEnd, int at, int end, int their, int theirEnd) {
            int was = end - at;
            boolean oursInPlace = ourEnd - our == was;
            boolean theirsInPlace = theirEnd - their == was;
            List<List<String>> settled = new ArrayList<>();
            if (oursInPlace && theirsInPlace) {
                for (int block = 0; block < was; block++) {
                    settled.add(one(our + block, at + block, their + block));
                }
                return settled;
            }
            boolean both = false;
            for (int block = at; block < end; block++) {
                boolean theirsChanged =
                        theirsInPlace && !theirsIsAsItWas(their + block - at, block);
                boolean oursChanged = oursInPlace && !oursIsAsItWas(our + block - at, block);
                both |= theirsChanged && inOurs[block] < 0 || oursChanged && inTheirs[block] < 0;
            }
            if (theirsInPlace && !both) {
                for (int block = our; block < ourEnd; block++) {
                    int it = ofOurs[block];
                    boolean changed = it >= 0 && !theirsIsAsItWas(their + it - at, it);
                    settled.add(changed ? theirs.get(their + it - at) : ours.get(block));
                }
            } else if (oursInPlace && !both) {
                for (int block = their; block < theirEnd; block++) {
                    int it = ofTheirs[block];
                    settled.add(it >= 0 ? ours.get(our + it - at) : theirs.get(block));
                }
            } else if (theSame(our, ourEnd, their, theirEnd)) {
                settled.addAll(ours.subList(our, ourEnd));
            } else {
                settled.add(between(ours.subList(our, ourEnd), theirs.subList(their, theirEnd)));
            }
            return settled;
        }

        /// A block both sides have in the place of one: the side that changed it, the file's where
        /// both say the same, and both between the marks where they differ.
        private List<String> one(int our, int at, int their) {
            if (theirsIsAsItWas(their, at) || oursSays(our, held.get(their))) {
                return ours.get(our);
            }
            if (oursIsAsItWas(our, at)) {
                return theirs.get(their);
            }
            return between(ours.subList(our, our + 1), theirs.subList(their, their + 1));
        }

        private boolean theirsIsAsItWas(int their, int at) {
            return held.get(their).equals(then.get(at));
        }

        /// Whether the blocks of the file say, one by one, what the blocks of the page say.
        private boolean theSame(int our, int ourEnd, int their, int theirEnd) {
            boolean same = ourEnd - our == theirEnd - their;
            for (int block = 0; same && block < ourEnd - our; block++) {
                same = oursSays(our + block, held.get(their + block));
            }
            return same;
        }
    }

    /// For each block of a side, the block of the page as it was that says the same, and -1 where
    /// there is none: `in` the other way round.
    private static int[] back(int[] in, int side) {
        int[] of = new int[side];
        Arrays.fill(of, -1);
        for (int at = 0; at < in.length; at++) {
            if (in[at] >= 0) {
                of[in[at]] = at;
            }
        }
        return of;
    }

    /// The blocks of the file and the blocks of the page, between the marks.
    private static List<String> between(List<List<String>> ours, List<List<String>> theirs) {
        List<String> marked = new ArrayList<>(List.of(OURS_MARK));
        side(ours, marked);
        marked.add(BETWEEN_MARK);
        side(theirs, marked);
        marked.add(THEIRS_MARK);
        return marked;
    }

    /// A side of a block between the marks: its blocks, without the empty lines after the last.
    private static void side(List<List<String>> blocks, List<String> marked) {
        int from = marked.size();
        blocks.forEach(marked::addAll);
        while (marked.size() > from && blank(marked.get(marked.size() - 1))) {
            marked.remove(marked.size() - 1);
        }
    }

    /// For each block of the page as it was, the block of a side that says the same, in the order
    /// of both, and -1 where the side has none: the longest run of blocks the two have in common.
    /// `says` is whether a block of the side says what a block of the page as it was says.
    private static int[] along(int was, int side, BiPredicate<Integer, Integer> says) {
        int[][] common = new int[was + 1][side + 1];
        for (int at = was - 1; at >= 0; at--) {
            for (int one = side - 1; one >= 0; one--) {
                common[at][one] =
                        says.test(one, at)
                                ? 1 + common[at + 1][one + 1]
                                : Math.max(common[at + 1][one], common[at][one + 1]);
            }
        }
        int[] found = new int[was];
        int at = 0;
        int one = 0;
        while (at < was) {
            if (one < side && says.test(one, at)) {
                found[at++] = one++;
            } else if (one < side && common[at][one + 1] > common[at + 1][one]) {
                one++;
            } else {
                found[at++] = -1;
            }
        }
        return found;
    }

    /// Whether a pull left a mark in the lines: a block is still to be settled.
    static boolean marked(List<String> lines) {
        return lines.contains(OURS_MARK) || lines.contains(THEIRS_MARK);
    }

    /// A block after the ones that are kept, an empty line between them.
    private static void block(List<String> block, List<String> kept) {
        if (!kept.isEmpty() && !blank(kept.get(kept.size() - 1))) {
            kept.add("");
        }
        kept.addAll(block);
    }

    /// The blocks of the lines, each with the empty lines after it. A block that shows nothing, a
    /// comment on lines of its own, goes with the block after it, and the last one with the block
    /// before it.
    private static List<List<String>> blocks(List<String> lines) {
        List<List<String>> blocks = new ArrayList<>();
        List<String> block = new ArrayList<>();
        boolean inFence = false;
        int folds = 0;
        boolean ended = false;
        for (String line : lines) {
            if (ended && !blank(line) && !said(block).isEmpty()) {
                blocks.add(block);
                block = new ArrayList<>();
            }
            ended = false;
            block.add(line);
            if (line.startsWith(FENCE)) {
                inFence = !inFence;
            } else if (!inFence && line.equals(FOLD)) {
                folds++;
            } else if (!inFence && line.equals(FOLD_END)) {
                folds = Math.max(0, folds - 1);
            } else if (!inFence && folds == 0 && blank(line)) {
                ended = true;
            }
        }
        if (said(block).isEmpty() && !blocks.isEmpty()) {
            blocks.get(blocks.size() - 1).addAll(block);
        } else if (!block.isEmpty()) {
            blocks.add(block);
        }
        return blocks;
    }

    /// What lines show a reader, without their comments and the way they are broken.
    static String said(List<String> lines) {
        return onOneLine(String.join(" ", shown(lines)));
    }

    /// A text without the way its lines are broken: every run of spaces is one space.
    static String onOneLine(String text) {
        return text.replaceAll(SPACES, " ").strip();
    }

    /// The words of a line.
    static String[] wordsOf(String line) {
        return line.strip().split(SPACES);
    }

    private static void move(List<String> comments, List<String> kept) {
        kept.addAll(comments);
        comments.clear();
    }

    /// How many lines the file and the page have in common from a line of each on, in their order.
    private static int[][] common(List<Line> ours, List<String> pulled) {
        int[][] common = new int[ours.size() + 1][pulled.size() + 1];
        for (int our = ours.size() - 1; our >= 0; our--) {
            for (int their = pulled.size() - 1; their >= 0; their--) {
                Line line = ours.get(our);
                if (!line.isShown()) {
                    common[our][their] = common[our + 1][their];
                } else if (line.isShownAs(pulled.get(their))) {
                    common[our][their] = 1 + common[our + 1][their + 1];
                } else {
                    common[our][their] = Math.max(common[our + 1][their], common[our][their + 1]);
                }
            }
        }
        return common;
    }

    /// An address of the web, and no file of the repository.
    static boolean web(String path) {
        return WEB.matcher(path).matches();
    }

    /// The language a fence names, after its three backticks.
    static String language(String named) {
        return NOT_OF_A_LANGUAGE.matcher(named).replaceAll("");
    }

    /// What a cell holds as a row writes it: each bar of it as `\|`.
    static String inACell(String holds) {
        return holds.replace(BAR, BAR_OF_A_CELL);
    }

    /// A row of a table without its outer bars, each `\|` of a cell as [#ESCAPED_BAR].
    static String row(String written) {
        String escaped = written.replace(BAR_OF_A_CELL, ESCAPED_BAR);
        return CLOSING_BAR.matcher(OPENING_BAR.matcher(escaped).replaceFirst("")).replaceFirst("");
    }

    /// A cell of a row without the space around it, each [#ESCAPED_BAR] as the bar a cell shows.
    static String cell(String written, String bar) {
        return OUTER_SPACE.matcher(written).replaceAll("").replace(ESCAPED_BAR, bar);
    }

    /// An item of a list without its bullet.
    static String bulleted(String item) {
        return BULLET.matcher(item).replaceFirst("");
    }

    /// An item of a list without its number.
    static String numbered(String item) {
        return NUMBER.matcher(item).replaceFirst("");
    }
}
