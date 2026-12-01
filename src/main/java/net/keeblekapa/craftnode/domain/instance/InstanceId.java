package net.keeblekapa.craftnode.domain.instance;

import java.util.Objects;
import java.util.UUID;

public record InstanceId(UUID value) {
    public InstanceId {
        Objects.requireNonNull(value, "value");
    }

    public static InstanceId random() {
        return new InstanceId(UUID.randomUUID());
    }

    public static InstanceId parse(String value) {
        return new InstanceId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}

