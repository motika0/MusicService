package music.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApplicationConfigTest {

    @TempDir
    Path tempDir;

    private String previousConfig;

    private ApplicationConfig loadConfig(String content)
            throws IOException {

        Path file = tempDir.resolve("test.properties");

        Files.writeString(file, content);

        previousConfig = System.getProperty("app.config");
        System.setProperty("app.config", file.toString());

        return ApplicationConfig.load();
    }

    @AfterEach
    void restoreSystemProperty() {

        if (previousConfig == null) {
            System.clearProperty("app.config");
        } else {
            System.setProperty("app.config", previousConfig);
        }
    }

    @Test
    void shouldLoadValidConfiguration() throws IOException {

        ApplicationConfig config = loadConfig(
                "app.environment=dev\n"
                        + "app.name=MusicService\n"
                        + "music.max.listening.minutes=3\n"
                        + "playlist.max.tracks=3\n"
        );

        assertEquals("dev", config.getEnvironment());
        assertEquals("MusicService", config.getApplicationName());
        assertEquals(3, config.getMaxListeningMinutes());
        assertEquals(3, config.getMaxPlaylistTracks());
        assertEquals("INFO", config.getLoggingLevel());
    }

    @Test
    void shouldRejectMissingRequiredParameter() {

        assertThrows(
                IllegalArgumentException.class,
                () -> loadConfig(
                        "app.environment=dev\n"
                                + "app.name=MusicService\n"
                                + "playlist.max.tracks=3\n"
                )
        );
    }

    @Test
    void shouldRejectTextInsteadOfNumber() {

        assertThrows(
                IllegalArgumentException.class,
                () -> loadConfig(
                        "app.environment=dev\n"
                                + "app.name=MusicService\n"
                                + "music.max.listening.minutes=abc\n"
                                + "playlist.max.tracks=3\n"
                )
        );
    }

    @Test
    void shouldRejectZeroLimit() {

        assertThrows(
                IllegalArgumentException.class,
                () -> loadConfig(
                        "app.environment=dev\n"
                                + "app.name=MusicService\n"
                                + "music.max.listening.minutes=3\n"
                                + "playlist.max.tracks=0\n"
                )
        );
    }

    @Test
    void shouldRejectUnsupportedEnvironment() {

        assertThrows(
                IllegalArgumentException.class,
                () -> loadConfig(
                        "app.environment=prod\n"
                                + "app.name=MusicService\n"
                                + "music.max.listening.minutes=3\n"
                                + "playlist.max.tracks=3\n"
                )
        );
    }

    @Test
    void shouldRejectMissingConfigurationFile() {

        previousConfig = System.getProperty("app.config");

        System.setProperty(
                "app.config",
                tempDir.resolve("missing.properties").toString()
        );

        assertThrows(
                IllegalStateException.class,
                ApplicationConfig::load
        );
    }
}
