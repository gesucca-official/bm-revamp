package com.gsc.bm.conf;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

import java.util.List;

/**
 * DE-1b: refuses to start the profile {@code online} next to a development or historical profile, or without its public origin and
 * database. Named by application-online.yml (context.initializer.classes), so it runs before any bean or auto-configuration.
 */
public class OnlineProfile implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    private static final List<String> EXCLUDED = List.of("local", "test", "bozza", "heroku");

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        Environment env = context.getEnvironment();
        for (String profile : EXCLUDED) {
            if (env.acceptsProfiles(Profiles.of(profile)))
                throw new IllegalStateException("Il profilo online non si combina con " + profile + ": profili attivi "
                        + List.of(env.getActiveProfiles()));
        }
        required(env, "app.database.path", "BM_DATABASE_PATH");
        if (required(env, "stomp.allowedOrigin", "BM_PUBLIC_ORIGIN").contains("*"))
            throw new IllegalStateException("BM_PUBLIC_ORIGIN (stomp.allowedOrigin) deve essere un'origine precisa, non *");
    }

    private static String required(Environment env, String property, String variable) {
        String value;
        try {
            value = env.getProperty(property);
        } catch (IllegalArgumentException unresolved) {
            value = null;
        }
        if (value == null || value.isBlank())
            throw new IllegalStateException("Il profilo online richiede la variabile d'ambiente " + variable + " (" + property + ")");
        return value;
    }
}
