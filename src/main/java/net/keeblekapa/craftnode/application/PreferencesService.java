package net.keeblekapa.craftnode.application;

import net.keeblekapa.craftnode.domain.preferences.AppPreferences;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

public final class PreferencesService {
    private final PreferencesRepository repository;
    private final List<Consumer<AppPreferences>> listeners = new ArrayList<>();
    private AppPreferences current;

    public PreferencesService(PreferencesRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository");
        current = loadOrDefault();
    }

    public AppPreferences current() {
        return current;
    }

    public AppPreferences update(UnaryOperator<AppPreferences> update) {
        AppPreferences next = Objects.requireNonNull(
                Objects.requireNonNull(update, "update").apply(current),
                "updated preferences"
        );
        if (next.equals(current)) {
            return current;
        }
        current = next;
        try {
            repository.save(current);
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to save CraftNode preferences", exception);
        }
        listeners.forEach(listener -> listener.accept(current));
        return current;
    }

    public void addListener(Consumer<AppPreferences> listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    private AppPreferences loadOrDefault() {
        try {
            return repository.load();
        } catch (IOException | RuntimeException exception) {
            return AppPreferences.defaults();
        }
    }
}

