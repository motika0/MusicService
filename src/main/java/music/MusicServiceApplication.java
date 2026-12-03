
package music;

import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;

import music.config.ApplicationConfig;
import music.model.Playlist;
import music.model.Track;
import music.monitoring.MetricsServer;
import music.monitoring.MusicMetrics;
import music.repository.InMemoryPlaylistRepository;
import music.repository.PlaylistRepository;
import music.service.AccountSettingsService;
import music.service.MusicPlaybackService;
import music.service.PlaylistService;

public class MusicServiceApplication {

    public static void main(String[] args) throws Exception {

        ApplicationConfig config = ApplicationConfig.load();

        System.out.println(
                "Запуск MusicService. Окружение: "
                        + config.getEnvironment()
        );

        PrometheusMeterRegistry registry =
                new PrometheusMeterRegistry(
                        PrometheusConfig.DEFAULT
                );

        MusicMetrics metrics = new MusicMetrics(registry);

        PlaylistRepository repository =
                new InMemoryPlaylistRepository();

        Playlist playlist =
                new Playlist(1, "Мои любимые");

        Track availableTrack = new Track(
                1,
                "Believer",
                "Imagine Dragons",
                true
        );

        Track unavailableTrack = new Track(
                2,
                "Thunder",
                "Imagine Dragons",
                false
        );

        playlist.getTracks().add(availableTrack);
        playlist.getTracks().add(unavailableTrack);

        repository.save(playlist);

        PlaylistService playlistService =
                new PlaylistService(repository, config);

        MusicPlaybackService playbackService =
                new MusicPlaybackService(
                        repository,
                        metrics,
                        config
                );

        String secret = System.getenv("ACCOUNT_SETTINGS_SECRET");

        AccountSettingsService accountSettingsService =
                new AccountSettingsService(secret);

        MetricsServer metricsServer =
                new MetricsServer(
                        registry,
                        playbackService,
                        playlistService,
                        accountSettingsService
                );

        metricsServer.start();

        System.out.println("Music Service started");
        System.out.println("Available track: Believer");
        System.out.println("Unavailable track: Thunder");

        System.out.println(
                "Maximum listening time: "
                        + config.getMaxListeningMinutes()
                        + " minutes"
        );

        System.out.println(
                "Maximum playlist tracks: "
                        + config.getMaxPlaylistTracks()
        );
    }
}
