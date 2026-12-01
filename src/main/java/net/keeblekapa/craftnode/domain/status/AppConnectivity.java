package net.keeblekapa.craftnode.domain.status;

public enum AppConnectivity {
    CHECKING("Checking"),
    ONLINE("Online"),
    OFFLINE("Offline"),
    FORCED_OFFLINE("Offline");

    private final String displayName;

    AppConnectivity(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public boolean isOffline() {
        return this == OFFLINE || this == FORCED_OFFLINE;
    }
}

