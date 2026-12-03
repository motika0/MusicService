package music.service;

import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import music.config.ApplicationConfig;
import music.model.Playlist;
import music.model.Track;
import music.monitoring.MusicMetrics;
import music.repository.InMemoryPlaylistRepository;
import music.repository.PlaylistRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MusicPlaybackConfigTest {

    @TempDir
    Path tempDir;

    private ApplicationConfig createConfig()
            throws IOException {

        Path file = tempDir.resolve("config.properties");

        Files.writeString(
                file,
                "app.environment=dev\n"
                        + "app.name=MusicService\n"
                        + "music.max.listening.minutes=3\n"
                        + "playlist.max.tracks=3\n"
        );

        String previous = System.getProperty("app.config");

        try {
            System.setProperty("app.config", file.toString());
            return ApplicationConfig.load();
        } finally {
            if (previous == null) {
                System.clearProperty("app.config");
            } else {
                System.setProperty("app.config", previous);
            }
        }
    }

    @Test
    void shouldAllowListeningWithinLimit()
            throws IOException {

        ApplicationConfig config = createConfig();

        PlaylistRepository repository =
                new InMemoryPlaylistRepository();

        Playlist playlist = new Playlist(1, "Test");

        playlist.getTracks().add(
                new Track(1, "Believer", "Imagine Dragons")
        );

        repository.save(playlist);

        PrometheusMeterRegistry registry =
                new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);

        MusicPlaybackService service =
                new MusicPlaybackService(
                        repository,
                        new MusicMetrics(registry),
                        config
                );

        assertDoesNotThrow(
                () -> service.playTrack(1, 1, 2)
        );
    }

    @Test
    void shouldRejectListeningAboveLimit()
            throws IOException {

        ApplicationConfig config = createConfig();

        PlaylistRepository repository =
                new InMemoryPlaylistRepository();

        Playlist playlist = new Playlist(1, "Test");

        playlist.getTracks().add(
                new Track(1, "Believer", "Imagine Dragons")
        );

        repository.save(playlist);

        PrometheusMeterRegistry registry =
                new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);

        MusicPlaybackService service =
                new MusicPlaybackService(
                        repository,
                        new MusicMetrics(registry),
                        config
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.playTrack(1, 1, 5)
        );
    }
}
