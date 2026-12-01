package net.keeblekapa.craftnode.domain.preferences;

public enum ThemeFamily {
    OVERWORLD("Overworld"),
    NETHER_FORGE("Nether Forge"),
    ENDER_VOID("Ender Void"),
    DEEP_SLATE("Deep Slate"),
    CHERRY_GROVE("Cherry Grove"),
    REDSTONE_LAB("Redstone Lab");

    private final String displayName;

    ThemeFamily(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}

