package com.gsc.bm.account;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import com.gsc.bm.conf.db.ApplicationDatabase;
import com.gsc.bm.conf.http.HttpSecurityConfig;
import com.gsc.bm.repo.external.UserCredentialsRecord;
import com.gsc.bm.repo.external.UserCredentialsRepository;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.PrintStream;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.regex.Pattern;

/**
 * DE-1b: creates an account of the friends' instance or changes its password, also while the server is running (docs/setup.md). It has
 * no Spring context: a second start of the server would close the live matches as draws (I24). It never creates or migrates a database.
 */
public final class AccountTool {
    /** The rule of the registration page, with a length. */
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9]{1,32}");
    /** No look-alikes (0 O 1 l I): 20 characters out of 57 are over 116 bits. */
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    private static final int LENGTH = 20;
    private static final String USAGE = "Uso: AccountTool crea <nome> | AccountTool password <nome>, con BM_DATABASE_PATH nell'ambiente";

    private AccountTool() { }

    public static void main(String[] args) {
        // Without Spring Boot, Logback starts at DEBUG on standard output.
        ((Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME)).setLevel(Level.OFF);
        System.exit(run(args, System.getenv("BM_DATABASE_PATH"), System.out, System.err));
    }

    /** Messages in ASCII: a container may have no locale. 0 done, 1 refused (nothing written), 2 wrong use. Arguments that are refused are never echoed: one could be a password. */
    static int run(String[] args, String database, PrintStream out, PrintStream err) {
        if (args.length != 2 || !(args[0].equals("crea") || args[0].equals("password"))) {
            err.println(USAGE);
            return 2;
        }
        if (database == null || database.isBlank()) {
            err.println("Manca BM_DATABASE_PATH");
            return 2;
        }
        String username = args[1];
        if (!USERNAME.matcher(username).matches()) {
            err.println("Nome non valido: da 1 a 32 lettere latine e cifre, senza spazi");
            return 1;
        }
        try {
            var users = new UserCredentialsRepository(new JdbcTemplate(ApplicationDatabase.openCurrent(Path.of(database))));
            String password = randomPassword();
            String hash = HttpSecurityConfig.bcrypt().encode(password);
            boolean create = args[0].equals("crea");
            boolean written = create
                    ? users.createIfAbsent(new UserCredentialsRecord(username, null, hash, "USER"))
                    : users.changePassword(username, hash);
            if (!written) {
                err.println(create ? "Un account con questo nome esiste: per una password nuova usare il comando password" : "L'account non esiste");
                return 1;
            }
            out.println((create ? "Account creato: " : "Password cambiata: ") + username);
            out.println("Password, mostrata solo ora: " + password);
            return 0;
        } catch (InvalidPathException | IllegalStateException | DataAccessException e) {
            err.println("Non eseguito: " + e.getMessage());
            return 1;
        }
    }

    private static String randomPassword() {
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) { password.append(ALPHABET.charAt(random.nextInt(ALPHABET.length()))); }
        return password.toString();
    }
}
