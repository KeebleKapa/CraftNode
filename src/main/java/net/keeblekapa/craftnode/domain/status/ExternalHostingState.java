package net.keeblekapa.craftnode.domain.status;

public enum ExternalHostingState {
    DISABLED("Disabled"),
    UNVERIFIED("Unverified"),
    AVAILABLE("Available"),
    UNAVAILABLE("Unavailable");

    private final String displayName;

    ExternalHostingState(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}

