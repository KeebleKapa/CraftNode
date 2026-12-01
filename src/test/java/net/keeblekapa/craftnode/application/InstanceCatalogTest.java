package net.keeblekapa.craftnode.application;

import net.keeblekapa.craftnode.app.SampleData;
import net.keeblekapa.craftnode.domain.instance.ServerInstance;
import net.keeblekapa.craftnode.domain.status.ProcessState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InstanceCatalogTest {
    @Test
    void keepsStableIndependentInstancesWhenSelectionChanges() {
        List<ServerInstance> samples = SampleData.instances();
        InstanceCatalog catalog = new InstanceCatalog(samples);

        assertEquals("Survival SMP", catalog.selected().orElseThrow().name());
        assertTrue(catalog.select(samples.get(2).id()));
        assertEquals("Creative", catalog.selected().orElseThrow().name());
        assertEquals(ProcessState.RUNNING, catalog.all().getFirst().processState());
    }

    @Test
    void rejectsUnknownUpdatesAndSelections() {
        List<ServerInstance> samples = SampleData.instances();
        InstanceCatalog catalog = new InstanceCatalog(samples);
        ServerInstance unknown = new ServerInstance(
                net.keeblekapa.craftnode.domain.instance.InstanceId.random(),
                "Unknown",
                samples.getFirst().software(),
                "1.21.1",
                21,
                ProcessState.STOPPED,
                net.keeblekapa.craftnode.domain.status.LocalHostingState.INACTIVE,
                net.keeblekapa.craftnode.domain.status.ExternalHostingState.DISABLED,
                "localhost:25570",
                0,
                10
        );

        assertFalse(catalog.select(unknown.id()));
        assertThrows(IllegalArgumentException.class, () -> catalog.update(unknown));
    }
}

