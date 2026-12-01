package net.keeblekapa.craftnode.domain.preferences;

public enum Appearance {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System");

    private final String displayName;

    Appearance(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}

