package net.keeblekapa.craftnode.domain.status;

public enum LocalHostingState {
    ACTIVE("Active"),
    INACTIVE("Inactive");

    private final String displayName;

    LocalHostingState(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}

