package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.atlassian.Storage.Name;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/// What a push keeps of a page. An element Confluence holds stays as Confluence holds it, with its
/// ids and its widths, where a pull reads from it what the file says: a push writes the elements
/// that differ, and no other. An anchor the file does not hold is no difference, and where its
/// element is written, it goes to the element written in its place.
final class Kept {

    private static final String MACRO = "<ac:structured-macro";
    private static final String EXPAND = "ac:name=\"expand\"";
    static final String BODY = "<ac:rich-text-body>";
    static final String BODY_END = "</ac:rich-text-body>";
    static final String CDATA = "<![CDATA[";
    static final String CDATA_END = "]]>";

    /// a comment a colleague put on words of the page, around those words
    private static final Pattern COMMENTED =
            Pattern.compile(
                    "<ac:inline-comment-marker ac:ref=\"[^\"]*\">([^<]+)"
                            + "</ac:inline-comment-marker>");

    /// a link to an anchor a colleague made, around the words it shows
    private static final Pattern TO_AN_ANCHOR =
            Pattern.compile(
                    "<ac:link ac:anchor=\"[^\"]*\"[^>]*>(?:<ri:page [^>]*/>)?<ac:link-body>([^<]+)"
                            + "</ac:link-body></ac:link>");

    /// how a link opens, and how it closes
    private static final String LINK = "<ac:link";

    private static final String LINK_END = "</ac:link>";

    /// how a link to an address opens, and how it closes
    private static final String WEB_LINK = "<a ";

    private static final String WEB_LINK_END = "</a>";

    /// how a parameter of a macro opens, and how it closes
    private static final String PARAMETER = "<ac:parameter";

    private static final String PARAMETER_END = "</ac:parameter>";

    /// an anchor as Confluence holds its macro, with the ids its editor wrote: its name is the
    /// first group
    private static final Pattern ANCHOR =
            Pattern.compile(
                    MACRO
                            + " ac:name=\""
                            + Name.ANCHOR
                            + "\"[^>]*>\\s*"
                            + PARAMETER
                            + " ac:name=\"\">([^<]*)"
                            + PARAMETER_END
                            + "\\s*</ac:structured-macro>");

    /// what the two ends of a fold say: its body stands between them, a part each
    private static final String OPENS = "fold: ";

    private static final String CLOSES = "fold ends";

    /// A part of a page: its storage format, what a pull reads from it without and with the day it
    /// was updated, the two as a file that holds no anchor says them, and how the id of its macro
    /// opens where it is a drawing with its file.
    private record Part(
            String text,
            String says,
            String dated,
            String unanchored,
            String unanchoredDated,
            String drawnFrom) {

        /// A part that holds no anchor and no day: it says one thing.
        static Part saying(String text, String says, String drawnFrom) {
            return new Part(text, says, says, says, says, drawnFrom);
        }

        /// The two as one part that says what both say: an element that says nothing goes where its
        /// neighbour goes.
        Part with(Part next) {
            return new Part(
                    text + "\n" + next.text,
                    both(says, next.says),
                    both(dated, next.dated),
                    both(unanchored, next.unanchored),
                    both(unanchoredDated, next.unanchoredDated),
                    drawnFrom.isEmpty() ? next.drawnFrom : drawnFrom);
        }

        private static String both(String one, String next) {
            return (one + " " + next).strip();
        }

        /// A file that holds no anchor says what the page says without its own: it takes none off
        /// the page. A drawing with its file is the one of the page where the page was drawn from
        /// that file.
        boolean saysWhat(Part held) {
            return (says.equals(held.says) || says.equals(held.unanchored))
                    && held.text.contains(drawnFrom);
        }

        /// Whether the part says what the held one says on the day the held one was updated.
        boolean isDatedAs(Part held) {
            return dated.equals(held.dated) || dated.equals(held.unanchoredDated);
        }
    }

    private final Map<String, Integer> sizes;

    private Kept(Map<String, Integer> sizes) {
        this.sizes = sizes;
    }

    /// The storage format a push writes: what the file gives, `rendered`, with each part the page
    /// holds, `live`, that says the same in its place. A page that says what the file says comes as
    /// it is, with the day it was updated; the day is written where something else is.
    static String of(String live, String rendered, Map<String, Integer> sizes) {
        Kept kept = new Kept(sizes);
        List<Part> held = kept.parts(live);
        List<Part> given = kept.parts(rendered);
        int[][] longest = new int[held.size() + 1][given.size() + 1];
        for (int h = held.size() - 1; h >= 0; h--) {
            for (int g = given.size() - 1; g >= 0; g--) {
                longest[h][g] =
                        given.get(g).saysWhat(held.get(h))
                                ? longest[h + 1][g + 1] + 1
                                : Math.max(longest[h + 1][g], longest[h][g + 1]);
            }
        }
        Part[] stays = new Part[given.size()];
        String[] texts = new String[given.size()];
        for (int at = 0; at < texts.length; at++) {
            texts[at] = given.get(at).text;
        }
        boolean changed = false;
        int h = 0;
        int g = 0;
        int gap = 0;
        List<Part> gone = new ArrayList<>();
        while (h < held.size() && g < given.size()) {
            if (given.get(g).saysWhat(held.get(h))) {
                carried(gone, texts, gap, g);
                gone.clear();
                stays[g++] = held.get(h++);
                gap = g;
            } else if (longest[h + 1][g] >= longest[h][g + 1]) {
                gone.add(held.get(h++));
                changed = true;
            } else {
                g++;
                changed = true;
            }
        }
        if (!changed && h == held.size() && g == given.size()) {
            return live;
        }
        gone.addAll(held.subList(h, held.size()));
        carried(gone, texts, gap, texts.length);
        StringBuilder written = new StringBuilder();
        for (int at = 0; at < given.size(); at++) {
            Part stayed = stays[at];
            if (stayed != null && given.get(at).isDatedAs(stayed)) {
                texts[at] = stayed.text;
            } else if (stayed != null) {
                carried(List.of(stayed), texts, at, at + 1);
            }
            written.append(texts[at]).append('\n');
        }
        return written.toString();
    }

    /// Puts what the parts that go hold and a file does not in the parts written in their place,
    /// `texts` from `from` to `to`: a comment and a link to an anchor on their words, and an anchor
    /// in its place, which is the text of the count of its part where its words are not written.
    private static void carried(List<Part> gone, String[] texts, int from, int to) {
        for (int count = 0; count < gone.size(); count++) {
            String part = gone.get(count).text;
            around(COMMENTED.matcher(part), part, texts, from, to);
            around(TO_AN_ANCHOR.matcher(part), part, texts, from, to);
            anchored(part, texts, from, to, Math.min(from + count, to - 1));
        }
    }

    /// Puts each match of a part that goes around its words in the parts written in its place: the
    /// words it was put on, counted from the start of its part. One whose words are not written
    /// goes with them, and words that stand in a link keep the link they have.
    private static void around(Matcher around, String part, String[] texts, int from, int to) {
        while (around.find()) {
            String words = around.group(1);
            int before = 0;
            for (int place : places(part, words)) {
                before += place < around.start(1) ? 1 : 0;
            }
            for (int at = from; at < to; at++) {
                List<Integer> places = places(texts[at], words);
                if (!texts[at].startsWith(Push.DRAWING) && places.size() > before) {
                    int place = places.get(before);
                    if (!around.group().startsWith(LINK) || !linked(texts[at], place)) {
                        texts[at] =
                                texts[at].substring(0, place)
                                        + around.group()
                                        + texts[at].substring(place + words.length());
                    }
                    break;
                }
            }
        }
    }

    /// Whether the place of a storage format stands in a link, of Confluence or of the web.
    private static boolean linked(String storage, int place) {
        return storage.lastIndexOf(LINK, place) > storage.lastIndexOf(LINK_END, place)
                || storage.lastIndexOf(WEB_LINK, place) > storage.lastIndexOf(WEB_LINK_END, place);
    }

    /// Puts each anchor of a part that goes in the parts written in its place, where the file
    /// places none of its name. An element that says nothing but its anchors stays whole, above or
    /// below the text written in the place of its part, `in`; an anchor of an element that says
    /// more goes to its place in what is written. Where no text is written in the place of the
    /// part, its anchors go with it.
    private static void anchored(String part, String[] texts, int from, int to, int in) {
        StringBuilder above = new StringBuilder();
        StringBuilder below = new StringBuilder();
        boolean said = false;
        for (int[] element : elements(part)) {
            String held = part.substring(element[0], element[1]);
            boolean silent = FromStorage.withoutAnchors(held, Map.of(), false).isBlank();
            StringBuilder whole = new StringBuilder();
            boolean keeps = false;
            Matcher anchor = ANCHOR.matcher(held);
            while (anchor.find()) {
                String name = anchor.group(1);
                boolean placed = Stream.of(texts).anyMatch(text -> isPlacedIn(text, name));
                if (silent) {
                    anchor.appendReplacement(
                            whole, placed ? "" : Matcher.quoteReplacement(anchor.group()));
                    keeps |= !placed;
                } else if (!placed) {
                    inItsPlace(
                            part, element[0] + anchor.start(), anchor.group(), texts, from, to, in);
                }
            }
            if (keeps && said) {
                below.append('\n').append(anchor.appendTail(whole));
            } else if (keeps) {
                above.append(anchor.appendTail(whole)).append('\n');
            }
            said |= !silent;
        }
        if (in >= from) {
            texts[in] = above + texts[in] + below;
        }
    }

    /// Puts an anchor that stood at `stood` of its part in the parts written in its place: after
    /// the words it stood after, counted from the start of its part, or else in the text `in`, at
    /// the run of text it stood at, by its count. An anchor that opened its element stands before
    /// that run, any other after the run before it.
    private static void inItsPlace(
            String part, int stood, String anchor, String[] texts, int from, int to, int in) {
        int closed = part.lastIndexOf('>', stood - 1);
        String words = part.substring(closed + 1, stood);
        long before = endsOf(part, words).stream().filter(end -> end < stood).count();
        for (int at = from; at < to; at++) {
            List<Integer> ends = endsOf(texts[at], words);
            if (!texts[at].startsWith(Push.DRAWING) && ends.size() > before) {
                texts[at] = with(texts[at], ends.get((int) before), anchor);
                return;
            }
        }
        boolean opens =
                words.isBlank()
                        && closed > 0
                        && part.charAt(closed - 1) != '/'
                        && part.charAt(part.lastIndexOf('<', closed) + 1) != '/';
        int ran = (int) runs(part).stream().filter(run -> run[1] <= stood).count();
        List<Integer> written = new ArrayList<>();
        for (int at = from; at < to; at++) {
            written.add(at == from ? in : at <= in ? at - 1 : at);
        }
        for (int at : written) {
            List<int[]> runs = runs(texts[at]);
            if (!texts[at].startsWith(Push.DRAWING) && !runs.isEmpty()) {
                int place =
                        opens || ran == 0
                                ? runs.get(Math.min(ran, runs.size() - 1))[0]
                                : runs.get(Math.min(ran, runs.size()) - 1)[1];
                texts[at] = with(texts[at], place, anchor);
                return;
            }
        }
    }

    /// The storage format with what is added at the place.
    private static String with(String storage, int place, String added) {
        return storage.substring(0, place) + added + storage.substring(place);
    }

    /// Whether the storage format places an anchor of the name.
    private static boolean isPlacedIn(String storage, String name) {
        Matcher anchor = ANCHOR.matcher(storage);
        while (anchor.find()) {
            if (anchor.group(1).equals(name)) {
                return true;
            }
        }
        return false;
    }

    /// Where a run of text of a storage format ends with the words: nowhere for no words.
    private static List<Integer> endsOf(String storage, String words) {
        List<Integer> ends = new ArrayList<>();
        for (int[] run : runs(storage)) {
            if (!words.isBlank() && storage.substring(run[0], run[1]).endsWith(words)) {
                ends.add(run[1]);
            }
        }
        return ends;
    }

    /// Where the words stand in what a storage format says, outside its tags.
    private static List<Integer> places(String storage, String words) {
        List<Integer> places = new ArrayList<>();
        for (int[] run : runs(storage)) {
            int found = storage.indexOf(words, run[0]);
            while (found >= 0 && found + words.length() <= run[1]) {
                places.add(found);
                found = storage.indexOf(words, found + 1);
            }
        }
        return places;
    }

    /// The runs of text a storage format says, outside its tags, its code, and what a parameter of
    /// a macro holds: where each opens, and where it ends.
    private static List<int[]> runs(String storage) {
        List<int[]> runs = new ArrayList<>();
        int at = 0;
        while (at < storage.length()) {
            int tag = storage.indexOf('<', at);
            int said = tag < 0 ? storage.length() : tag;
            if (!storage.substring(at, said).isBlank()) {
                runs.add(new int[] {at, said});
            }
            if (tag < 0) {
                break;
            }
            String closes = storage.startsWith(CDATA, tag) ? CDATA_END : ">";
            int closed = storage.indexOf(closes, tag);
            if (closed > 0
                    && storage.startsWith(PARAMETER, tag)
                    && storage.charAt(closed - 1) != '/') {
                closes = PARAMETER_END;
                closed = storage.indexOf(closes, tag);
            }
            at = closed < 0 ? storage.length() : closed + closes.length();
        }
        return runs;
    }

    /// The parts of a storage format, in their order: an element of the page, the two ends of a
    /// fold with the elements of its body between them, and a line that names a drawing.
    private List<Part> parts(String storage) {
        List<Part> parts = new ArrayList<>();
        split(storage, parts);
        List<Part> whole = new ArrayList<>();
        Part silent = null;
        for (Part part : parts) {
            Part next = silent == null ? part : silent.with(part);
            if (next.unanchored.isEmpty()) {
                silent = next;
            } else {
                whole.add(next);
                silent = null;
            }
        }
        if (silent != null) {
            whole.add(whole.isEmpty() ? silent : whole.remove(whole.size() - 1).with(silent));
        }
        return whole;
    }

    private void split(String storage, List<Part> parts) {
        for (int[] element : elements(storage)) {
            String text = storage.substring(element[0], element[1]);
            if (text.startsWith(Push.DRAWING)) {
                parts.add(drawing(text));
            } else if (text.charAt(0) != '<') {
                parts.add(element(text.strip()));
            } else {
                fold(text, parts);
            }
        }
    }

    /// Where each element of a storage format opens and ends, in their order: an element of the
    /// page, a line that names a drawing, and text that stands in no element.
    private static List<int[]> elements(String storage) {
        List<int[]> elements = new ArrayList<>();
        int at = 0;
        while (at < storage.length()) {
            if (Character.isWhitespace(storage.charAt(at))) {
                at++;
                continue;
            }
            int end;
            if (storage.startsWith(Push.DRAWING, at)) {
                end = storage.indexOf('\n', at);
            } else if (storage.charAt(at) != '<') {
                end = storage.indexOf('<', at);
            } else {
                end = end(storage, at);
            }
            end = end < 0 ? storage.length() : end;
            elements.add(new int[] {at, end});
            at = end;
        }
        return elements;
    }

    /// An element as its part, a fold as its two ends around the parts of its body: a line of the
    /// body that changes is written alone, and the fold keeps its width.
    private void fold(String element, List<Part> parts) {
        int body = element.indexOf(BODY);
        int bodyEnd = element.lastIndexOf(BODY_END);
        if (!element.startsWith(MACRO)
                || !element.substring(0, element.indexOf('>')).contains(EXPAND)
                || body < 0
                || bodyEnd < body) {
            parts.add(element(element));
            return;
        }
        String opens = element.substring(0, body + BODY.length());
        String closes = element.substring(bodyEnd);
        String titled =
                OPENS
                        + said(
                                FromStorage.of(
                                        opens + closes, Map.of(), List.of(), Map.of(), "", sizes));
        parts.add(Part.saying(opens, titled, ""));
        split(element.substring(body + BODY.length(), bodyEnd), parts);
        parts.add(Part.saying(closes, CLOSES, ""));
    }

    private Part element(String text) {
        return new Part(
                text,
                said(FromStorage.of(text, Map.of(), List.of(), Map.of(), "", sizes)),
                said(FromStorage.dated(text, sizes)),
                said(FromStorage.withoutAnchors(text, sizes, false)),
                said(FromStorage.withoutAnchors(text, sizes, true)),
                "");
    }

    /// The line that names a drawing says what a pull reads from the macro of that drawing.
    private static Part drawing(String line) {
        String[] named = line.split(Push.BETWEEN);
        String fence =
                said(
                        FromStorage.DRAWIO
                                + named[1]
                                + "\n"
                                + FromStorage.DRAWN
                                + named[1]
                                + "\n"
                                + Markdown.FENCE);
        return Part.saying(line, fence, named.length > 2 ? Push.drawnFrom(named[2]) : "");
    }

    /// What a pull reads, without the way its lines are broken.
    private static String said(String markdown) {
        return Markdown.onOneLine(markdown);
    }

    /// Where the element that opens at `from` ends.
    private static int end(String storage, int from) {
        int depth = 0;
        int at = from;
        while (at < storage.length()) {
            int open = storage.indexOf('<', at);
            if (open < 0) {
                break;
            }
            if (storage.startsWith(CDATA, open)) {
                int closed = storage.indexOf(CDATA_END, open);
                if (closed < 0) {
                    break;
                }
                at = closed + CDATA_END.length();
                continue;
            }
            int close = storage.indexOf('>', open);
            if (close < 0) {
                break;
            }
            String tag = storage.substring(open + 1, close);
            if (tag.startsWith("/")) {
                depth--;
            } else if (!tag.endsWith("/")) {
                depth++;
            }
            at = close + 1;
            if (depth <= 0) {
                return at;
            }
        }
        return storage.length();
    }
}
