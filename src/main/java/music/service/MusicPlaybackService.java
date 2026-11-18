
package music.service;

import music.model.Playlist;
import music.model.Track;
import music.monitoring.MusicMetrics;
import music.repository.PlaylistRepository;

public class MusicPlaybackService {

    private final PlaylistRepository repository;
    private final MusicMetrics metrics;

    public MusicPlaybackService(
            PlaylistRepository repository,
            MusicMetrics metrics
    ) {
        this.repository = repository;
        this.metrics = metrics;
    }

    public void playTrack(int playlistId, int trackId) {

        // Считаем каждую попытку воспроизведения.
        metrics.incrementOperations();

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

        // Успешное воспроизведение.
        metrics.incrementSuccessfulOperations();

        System.out.println(
                "Воспроизводится: "
                        + track.getTitle()
                        + " — "
                        + track.getArtist()
        );
    }
}
