package net.keeblekapa.craftnode.infrastructure.persistence;

import net.keeblekapa.craftnode.application.PreferencesRepository;
import net.keeblekapa.craftnode.domain.instance.InstanceId;
import net.keeblekapa.craftnode.domain.preferences.AppPreferences;
import net.keeblekapa.craftnode.domain.preferences.Appearance;
import net.keeblekapa.craftnode.domain.preferences.InterfaceMode;
import net.keeblekapa.craftnode.domain.preferences.ThemeFamily;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.Properties;

public final class PropertiesPreferencesRepository implements PreferencesRepository {
    private static final String FILE_NAME = "preferences.properties";
    private final Path file;

    public PropertiesPreferencesRepository(Path directory) {
        file = directory.resolve(FILE_NAME);
    }

    @Override
    public AppPreferences load() throws IOException {
        if (!Files.exists(file)) {
            return AppPreferences.defaults();
        }
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        }
        AppPreferences defaults = AppPreferences.defaults();
        return new AppPreferences(
                enumValue(properties, "interfaceMode", InterfaceMode.class, defaults.interfaceMode()),
                enumValue(properties, "themeFamily", ThemeFamily.class, defaults.themeFamily()),
                enumValue(properties, "appearance", Appearance.class, defaults.appearance()),
                booleanValue(properties, "promptBeforeOfflineLaunch", defaults.promptBeforeOfflineLaunch()),
                booleanValue(properties, "automaticallyReconnect", defaults.automaticallyReconnect()),
                booleanValue(properties, "automaticallyResumeDownloads", defaults.automaticallyResumeDownloads()),
                booleanValue(properties, "notifyWhenConnectionLost", defaults.notifyWhenConnectionLost()),
                booleanValue(properties, "notifyWhenConnectionRestored", defaults.notifyWhenConnectionRestored()),
                booleanValue(properties, "forceOfflineMode", defaults.forceOfflineMode()),
                instanceId(properties.getProperty("lastSelectedInstance"))
        );
    }

    @Override
    public void save(AppPreferences preferences) throws IOException {
        Files.createDirectories(file.getParent());
        Properties properties = new Properties();
        properties.setProperty("interfaceMode", preferences.interfaceMode().name());
        properties.setProperty("themeFamily", preferences.themeFamily().name());
        properties.setProperty("appearance", preferences.appearance().name());
        properties.setProperty("promptBeforeOfflineLaunch", Boolean.toString(preferences.promptBeforeOfflineLaunch()));
        properties.setProperty("automaticallyReconnect", Boolean.toString(preferences.automaticallyReconnect()));
        properties.setProperty("automaticallyResumeDownloads", Boolean.toString(preferences.automaticallyResumeDownloads()));
        properties.setProperty("notifyWhenConnectionLost", Boolean.toString(preferences.notifyWhenConnectionLost()));
        properties.setProperty("notifyWhenConnectionRestored", Boolean.toString(preferences.notifyWhenConnectionRestored()));
        properties.setProperty("forceOfflineMode", Boolean.toString(preferences.forceOfflineMode()));
        preferences.lastSelectedInstance().ifPresent(id -> properties.setProperty("lastSelectedInstance", id.toString()));

        Path temporary = file.resolveSibling(FILE_NAME + ".tmp");
        try (OutputStream output = Files.newOutputStream(temporary)) {
            properties.store(output, "CraftNode application preferences");
        }
        try {
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static boolean booleanValue(Properties properties, String key, boolean fallback) {
        String value = properties.getProperty(key);
        return value == null ? fallback : Boolean.parseBoolean(value);
    }

    private static <E extends Enum<E>> E enumValue(
            Properties properties,
            String key,
            Class<E> type,
            E fallback
    ) {
        String value = properties.getProperty(key);
        if (value == null) {
            return fallback;
        }
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException exception) {
            return fallback;
        }
    }

    private static Optional<InstanceId> instanceId(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(InstanceId.parse(value));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }
}

