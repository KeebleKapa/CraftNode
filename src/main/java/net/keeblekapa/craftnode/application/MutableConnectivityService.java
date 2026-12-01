package net.keeblekapa.craftnode.application;

import net.keeblekapa.craftnode.domain.status.AppConnectivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class MutableConnectivityService implements ConnectivityService {
    private final List<Consumer<AppConnectivity>> listeners = new ArrayList<>();
    private AppConnectivity state;

    public MutableConnectivityService(AppConnectivity initialState) {
        state = Objects.requireNonNull(initialState, "initialState");
    }

    @Override
    public AppConnectivity state() {
        return state;
    }

    @Override
    public void setState(AppConnectivity newState) {
        newState = Objects.requireNonNull(newState, "newState");
        if (newState == state) {
            return;
        }
        state = newState;
        listeners.forEach(listener -> listener.accept(state));
    }

    @Override
    public void addListener(Consumer<AppConnectivity> listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }
}

