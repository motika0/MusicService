
package music.service;

import java.util.HashMap;
import java.util.Map;

public class AccountSettingsService {

    private final String expectedSecret;
    private final Map<String, String> settings = new HashMap<>();

    public AccountSettingsService(String expectedSecret) {

        if (expectedSecret == null || expectedSecret.isBlank()) {
            throw new IllegalArgumentException(
                    "Не задан секрет для изменения настроек"
            );
        }

        this.expectedSecret = expectedSecret;
    }

    public void updateSetting(
            String providedSecret,
            String settingName,
            String settingValue
    ) {

        if (providedSecret == null
                || !expectedSecret.equals(providedSecret)) {
            throw new SecurityException(
                    "Неверный секрет. Изменение настроек запрещено"
            );
        }

        if (settingName == null || settingName.isBlank()) {
            throw new IllegalArgumentException(
                    "Название настройки не может быть пустым"
            );
        }

        if (settingValue == null || settingValue.isBlank()) {
            throw new IllegalArgumentException(
                    "Значение настройки не может быть пустым"
            );
        }

        settings.put(settingName, settingValue);

        System.out.println(
                "Настройка учётной записи успешно изменена: "
                        + settingName
        );
    }

    public String getSetting(String settingName) {
        return settings.get(settingName);
    }
}
