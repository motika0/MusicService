
package music.monitoring;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import music.model.Track;
import music.service.AccountSettingsService;
import music.service.MusicPlaybackService;
import music.service.PlaylistService;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class MetricsServer {

    private final PrometheusMeterRegistry registry;
    private final MusicPlaybackService playbackService;
    private final PlaylistService playlistService;
    private final AccountSettingsService accountSettingsService;

    private HttpServer server;

    public MetricsServer(
            PrometheusMeterRegistry registry,
            MusicPlaybackService playbackService,
            PlaylistService playlistService,
            AccountSettingsService accountSettingsService
    ) {
        this.registry = registry;
        this.playbackService = playbackService;
        this.playlistService = playlistService;
        this.accountSettingsService = accountSettingsService;
    }

    public void start() throws IOException {

        server = HttpServer.create(
                new InetSocketAddress(8081),
                0
        );

        server.createContext("/metrics", this::handleMetrics);
        server.createContext("/play", this::handlePlay);
        server.createContext("/add-track", this::handleAddTrack);
        server.createContext(
                "/account-setting",
                this::handleAccountSetting
        );

        server.start();

        System.out.println(
                "Metrics server: http://localhost:8081/metrics"
        );

        System.out.println(
                "Playback: http://localhost:8081/play?id=1&minutes=2"
        );

        System.out.println(
                "Add track: http://localhost:8081/add-track?id=3"
        );
    }

    private void handleMetrics(HttpExchange exchange)
            throws IOException {

        if (!"GET".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Only GET is allowed");
            return;
        }

        String response = registry.scrape();

        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/plain; version=0.0.4; charset=utf-8"
        );

        sendResponse(exchange, 200, response);
    }

    private void handlePlay(HttpExchange exchange)
            throws IOException {

        if (!"GET".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Only GET is allowed");
            return;
        }

        try {
            Map<String, String> parameters =
                    parseParameters(exchange.getRequestURI().getRawQuery());

            int trackId = Integer.parseInt(
                    parameters.getOrDefault("id", "")
            );

            int minutes = Integer.parseInt(
                    parameters.getOrDefault("minutes", "1")
            );

            playbackService.playTrack(1, trackId, minutes);

            sendResponse(
                    exchange,
                    200,
                    "Воспроизведение успешно!"
            );

        } catch (NumberFormatException exception) {
            sendResponse(exchange, 400, "Некорректный ID или время");

        } catch (IllegalArgumentException exception) {
            sendResponse(exchange, 400, exception.getMessage());
        }
    }

    private void handleAddTrack(HttpExchange exchange)
            throws IOException {

        if (!"GET".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Only GET is allowed");
            return;
        }

        try {
            Map<String, String> parameters =
                    parseParameters(exchange.getRequestURI().getRawQuery());

            int id = Integer.parseInt(
                    parameters.getOrDefault("id", "")
            );

            Track track = new Track(
                    id,
                    "Demo Track " + id,
                    "Demo Artist",
                    true
            );

            playlistService.addTrack(1, track);

            sendResponse(
                    exchange,
                    200,
                    "Трек успешно добавлен в плейлист"
            );

        } catch (NumberFormatException exception) {
            sendResponse(exchange, 400, "Некорректный ID трека");

        } catch (IllegalArgumentException exception) {
            sendResponse(exchange, 400, exception.getMessage());
        }
    }

    private void handleAccountSetting(HttpExchange exchange)
            throws IOException {

        if (!"POST".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Only POST is allowed");
            return;
        }

        try {
            String body = new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8
            );

            Map<String, String> parameters = parseParameters(body);

            accountSettingsService.updateSetting(
                    parameters.get("secret"),
                    parameters.get("key"),
                    parameters.get("value")
            );

            sendResponse(
                    exchange,
                    200,
                    "Настройка учётной записи изменена"
            );

        } catch (SecurityException exception) {
            sendResponse(exchange, 403, exception.getMessage());

        } catch (IllegalArgumentException exception) {
            sendResponse(exchange, 400, exception.getMessage());
        }
    }

    private Map<String, String> parseParameters(String query)
            throws IOException {

        Map<String, String> parameters = new HashMap<>();

        if (query == null || query.isBlank()) {
            return parameters;
        }

        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                    parts[0],
                    StandardCharsets.UTF_8
            );

            String value = parts.length > 1
                    ? URLDecoder.decode(
                    parts[1],
                    StandardCharsets.UTF_8
            )
                    : "";

            parameters.put(key, value);
        }

        return parameters;
    }

    private void sendResponse(
            HttpExchange exchange,
            int statusCode,
            String response
    ) throws IOException {

        byte[] responseBytes = response.getBytes(
                StandardCharsets.UTF_8
        );

        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/plain; charset=utf-8"
        );

        exchange.sendResponseHeaders(
                statusCode,
                responseBytes.length
        );

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(responseBytes);
        }
    }

    public void stop() {

        if (server != null) {
            server.stop(0);
        }
    }
}
