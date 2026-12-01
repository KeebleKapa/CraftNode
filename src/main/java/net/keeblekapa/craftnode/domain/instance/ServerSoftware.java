package net.keeblekapa.craftnode.domain.instance;

public enum ServerSoftware {
    VANILLA("Vanilla"),
    FABRIC("Fabric"),
    FORGE("Forge"),
    NEOFORGE("NeoForge"),
    PAPER("Paper");

    private final String displayName;

    ServerSoftware(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}

