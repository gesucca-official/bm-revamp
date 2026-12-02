package com.gsc.bm.conf;

import com.gsc.bm.api.rest.users.UserSignUpController;
import com.gsc.bm.service.session.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/** DE-1b: the guard and the properties of the profile online, with the real files but none of the server's beans. */
class OnlineProfileTest {
    private static final String ORIGIN = "--BM_PUBLIC_ORIGIN=https://amici.example.invalid", DATABASE = "--BM_DATABASE_PATH=/never/opened.sqlite";

    static class Nothing { }

    private static ConfigurableApplicationContext start(String profiles, String... args) {
        List<String> all = new ArrayList<>(List.of(args));
        all.add("--spring.profiles.active=" + profiles);
        return new SpringApplicationBuilder(Nothing.class).web(WebApplicationType.NONE).run(all.toArray(new String[0]));
    }

    private static void refused(String message, String profiles, String... args) {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> start(profiles, args).close());
        assertTrue(e.getMessage().contains(message), e.getMessage());
    }

    @Test
    void startsWithItsTwoVariablesAndTheClosedSettings() {
        try (var context = start("online", ORIGIN, DATABASE)) {
            var env = context.getEnvironment();
            assertEquals("0.0.0.0", env.getProperty("server.address"));
            assertEquals("native", env.getProperty("server.forward-headers-strategy"));
            assertEquals("https://amici.example.invalid", env.getProperty("stomp.allowedOrigin"));
            assertEquals("/never/opened.sqlite", env.getProperty("app.database.path"));
            assertEquals("Y", env.getProperty("log.db"));
            assertEquals("false", env.getProperty("app.mail.enabled"));
            assertEquals("false", env.getProperty("app.registration.enabled"));
            assertEquals("true", env.getProperty("app.login-throttle.enabled"));
            assertNull(env.getProperty("http-auth.username"), "no administrator");
            assertNull(env.getProperty("http-auth.password"), "no administrator");
        }
        // DE-1e tries it through an SSH tunnel: https is not required.
        start("online", "--BM_PUBLIC_ORIGIN=http://localhost:8080", DATABASE).close();
    }

    @Test
    void refusesAMissingOrBlankVariable() {
        refused("BM_PUBLIC_ORIGIN", "online", DATABASE);
        refused("BM_PUBLIC_ORIGIN", "online", DATABASE, "--BM_PUBLIC_ORIGIN= ");
        refused("BM_DATABASE_PATH", "online", ORIGIN);
        refused("BM_DATABASE_PATH", "online", ORIGIN, "--BM_DATABASE_PATH=");
    }

    @Test
    void refusesAnyOrigin() {
        for (String any : new String[]{"*", " * ", "*/", "https://*.example.invalid"})
            refused("BM_PUBLIC_ORIGIN", "online", DATABASE, "--BM_PUBLIC_ORIGIN=" + any);
    }

    @Test
    void refusesTheOtherProfiles() {
        for (String other : new String[]{"local", "test", "bozza", "heroku"}) {
            refused("non si combina con " + other, "online," + other, ORIGIN, DATABASE);
            refused("non si combina con " + other, other + ",online", ORIGIN, DATABASE);
        }
    }

    @Test
    void theGuardIsOnlyOfItsProfile() {
        for (String other : new String[]{"local", "test"}) assertDoesNotThrow(() -> start(other).close());
    }

    @Test
    void registrationIsOpenUnlessItIsClosed() {
        ApplicationContextRunner context = new ApplicationContextRunner().withUserConfiguration(UserSignUpController.class)
                .withBean(AuthService.class, () -> mock(AuthService.class));
        context.run(c -> assertEquals(1, c.getBeansOfType(UserSignUpController.class).size()));
        context.withPropertyValues("app.registration.enabled=true").run(c -> assertEquals(1, c.getBeansOfType(UserSignUpController.class).size()));
        context.withPropertyValues("app.registration.enabled=false").run(c -> assertEquals(0, c.getBeansOfType(UserSignUpController.class).size()));
    }
}
