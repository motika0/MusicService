package music.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountSettingsServiceTest {

    @Test
    void shouldUpdateSettingWithCorrectSecret() {

        AccountSettingsService service =
                new AccountSettingsService("test-secret");

        service.updateSetting(
                "test-secret",
                "theme",
                "dark"
        );

        assertEquals("dark", service.getSetting("theme"));
    }

    @Test
    void shouldRejectIncorrectSecret() {

        AccountSettingsService service =
                new AccountSettingsService("test-secret");

        assertThrows(
                SecurityException.class,
                () -> service.updateSetting(
                        "wrong-secret",
                        "theme",
                        "dark"
                )
        );
    }
}
