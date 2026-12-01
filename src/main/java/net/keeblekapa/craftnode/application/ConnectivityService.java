package net.keeblekapa.craftnode.application;

import net.keeblekapa.craftnode.domain.status.AppConnectivity;

import java.util.function.Consumer;

public interface ConnectivityService {
    AppConnectivity state();

    void setState(AppConnectivity state);

    void addListener(Consumer<AppConnectivity> listener);
}

