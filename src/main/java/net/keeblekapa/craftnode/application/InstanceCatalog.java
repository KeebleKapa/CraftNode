package net.keeblekapa.craftnode.application;

import net.keeblekapa.craftnode.domain.instance.InstanceId;
import net.keeblekapa.craftnode.domain.instance.ServerInstance;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public final class InstanceCatalog {
    private final Map<InstanceId, ServerInstance> instances = new LinkedHashMap<>();
    private final Consumer<ServerInstance> changeListener;
    private InstanceId selectedId;

    public InstanceCatalog(Collection<ServerInstance> initialInstances) {
        this(initialInstances, ignored -> { });
    }

    public InstanceCatalog(Collection<ServerInstance> initialInstances, Consumer<ServerInstance> changeListener) {
        Objects.requireNonNull(initialInstances, "initialInstances");
        this.changeListener = Objects.requireNonNull(changeListener, "changeListener");
        for (ServerInstance instance : initialInstances) {
            if (instances.put(instance.id(), instance) != null) {
                throw new IllegalArgumentException("Duplicate instance ID: " + instance.id());
            }
        }
        selectedId = instances.keySet().stream().findFirst().orElse(null);
    }

    public List<ServerInstance> all() {
        return List.copyOf(instances.values());
    }

    public Optional<ServerInstance> selected() {
        return Optional.ofNullable(selectedId).map(instances::get);
    }

    public boolean select(InstanceId id) {
        Objects.requireNonNull(id, "id");
        if (!instances.containsKey(id)) {
            return false;
        }
        selectedId = id;
        return true;
    }

    public ServerInstance update(ServerInstance instance) {
        Objects.requireNonNull(instance, "instance");
        if (!instances.containsKey(instance.id())) {
            throw new IllegalArgumentException("Unknown instance: " + instance.id());
        }
        instances.put(instance.id(), instance);
        changeListener.accept(instance);
        return instance;
    }
}
