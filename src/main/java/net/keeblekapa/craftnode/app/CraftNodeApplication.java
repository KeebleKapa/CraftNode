package net.keeblekapa.craftnode.app;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import net.keeblekapa.craftnode.application.CraftNodeSession;
import net.keeblekapa.craftnode.application.InstanceCatalog;
import net.keeblekapa.craftnode.application.MutableConnectivityService;
import net.keeblekapa.craftnode.application.PreferencesService;
import net.keeblekapa.craftnode.domain.preferences.AppPreferences;
import net.keeblekapa.craftnode.domain.status.AppConnectivity;
import net.keeblekapa.craftnode.infrastructure.persistence.AppDataPaths;
import net.keeblekapa.craftnode.infrastructure.persistence.PropertiesPreferencesRepository;
import net.keeblekapa.craftnode.ui.CraftNodeShell;

public final class CraftNodeApplication extends Application {
    @Override
    public void start(Stage stage) {
        LaunchOptions launchOptions = LaunchOptions.parse(getParameters().getRaw());
        PreferencesService preferences = new PreferencesService(
                new PropertiesPreferencesRepository(AppDataPaths.craftNodeDataDirectory())
        );
        AppPreferences saved = preferences.current();

        AppConnectivity initialConnectivity = saved.forceOfflineMode()
                ? AppConnectivity.FORCED_OFFLINE
                : launchOptions.offlineRequested()
                ? AppConnectivity.OFFLINE
                : AppConnectivity.ONLINE;

        InstanceCatalog catalog = new InstanceCatalog(SampleData.instances());
        saved.lastSelectedInstance().ifPresent(catalog::select);

        CraftNodeSession session = new CraftNodeSession(
                catalog,
                preferences,
                new MutableConnectivityService(initialConnectivity)
        );

        CraftNodeShell shell = new CraftNodeShell(session);
        Scene scene = new Scene(shell, 1280, 820);
        scene.getStylesheets().add(
                CraftNodeApplication.class.getResource(
                        "/net/keeblekapa/craftnode/ui/craftnode.css"
                ).toExternalForm()
        );

        stage.setTitle("CraftNode · Development Foundation");
        stage.setMinWidth(980);
        stage.setMinHeight(680);
        stage.setScene(scene);
        stage.show();

        if (initialConnectivity.isOffline() && saved.promptBeforeOfflineLaunch()) {
            Platform.runLater(() -> OfflineLaunchDialog.show(
                    stage,
                    session,
                    launchOptions.offlineRequested() || saved.forceOfflineMode()
            ));
        }
    }
}

