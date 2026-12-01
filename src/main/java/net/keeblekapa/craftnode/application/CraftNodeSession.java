package net.keeblekapa.craftnode.application;

import net.keeblekapa.craftnode.domain.instance.InstanceId;
import net.keeblekapa.craftnode.domain.instance.ServerInstance;
import net.keeblekapa.craftnode.domain.preferences.InterfaceMode;
import net.keeblekapa.craftnode.domain.status.AppConnectivity;
import net.keeblekapa.craftnode.domain.status.ProcessState;

import java.util.List;
import java.util.Objects;

public final class CraftNodeSession {
    private final InstanceCatalog catalog;
    private final PreferencesService preferences;
    private final ConnectivityService connectivity;

    public CraftNodeSession(
            InstanceCatalog catalog,
            PreferencesService preferences,
            ConnectivityService connectivity
    ) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.preferences = Objects.requireNonNull(preferences, "preferences");
        this.connectivity = Objects.requireNonNull(connectivity, "connectivity");
    }

    public List<ServerInstance> instances() {
        return catalog.all();
    }

    public ServerInstance selectedInstance() {
        return catalog.selected().orElseThrow(() -> new IllegalStateException("No CraftNode instance is selected"));
    }

    public boolean selectInstance(InstanceId id) {
        boolean selected = catalog.select(id);
        if (selected) {
            preferences.update(current -> current.withLastSelectedInstance(id));
        }
        return selected;
    }

    public ServerInstance simulateStartSelected() {
        ServerInstance current = selectedInstance();
        if (current.processState() == ProcessState.RUNNING || current.processState() == ProcessState.STARTING) {
            return current;
        }
        return catalog.update(current.withProcessState(ProcessState.RUNNING));
    }

    public ServerInstance simulateStopSelected() {
        ServerInstance current = selectedInstance();
        if (current.processState() == ProcessState.STOPPED || current.processState() == ProcessState.STOPPING) {
            return current;
        }
        return catalog.update(current.withProcessState(ProcessState.STOPPED));
    }

    public ServerInstance simulateRestartSelected() {
        ServerInstance current = selectedInstance();
        if (current.processState() != ProcessState.RUNNING) {
            return current;
        }
        return catalog.update(current.withProcessState(ProcessState.RUNNING));
    }

    public InterfaceMode interfaceMode() {
        return preferences.current().interfaceMode();
    }

    public void setInterfaceMode(InterfaceMode mode) {
        preferences.update(current -> current.withInterfaceMode(mode));
    }

    public AppConnectivity connectivity() {
        return connectivity.state();
    }

    public void setConnectivity(AppConnectivity state) {
        connectivity.setState(state);
    }

    public PreferencesService preferences() {
        return preferences;
    }

    public ConnectivityService connectivityService() {
        return connectivity;
    }
}

