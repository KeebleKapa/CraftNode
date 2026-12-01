package net.keeblekapa.craftnode.infrastructure;

import net.keeblekapa.craftnode.domain.preferences.AppPreferences;
import net.keeblekapa.craftnode.domain.preferences.Appearance;
import net.keeblekapa.craftnode.domain.preferences.InterfaceMode;
import net.keeblekapa.craftnode.domain.preferences.ThemeFamily;
import net.keeblekapa.craftnode.infrastructure.persistence.PropertiesPreferencesRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PropertiesPreferencesRepositoryTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void persistsModeThemeAndConnectivityChoices() throws Exception {
        PropertiesPreferencesRepository repository = new PropertiesPreferencesRepository(temporaryDirectory);
        AppPreferences expected = AppPreferences.defaults()
                .withInterfaceMode(InterfaceMode.ADVANCED)
                .withThemeFamily(ThemeFamily.ENDER_VOID)
                .withAppearance(Appearance.LIGHT)
                .withConnectivityOptions(false, true, false, true, true, true);

        repository.save(expected);

        assertEquals(expected, repository.load());
    }
}

