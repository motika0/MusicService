
package music;

import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;

import music.model.Playlist;
import music.model.Track;
import music.monitoring.MetricsServer;
import music.monitoring.MusicMetrics;
import music.repository.InMemoryPlaylistRepository;
import music.repository.PlaylistRepository;
import music.service.MusicPlaybackService;

public class MusicServiceApplication {

    public static void main(String[] args) throws Exception {

        // 1. Создаём реестр метрик Prometheus
        PrometheusMeterRegistry registry =
                new PrometheusMeterRegistry(
                        PrometheusConfig.DEFAULT
                );

        // 2. Подключаем наши метрики
        MusicMetrics metrics = new MusicMetrics(registry);

        // 3. Создаём репозиторий
        PlaylistRepository repository =
                new InMemoryPlaylistRepository();

        // 4. Создаём плейлист
        Playlist playlist =
                new Playlist(1, "Мои любимые");

        // 5. Создаём доступный трек
        Track availableTrack =
                new Track(
                        1,
                        "Believer",
                        "Imagine Dragons",
                        true
                );

        // 6. Создаём недоступный трек
        Track unavailableTrack =
                new Track(
                        2,
                        "Thunder",
                        "Imagine Dragons",
                        false
                );

        // 7. Добавляем треки в плейлист
        playlist.getTracks().add(availableTrack);
        playlist.getTracks().add(unavailableTrack);

        repository.save(playlist);

        // 8. Создаём сервис воспроизведения
        MusicPlaybackService playbackService =
                new MusicPlaybackService(
                        repository,
                        metrics
                );

        // 9. Запускаем HTTP-сервер метрик и воспроизведения
        MetricsServer metricsServer =
                new MetricsServer(
                        registry,
                        playbackService
                );

        metricsServer.start();

        System.out.println("Music Service started");
        System.out.println("Available track: Believer");
        System.out.println("Unavailable track: Thunder");
    }
}
