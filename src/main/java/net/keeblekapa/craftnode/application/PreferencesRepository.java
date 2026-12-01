package net.keeblekapa.craftnode.application;

import net.keeblekapa.craftnode.domain.preferences.AppPreferences;

import java.io.IOException;

public interface PreferencesRepository {
    AppPreferences load() throws IOException;

    void save(AppPreferences preferences) throws IOException;
}

