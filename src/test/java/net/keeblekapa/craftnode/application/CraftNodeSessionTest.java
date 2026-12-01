package net.keeblekapa.craftnode.application;

import net.keeblekapa.craftnode.app.SampleData;
import net.keeblekapa.craftnode.domain.instance.ServerInstance;
import net.keeblekapa.craftnode.domain.preferences.AppPreferences;
import net.keeblekapa.craftnode.domain.preferences.InterfaceMode;
import net.keeblekapa.craftnode.domain.status.AppConnectivity;
import net.keeblekapa.craftnode.domain.status.LocalHostingState;
import net.keeblekapa.craftnode.domain.status.ProcessState;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CraftNodeSessionTest {
    @Test
    void connectivityChangesDoNotStopASelectedServer() {
        CraftNodeSession session = session();
        ServerInstance before = session.selectedInstance();

        session.setConnectivity(AppConnectivity.OFFLINE);

        ServerInstance after = session.selectedInstance();
        assertEquals(ProcessState.RUNNING, after.processState());
        assertEquals(LocalHostingState.ACTIVE, after.localHostingState());
        assertEquals(before.localAddress(), after.localAddress());
    }

    @Test
    void interfaceModeOnlyChangesApplicationPreferenceVisibility() {
        CraftNodeSession session = session();
        List<ServerInstance> before = session.instances();

        session.setInterfaceMode(InterfaceMode.ADVANCED);
        session.setInterfaceMode(InterfaceMode.BASIC);

        assertEquals(before, session.instances());
        assertEquals(InterfaceMode.BASIC, session.interfaceMode());
    }

    @Test
    void simulatedProcessChangesStayScopedToSelectedInstance() {
        CraftNodeSession session = session();
        ServerInstance survival = session.instances().getFirst();
        ServerInstance creative = session.instances().get(2);

        session.selectInstance(creative.id());
        session.simulateStartSelected();

        assertEquals(ProcessState.RUNNING, session.selectedInstance().processState());
        assertEquals(ProcessState.RUNNING, session.instances().stream()
                .filter(instance -> instance.id().equals(survival.id()))
                .findFirst()
                .orElseThrow()
                .processState());

        session.simulateStopSelected();
        assertEquals(ProcessState.STOPPED, session.selectedInstance().processState());
    }

    private static CraftNodeSession session() {
        return new CraftNodeSession(
                new InstanceCatalog(SampleData.instances()),
                new PreferencesService(new MemoryPreferencesRepository()),
                new MutableConnectivityService(AppConnectivity.ONLINE)
        );
    }

    private static final class MemoryPreferencesRepository implements PreferencesRepository {
        private AppPreferences preferences = AppPreferences.defaults();

        @Override
        public AppPreferences load() {
            return preferences;
        }

        @Override
        public void save(AppPreferences preferences) throws IOException {
            this.preferences = preferences;
        }
    }
}

