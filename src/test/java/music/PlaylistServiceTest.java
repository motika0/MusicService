
package music;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import music.model.Playlist;
import music.model.Track;
import music.monitoring.MusicMetrics;
import music.repository.InMemoryPlaylistRepository;
import music.repository.PlaylistRepository;
import music.service.MusicPlaybackService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MusicPlaybackServiceTest {

    private PlaylistRepository repository;
    private SimpleMeterRegistry registry;
    private MusicPlaybackService service;
    private Playlist playlist;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPlaylistRepository();

        registry = new SimpleMeterRegistry();

        MusicMetrics metrics = new MusicMetrics(registry);

        service = new MusicPlaybackService(
                repository,
                metrics
        );

        playlist = new Playlist(1, "Мои любимые");

        playlist.getTracks().add(
                new Track(
                        1,
                        "Believer",
                        "Imagine Dragons",
                        true
                )
        );

        playlist.getTracks().add(
                new Track(
                        2,
                        "Thunder",
                        "Imagine Dragons",
                        false
                )
        );

        repository.save(playlist);
    }

    @Test
    void shouldCountSuccessfulPlayback() {

        service.playTrack(1, 1);

        assertEquals(
                1.0,
                registry.counter("music.operations").count()
        );

        assertEquals(
                1.0,
                registry.counter("music.operations.success").count()
        );

        assertEquals(
                0.0,
                registry.counter("music.operations.error").count()
        );
    }

    @Test
    void shouldCountUnavailableTrack() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.playTrack(1, 2)
        );

        assertEquals(
                1.0,
                registry.counter("music.operations").count()
        );

        assertEquals(
                0.0,
                registry.counter("music.operations.success").count()
        );

        assertEquals(
                1.0,
                registry.counter("music.operations.error").count()
        );
    }

    @Test
    void shouldCountMissingTrack() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.playTrack(1, 999)
        );

        assertEquals(
                1.0,
                registry.counter("music.operations").count()
        );

        assertEquals(
                1.0,
                registry.counter("music.operations.error").count()
        );
    }
}
