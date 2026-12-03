
package music.service;

import music.config.ApplicationConfig;
import music.model.Playlist;
import music.model.Track;
import music.monitoring.MusicMetrics;
import music.repository.PlaylistRepository;

public class MusicPlaybackService {

    private final PlaylistRepository repository;
    private final MusicMetrics metrics;
    private final int maxListeningMinutes;

    // Основной конструктор с настройками из конфигурации
    public MusicPlaybackService(
            PlaylistRepository repository,
            MusicMetrics metrics,
            ApplicationConfig config
    ) {
        this.repository = repository;
        this.metrics = metrics;
        this.maxListeningMinutes = config.getMaxListeningMinutes();
    }

    // Дополнительный конструктор для совместимости со старыми тестами
    public MusicPlaybackService(
            PlaylistRepository repository,
            MusicMetrics metrics
    ) {
        this.repository = repository;
        this.metrics = metrics;
        this.maxListeningMinutes = 3;
    }

    public void playTrack(int playlistId, int trackId) {
        playTrack(playlistId, trackId, 1);
    }

    public void playTrack(
            int playlistId,
            int trackId,
            int requestedMinutes
    ) {

        metrics.incrementOperations();

        if (requestedMinutes <= 0
                || requestedMinutes > maxListeningMinutes) {
            metrics.incrementErrorOperations();

            throw new IllegalArgumentException(
                    "Недопустимая продолжительность прослушивания. "
                            + "Максимум: " + maxListeningMinutes
                            + " мин."
            );
        }

        Playlist playlist = repository.findById(playlistId);

        if (playlist == null) {
            metrics.incrementErrorOperations();

            throw new IllegalArgumentException(
                    "Плейлист не найден"
            );
        }

        Track track = playlist.getTracks()
                .stream()
                .filter(item -> item.getId() == trackId)
                .findFirst()
                .orElse(null);

        if (track == null || !track.isAvailable()) {
            metrics.incrementErrorOperations();

            throw new IllegalArgumentException(
                    "Трек не найден или недоступен"
            );
        }

        metrics.incrementSuccessfulOperations();

        System.out.println(
                "Воспроизводится: "
                        + track.getTitle()
                        + " — "
                        + track.getArtist()
        );

        System.out.println(
                "Продолжительность демонстрационного "
                        + "прослушивания: "
                        + requestedMinutes + " мин."
        );
    }
}
