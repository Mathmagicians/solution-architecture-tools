package dk.mathmagicians.archtool.atlassian;

import dk.mathmagicians.archtool.Account;
import dk.mathmagicians.archtool.Refused;
import dk.mathmagicians.archtool.Settings;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;

/// The commands of `archie atlassian jira`.
public final class Jira {

    public static final String COMMAND = "jira";

    /// the setting that names the folder of the issues
    public static final String ISSUES = "jira.issues";

    public static final String USAGE = Atlassian.usage(COMMAND);

    private static final String HOST = "host";
    private static final String PROJECT = "jira.project";

    /// the account and its token, and the cloud id of the site, as `.archie` or the environment
    /// names them; the account of Confluence is the one of Jira where none is named
    private static final String USER = "JIRA_USER";

    private static final String USER_OF_CONFLUENCE = "CONFLUENCE_USER";
    private static final String TOKEN = "JIRA_API_TOKEN";
    private static final String CLOUD_ID = "JIRA_CLOUD_ID";
    private static final String NO_ACCOUNT =
            "no account: %s and %s are named in .archie, beside archie.yaml or in your home"
                    + " folder, or in the environment; example/.archie.sample of the tool lists"
                    + " them, with the scopes the token needs";

    private static final String SYNC_USAGE =
            """
            archie atlassian jira status [--] [<file>]
                   archie atlassian jira push [--] [<file>]
                   archie atlassian jira show <key>
                   archie atlassian jira list [<JQL>]
                   archie atlassian jira types
                   archie atlassian jira move <key> <status>
                   archie atlassian jira retype <key> <type> [<parent key>]
                   archie atlassian jira append <key> <text>
                   archie atlassian jira replace <key> <text> <new text>""";

    private static final List<String> OF_THE_SITE =
            List.of(
                    "status", "push", "show", "list", "types", "move", "retype", "append",
                    "replace");

    /// an issue edited in Jira is not seen yet: a push writes over it
    private static final List<String> NOT_YET = List.of("diff", "pull");

    private Jira() {}

    /// Runs the command the arguments name, in the folder of `archie.yaml`.
    public static void run(Path folder, PrintStream out, String... args) {
        if (args.length == 0 || !OF_THE_SITE.contains(args[0])) {
            Atlassian.run(COMMAND, NOT_YET, folder, out, args, () -> Wiki::render);
            return;
        }
        List<String> rest = List.of(args).subList(1, args.length);
        if (!rest.isEmpty() && rest.get(0).equals("--")) {
            rest = rest.subList(1, rest.size());
        }
        Settings settings = Settings.of(folder);
        Issues issues =
                new Issues(
                        site(folder),
                        settings.path(ISSUES),
                        settings.value(PROJECT),
                        Confluence.people(folder),
                        out);
        int given = rest.size();
        switch (args[0]) {
            case "status", "push" -> {
                need(given <= 1);
                issues.plan(
                        given == 1 ? folder.resolve(rest.get(0)) : null, args[0].equals("push"));
            }
            case "show" -> {
                need(given == 1);
                issues.show(rest.get(0));
            }
            case "list" -> {
                need(given <= 1);
                issues.list(given == 1 ? rest.get(0) : null);
            }
            case "types" -> {
                need(given == 0);
                issues.types();
            }
            case "move" -> {
                need(given == 2);
                issues.move(rest.get(0), rest.get(1));
            }
            case "retype" -> {
                need(given == 2 || given == 3);
                issues.retype(rest.get(0), rest.get(1), given == 3 ? rest.get(2) : null);
            }
            case "append" -> {
                need(given == 2);
                issues.append(rest.get(0), rest.get(1));
            }
            default -> {
                need(given == 3);
                issues.replace(rest.get(0), rest.get(1), rest.get(2));
            }
        }
    }

    private static void need(boolean given) {
        if (!given) {
            throw Refused.usage(SYNC_USAGE);
        }
    }

    /// The site of the settings, asked with the account of `.archie` or of the environment.
    private static Site site(Path folder) {
        Account account = Account.of(folder);
        String user = account.valueOr(USER, account.valueOr(USER_OF_CONFLUENCE, null));
        String token = account.valueOr(TOKEN, null);
        if (user == null || token == null) {
            throw new Refused(NO_ACCOUNT, USER, TOKEN);
        }
        return Site.of(
                COMMAND,
                Settings.of(folder).value(HOST),
                user,
                token,
                account.valueOr(CLOUD_ID, null));
    }
}
