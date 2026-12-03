package music.service;

import music.config.ApplicationConfig;
import music.model.Playlist;
import music.model.Track;
import music.repository.InMemoryPlaylistRepository;
import music.repository.PlaylistRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlaylistServiceConfigTest {

    @TempDir
    Path tempDir;

    private ApplicationConfig createConfig(int maxTracks)
            throws IOException {

        Path file = tempDir.resolve("config.properties");

        Files.writeString(
                file,
                "app.environment=dev\n"
                        + "app.name=MusicService\n"
                        + "music.max.listening.minutes=3\n"
                        + "playlist.max.tracks=" + maxTracks + "\n"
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
    void shouldRejectTrackWhenPlaylistLimitReached()
            throws IOException {

        ApplicationConfig config = createConfig(2);

        PlaylistRepository repository =
                new InMemoryPlaylistRepository();

        Playlist playlist = new Playlist(1, "Test");

        playlist.getTracks().add(
                new Track(1, "Track 1", "Artist")
        );

        playlist.getTracks().add(
                new Track(2, "Track 2", "Artist")
        );

        repository.save(playlist);

        PlaylistService service =
                new PlaylistService(repository, config);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addTrack(
                        1,
                        new Track(3, "Track 3", "Artist")
                )
        );

        assertEquals(2, playlist.getTracks().size());
    }

    @Test
    void shouldAllowTrackWhenLimitIsNotReached()
            throws IOException {

        ApplicationConfig config = createConfig(3);

        PlaylistRepository repository =
                new InMemoryPlaylistRepository();

        Playlist playlist = new Playlist(1, "Test");

        playlist.getTracks().add(
                new Track(1, "Track 1", "Artist")
        );

        repository.save(playlist);

        PlaylistService service =
                new PlaylistService(repository, config);

        service.addTrack(
                1,
                new Track(2, "Track 2", "Artist")
        );

        assertEquals(2, playlist.getTracks().size());
    }
}
