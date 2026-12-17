package dk.mathmagicians.archie.atlassian;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/// What a push keeps of a page. An element Confluence holds stays as Confluence holds it, with its
/// ids and its widths, where a pull reads from it what the file says: a push writes the elements
/// that differ, and no other.
final class Kept {

    private static final String MACRO = "<ac:structured-macro";
    private static final String EXPAND = "ac:name=\"expand\"";
    private static final String BODY = "<ac:rich-text-body>";
    private static final String BODY_END = "</ac:rich-text-body>";
    private static final String CDATA = "<![CDATA[";
    private static final String CDATA_END = "]]>";

    /// a comment a colleague put on words of the page, around those words
    private static final Pattern COMMENTED =
            Pattern.compile(
                    "<ac:inline-comment-marker ac:ref=\"[^\"]*\">([^<]+)"
                            + "</ac:inline-comment-marker>");

    /// what the two ends of a fold say: its body stands between them, a part each
    private static final String OPENS = "fold: ";

    private static final String CLOSES = "fold ends";

    /// A part of a page: its storage format, what a pull reads from it without and with the day it
    /// was updated, and how the id of its macro opens where it is a drawing with its file.
    private record Part(String text, String says, String dated, String drawnFrom) {

        /// The two as one part that says what the one that says something does: an element that
        /// says nothing goes where its neighbour goes.
        Part with(Part next) {
            return new Part(
                    text + "\n" + next.text,
                    says.isEmpty() ? next.says : says,
                    (dated + " " + next.dated).strip(),
                    drawnFrom.isEmpty() ? next.drawnFrom : drawnFrom);
        }

        /// A drawing with its file is the one of the page where the page was drawn from that file.
        boolean saysWhat(Part held) {
            return says.equals(held.says) && held.text.contains(drawnFrom);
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
                commented(gone, texts, gap, g);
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
        commented(gone, texts, gap, texts.length);
        StringBuilder written = new StringBuilder();
        for (int at = 0; at < given.size(); at++) {
            Part stayed = stays[at];
            if (stayed != null && stayed.dated.equals(given.get(at).dated)) {
                texts[at] = stayed.text;
            } else if (stayed != null) {
                commented(List.of(stayed), texts, at, at + 1);
            }
            written.append(texts[at]).append('\n');
        }
        return written.toString();
    }

    /// Puts each comment of the parts that go on its words in the parts written in their place,
    /// `texts` from `from` to `to`: the words it was put on, counted from the start of its part. A
    /// comment whose words are not written goes with them.
    private static void commented(List<Part> gone, String[] texts, int from, int to) {
        for (Part part : gone) {
            Matcher comment = COMMENTED.matcher(part.text);
            while (comment.find()) {
                String words = comment.group(1);
                int before = 0;
                for (int place : places(part.text, words)) {
                    before += place < comment.start(1) ? 1 : 0;
                }
                for (int at = from; at < to; at++) {
                    List<Integer> places = places(texts[at], words);
                    if (!texts[at].startsWith(Push.DRAWING) && places.size() > before) {
                        int place = places.get(before);
                        texts[at] =
                                texts[at].substring(0, place)
                                        + comment.group()
                                        + texts[at].substring(place + words.length());
                        break;
                    }
                }
            }
        }
    }

    /// Where the words stand in what a storage format says, outside its tags.
    private static List<Integer> places(String storage, String words) {
        List<Integer> places = new ArrayList<>();
        int at = 0;
        while (at < storage.length()) {
            int tag = storage.indexOf('<', at);
            int said = tag < 0 ? storage.length() : tag;
            int found = storage.indexOf(words, at);
            while (found >= 0 && found + words.length() <= said) {
                places.add(found);
                found = storage.indexOf(words, found + 1);
            }
            if (tag < 0) {
                break;
            }
            boolean code = storage.startsWith(CDATA, tag);
            int closed = storage.indexOf(code ? CDATA_END : ">", tag);
            at = closed < 0 ? storage.length() : closed + (code ? CDATA_END.length() : 1);
        }
        return places;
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
            if (next.says.isEmpty()) {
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
        int at = 0;
        while (at < storage.length()) {
            if (Character.isWhitespace(storage.charAt(at))) {
                at++;
                continue;
            }
            int end;
            if (storage.startsWith(Push.DRAWING, at)) {
                end = storage.indexOf('\n', at);
                end = end < 0 ? storage.length() : end;
                parts.add(drawing(storage.substring(at, end)));
            } else if (storage.charAt(at) != '<') {
                end = storage.indexOf('<', at);
                end = end < 0 ? storage.length() : end;
                parts.add(element(storage.substring(at, end).strip()));
            } else {
                end = end(storage, at);
                fold(storage.substring(at, end), parts);
            }
            at = end;
        }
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
                OPENS + said(FromStorage.of(opens + closes, Map.of(), List.of(), "", sizes));
        parts.add(new Part(opens, titled, titled, ""));
        split(element.substring(body + BODY.length(), bodyEnd), parts);
        parts.add(new Part(closes, CLOSES, CLOSES, ""));
    }

    private Part element(String text) {
        return new Part(
                text,
                said(FromStorage.of(text, Map.of(), List.of(), "", sizes)),
                said(FromStorage.dated(text, sizes)),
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
        return new Part(line, fence, fence, named.length > 2 ? Push.drawnFrom(named[2]) : "");
    }

    /// What a pull reads, without the way its lines are broken.
    private static String said(String markdown) {
        return markdown.replaceAll("\\s+", " ").strip();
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
