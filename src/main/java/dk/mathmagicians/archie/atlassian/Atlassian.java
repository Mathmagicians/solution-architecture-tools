package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Account;
import dk.mathmagicians.archie.Refused;
import dk.mathmagicians.archie.Settings;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

/// What `archie confluence` and `archie jira` share: each renders its files, names the subcommands
/// it does not do yet, and refuses the rest with its usage.
final class Atlassian {

    static final String RENDER = "render";
    static final String PUSH = "push";
    static final String PULL = "pull";
    private static final String USAGE = "archie %s " + RENDER + " [--] <file>...";
    private static final String SUBCOMMAND = "archie %s %s";
    static final String NO_ACCOUNT =
            "no account: %s and %s are named in .archie, beside archie.yaml or in your home"
                    + " folder, or in the environment; example/.archie.sample of the tool lists"
                    + " them, with the scopes the token needs";

    private Atlassian() {}

    /// The site of the settings for a command, asked with the account of `.archie` or of the
    /// environment: the first of the users that is named, its token, and the cloud id.
    static Site site(
            String command,
            Path folder,
            Account account,
            List<String> users,
            String token,
            String cloudId) {
        String user =
                users.stream()
                        .map(name -> account.valueOr(name, null))
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElse(null);
        String secret = account.valueOr(token, null);
        if (user == null || secret == null) {
            throw new Refused(NO_ACCOUNT, users.get(0), token);
        }
        return Site.of(
                command,
                Settings.of(folder).value(Confluence.HOST),
                user,
                secret,
                account.valueOr(cloudId, null));
    }

    static String usage(String command) {
        return USAGE.formatted(command);
    }

    /// Runs the subcommand the arguments name. The renderer is asked for once, when there is a file
    /// to render, and gives what a file is sent as.
    static void run(
            String command,
            List<String> notYet,
            Path folder,
            PrintStream out,
            String[] args,
            Supplier<Function<Path, String>> renderer) {
        if (args.length >= 2 && args[0].equals(RENDER)) {
            Function<Path, String> rendered = renderer.get();
            for (int i = 1; i < args.length; i++) {
                out.print(rendered.apply(folder.resolve(args[i])));
            }
        } else if (args.length >= 1 && notYet.contains(args[0])) {
            throw Refused.notYet(SUBCOMMAND.formatted(command, args[0]));
        } else {
            throw Refused.usage(usage(command));
        }
    }
}
