package music.service;

import music.config.ApplicationConfig;
import music.model.Playlist;
import music.model.Track;
import music.repository.PlaylistRepository;

public class PlaylistService {

    private final PlaylistRepository repository;
    private final int maxPlaylistTracks;

    public PlaylistService(PlaylistRepository repository) {
        this.repository = repository;
        this.maxPlaylistTracks = Integer.MAX_VALUE;
    }

    public PlaylistService(
            PlaylistRepository repository,
            ApplicationConfig config
    ) {
        this.repository = repository;
        this.maxPlaylistTracks = config.getMaxPlaylistTracks();
    }

    public void addTrack(int playlistId, Track track) {

        Playlist playlist = repository.findById(playlistId);

        if (playlist == null) {
            throw new IllegalArgumentException(
                    "Плейлист не найден"
            );
        }

        if (playlist.getTracks().contains(track)) {
            throw new IllegalArgumentException(
                    "Этот трек уже есть в плейлисте"
            );
        }

        if (playlist.getTracks().size() >= maxPlaylistTracks) {
            throw new IllegalArgumentException(
                    "Достигнут лимит треков в плейлисте: "
                            + maxPlaylistTracks
            );
        }

        playlist.getTracks().add(track);

        repository.save(playlist);
    }
}
