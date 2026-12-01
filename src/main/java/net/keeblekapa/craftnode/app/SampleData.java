package net.keeblekapa.craftnode.app;

import net.keeblekapa.craftnode.domain.instance.InstanceId;
import net.keeblekapa.craftnode.domain.instance.ServerInstance;
import net.keeblekapa.craftnode.domain.instance.ServerSoftware;
import net.keeblekapa.craftnode.domain.status.ExternalHostingState;
import net.keeblekapa.craftnode.domain.status.LocalHostingState;
import net.keeblekapa.craftnode.domain.status.ProcessState;

import java.util.List;

public final class SampleData {
    private SampleData() {
    }

    public static List<ServerInstance> instances() {
        return List.of(
                new ServerInstance(
                        InstanceId.parse("19f42e2e-50f9-4dab-aa19-fb4b8ba62576"),
                        "Survival SMP",
                        ServerSoftware.FABRIC,
                        "1.21.1",
                        21,
                        ProcessState.RUNNING,
                        LocalHostingState.ACTIVE,
                        ExternalHostingState.UNVERIFIED,
                        "192.168.1.42:25565",
                        3,
                        20
                ),
                new ServerInstance(
                        InstanceId.parse("3c5e2f9c-ef34-47ab-836f-aa7973f2844e"),
                        "Modded SMP",
                        ServerSoftware.NEOFORGE,
                        "1.21.1",
                        21,
                        ProcessState.RUNNING,
                        LocalHostingState.ACTIVE,
                        ExternalHostingState.DISABLED,
                        "192.168.1.42:25567",
                        1,
                        12
                ),
                new ServerInstance(
                        InstanceId.parse("7f747b46-7242-4d85-b494-98c76780e20e"),
                        "Creative",
                        ServerSoftware.PAPER,
                        "1.21.1",
                        21,
                        ProcessState.STOPPED,
                        LocalHostingState.INACTIVE,
                        ExternalHostingState.DISABLED,
                        "192.168.1.42:25566",
                        0,
                        10
                )
        );
    }
}
