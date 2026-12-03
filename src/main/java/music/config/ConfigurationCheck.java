
package music.config;

import music.service.AccountSettingsService;

public class ConfigurationCheck {

    public static void main(String[] args) {

        ApplicationConfig config = ApplicationConfig.load();

        System.out.println(
                "Приложение: " + config.getApplicationName()
        );

        System.out.println(
                "Окружение: " + config.getEnvironment()
        );

        System.out.println(
                "Максимальное время прослушивания: "
                        + config.getMaxListeningMinutes()
                        + " мин."
        );

        System.out.println(
                "Максимум треков в плейлисте: "
                        + config.getMaxPlaylistTracks()
        );

        String secret = System.getenv("ACCOUNT_SETTINGS_SECRET");

        AccountSettingsService accountSettingsService =
                new AccountSettingsService(secret);

        accountSettingsService.updateSetting(
                secret,
                "theme",
                "dark"
        );

        System.out.println(
                "Проверка конфигурации и тестовой операции пройдена"
        );
    }
}
