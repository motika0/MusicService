
package music.monitoring;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import music.service.MusicPlaybackService;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class MetricsServer {

    private final PrometheusMeterRegistry registry;
    private final MusicPlaybackService playbackService;
    private HttpServer server;

    public MetricsServer(
            PrometheusMeterRegistry registry,
            MusicPlaybackService playbackService
    ) {
        this.registry = registry;
        this.playbackService = playbackService;
    }

    public void start() throws IOException {

        server = HttpServer.create(
                new InetSocketAddress(8081),
                0
        );

        server.createContext("/metrics", this::handleMetrics);
        server.createContext("/play", this::handlePlay);

        server.start();

        System.out.println(
                "Metrics server started: "
                        + "http://localhost:8081/metrics"
        );

        System.out.println(
                "Playback endpoint: "
                        + "http://localhost:8081/play?id=1"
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

        String query = exchange.getRequestURI().getRawQuery();

        if (query == null || !query.startsWith("id=")) {
            sendResponse(
                    exchange,
                    400,
                    "Укажи ID трека. Например: /play?id=1"
            );
            return;
        }

        try {
            String trackIdText = URLDecoder.decode(
                    query.substring(3),
                    StandardCharsets.UTF_8
            );

            int trackId = Integer.parseInt(trackIdText);

            playbackService.playTrack(1, trackId);

            sendResponse(
                    exchange,
                    200,
                    "Воспроизведение успешно!"
            );

        } catch (NumberFormatException exception) {
            sendResponse(exchange, 400, "Некорректный ID трека");

        } catch (IllegalArgumentException exception) {
            sendResponse(exchange, 400, exception.getMessage());
        }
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
