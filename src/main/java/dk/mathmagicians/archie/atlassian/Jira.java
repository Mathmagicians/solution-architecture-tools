package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Account;
import dk.mathmagicians.archie.Archie;
import dk.mathmagicians.archie.Refused;
import dk.mathmagicians.archie.Settings;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;

/// The commands of `archie jira`.
public final class Jira {

    public static final String COMMAND = "jira";

    /// its subcommands, as they are typed
    public static final String RENDER = Atlassian.RENDER;

    public static final String STATUS = Archie.STATUS;
    public static final String PUSH = Atlassian.PUSH;
    public static final String DIFF = Archie.DIFF;
    public static final String PULL = Atlassian.PULL;
    public static final String SHOW = "show";
    public static final String LIST = Archie.LIST;
    public static final String TYPES = "types";
    public static final String MOVE = "move";
    public static final String RETYPE = "retype";
    public static final String APPEND = "append";
    public static final String REPLACE = "replace";
    public static final String COMMENT = "comment";

    /// the example the help of the tool shows too
    public static final String EXAMPLE = "archie jira render issue.md | less";

    /// the forms of the command, as its usage answers with them and its help lists them
    private static final List<String> FORMS =
            Atlassian.forms(
                    COMMAND,
                    "archie jira status [--] [<file>]",
                    "archie jira push [--] [<file>]",
                    "archie jira show <key>",
                    "archie jira list [<JQL>]",
                    "archie jira types",
                    "archie jira move <key> <status>",
                    "archie jira retype <key> <type> [<parent key>]",
                    "archie jira append <key> <text>",
                    "archie jira replace <key> <text> <new text>",
                    "archie jira comment <key> <text>",
                    "archie jira comment <key> -- <file>");

    public static final String HELP =
            """
            Mirror the issues of Jira.

            USAGE
              %s

            SUBCOMMANDS
              render:       The description of an issue as Jira gets it, nothing sent
              status:       What a push changes, a line per issue, nothing written
              push:         The issues as the files
              diff, pull:   An issue edited in Jira, compared and into its file (not yet)
              show:         An issue of Jira: type, status, parent, components, links, summary,
                            description
              list:         The issues of the project, or of a JQL, a line per issue
              types:        The issue types of the project
              move:         An issue of Jira to another status
              retype:       An issue of Jira to another issue type, and parent
              append:       A paragraph at the end of the description of an issue of Jira
              replace:      A text of the description of an issue of Jira, replaced
              comment:      A text, or after -- the Markdown of a file, as a comment on an issue

            LETTERS
              A line of status and of push starts with a letter. Its issue:
              %s

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ %s
              $ archie jira show TRENCH-12
            """
                    .formatted(
                            Atlassian.listed(FORMS),
                            Plan.Sign.explained(Plan.Sign.CREATE, Plan.Sign.UPDATE),
                            EXAMPLE);

    /// the setting that names the folder of the issues
    public static final String ISSUES = "jira.issues";

    private static final String HOST = Confluence.HOST;
    public static final String PROJECT = "jira.project";
    static final String ANSWERS = "Jira answers at %s: the project %s has %d issue types";

    /// the account and its token, and the cloud id of the site, as `.archie` or the environment
    /// names them; the account of Confluence is the one of Jira where none is named
    public static final String USER = "JIRA_USER";

    private static final String USER_OF_CONFLUENCE = Confluence.USER;
    public static final String TOKEN = "JIRA_API_TOKEN";
    private static final String CLOUD_ID = "JIRA_CLOUD_ID";

    private static final String USAGE = Atlassian.usage(FORMS);

    private static final List<String> OF_THE_SITE =
            List.of(STATUS, PUSH, SHOW, LIST, TYPES, MOVE, RETYPE, APPEND, REPLACE, COMMENT);

    /// an issue edited in Jira is not seen yet: a push writes over it
    private static final List<String> NOT_YET = List.of(DIFF, PULL);

    private Jira() {}

    /// Runs the command the arguments name, in the folder of `archie.yaml`. Where `--` was typed,
    /// the words from `filesFrom` on are files; without it, `filesFrom` is negative.
    public static void run(
            Path folder, Account account, PrintStream out, int filesFrom, String... args) {
        if (args.length == 0 || !OF_THE_SITE.contains(args[0])) {
            Atlassian.run(COMMAND, NOT_YET, USAGE, folder, out, args, () -> Wiki::render);
            return;
        }
        List<String> rest = List.of(args).subList(1, args.length);
        Settings settings = Settings.of(folder, account);
        settings.needs(COMMAND);
        // two dashes with no file after them name no issue, never every issue
        need(!Atlassian.namesNoFile(filesFrom, args));
        Issues issues =
                new Issues(
                        site(folder, account),
                        settings.path(ISSUES),
                        settings.value(PROJECT),
                        Confluence.people(folder),
                        settings.value(HOST),
                        out);
        int given = rest.size();
        switch (args[0]) {
            case STATUS, PUSH -> {
                need(given <= 1);
                issues.plan(given == 1 ? folder.resolve(rest.get(0)) : null, args[0].equals(PUSH));
            }
            case SHOW -> {
                need(given == 1);
                issues.show(rest.get(0));
            }
            case LIST -> {
                need(given <= 1);
                issues.list(given == 1 ? rest.get(0) : null);
            }
            case TYPES -> {
                need(given == 0);
                issues.types();
            }
            case MOVE -> {
                need(given == 2);
                issues.move(rest.get(0), rest.get(1));
            }
            case RETYPE -> {
                need(given == 2 || given == 3);
                issues.retype(rest.get(0), rest.get(1), given == 3 ? rest.get(2) : null);
            }
            case APPEND -> {
                need(given == 2);
                issues.append(rest.get(0), rest.get(1));
            }
            case COMMENT -> {
                need(given == 2);
                if (filesFrom < 0) {
                    issues.comment(rest.get(0), rest.get(1));
                } else {
                    issues.comment(rest.get(0), folder.resolve(rest.get(1)));
                }
            }
            default -> {
                need(given == 3);
                issues.replace(rest.get(0), rest.get(1), rest.get(2));
            }
        }
    }

    public static void check(Path folder, Account account, PrintStream out) {
        Settings settings = Settings.of(folder);
        // read before the account, so a site that is not named asks for no token
        String host = settings.value(HOST);
        String project = settings.value(PROJECT);
        check(site(folder, account), host, project, out);
    }

    static void check(Site site, String host, String project, PrintStream out) {
        int types = site.get(Issues.PROJECT.formatted(project)).path(Issues.Field.TYPES).size();
        out.println(ANSWERS.formatted(host, project, types));
    }

    private static void need(boolean given) {
        if (!given) {
            throw Refused.usage(USAGE);
        }
    }

    private static Site site(Path folder, Account account) {
        return Atlassian.site(
                COMMAND, folder, account, List.of(USER, USER_OF_CONFLUENCE), TOKEN, CLOUD_ID);
    }
}
