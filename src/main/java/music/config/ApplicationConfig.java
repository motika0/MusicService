package music.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class ApplicationConfig {

    private final String environment;
    private final String applicationName;
    private final int maxListeningMinutes;
    private final int maxPlaylistTracks;
    private final String loggingLevel;

    private ApplicationConfig(Properties properties) {

        environment = getRequired(properties, "app.environment");

        applicationName = getRequired(properties, "app.name");

        maxListeningMinutes = getPositiveInt(
                properties,
                "music.max.listening.minutes"
        );

        maxPlaylistTracks = getPositiveInt(
                properties,
                "playlist.max.tracks"
        );

        loggingLevel = properties.getProperty(
                "logging.level",
                "INFO"
        );

        if (!environment.equals("dev")
                && !environment.equals("test")) {
            throw new IllegalArgumentException(
                    "Неподдерживаемое окружение: " + environment
            );
        }
    }

    public static ApplicationConfig load() {

        String configPath = System.getProperty("app.config");

        if (configPath == null || configPath.isBlank()) {
            configPath = System.getenv("APP_CONFIG");
        }

        if (configPath == null || configPath.isBlank()) {
            throw new IllegalArgumentException(
                    "Не указан путь к конфигурации. "
                            + "Используйте -Dapp.config или APP_CONFIG"
            );
        }

        Path path = Path.of(configPath);
        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Не удалось загрузить конфигурацию: " + path,
                    exception
            );
        }

        ApplicationConfig config = new ApplicationConfig(properties);

        System.out.println(
                "Конфигурация загружена. Окружение: "
                        + config.environment
        );

        return config;
    }

    private static String getRequired(
            Properties properties,
            String key
    ) {

        String value = properties.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Отсутствует обязательный параметр: " + key
            );
        }

        return value.trim();
    }

    private static int getPositiveInt(
            Properties properties,
            String key
    ) {

        String value = getRequired(properties, key);

        int number;

        try {
            number = Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Параметр " + key + " должен быть целым числом"
            );
        }

        if (number <= 0) {
            throw new IllegalArgumentException(
                    "Параметр " + key + " должен быть больше нуля"
            );
        }

        return number;
    }

    public String getEnvironment() {
        return environment;
    }

    public String getApplicationName() {
        return applicationName;
    }

    public int getMaxListeningMinutes() {
        return maxListeningMinutes;
    }

    public int getMaxPlaylistTracks() {
        return maxPlaylistTracks;
    }

    public String getLoggingLevel() {
        return loggingLevel;
    }
}
