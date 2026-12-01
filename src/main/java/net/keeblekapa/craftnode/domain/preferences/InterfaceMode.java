package net.keeblekapa.craftnode.domain.preferences;

public enum InterfaceMode {
    BASIC("Basic"),
    ADVANCED("Advanced");

    private final String displayName;

    InterfaceMode(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}

