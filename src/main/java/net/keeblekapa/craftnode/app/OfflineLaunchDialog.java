package net.keeblekapa.craftnode.app;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import net.keeblekapa.craftnode.application.CraftNodeSession;
import net.keeblekapa.craftnode.domain.preferences.AppPreferences;
import net.keeblekapa.craftnode.domain.status.AppConnectivity;

import java.util.Optional;

public final class OfflineLaunchDialog {
    private static final ButtonType LAUNCH_OFFLINE = new ButtonType(
            "Launch Offline",
            ButtonBar.ButtonData.OK_DONE
    );
    private static final ButtonType RETRY = new ButtonType(
            "Retry Connection",
            ButtonBar.ButtonData.OTHER
    );
    private static final ButtonType EXIT = new ButtonType(
            "Exit CraftNode",
            ButtonBar.ButtonData.CANCEL_CLOSE
    );

    private OfflineLaunchDialog() {
    }

    public static void show(Window owner, CraftNodeSession session, boolean deterministicOffline) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle("No Internet Connection");
        dialog.setHeaderText("CraftNode is currently offline");

        Label message = new Label(
                "You can continue offline and manage installed servers. Downloads, updates, "
                        + "external verification, and other internet-dependent features will be unavailable."
        );
        message.setWrapText(true);
        message.getStyleClass().add("dialog-message");

        Label retryStatus = new Label("");
        retryStatus.setWrapText(true);
        retryStatus.getStyleClass().add("muted-label");

        CheckBox remember = new CheckBox("Automatically launch offline in the future");
        VBox content = new VBox(14, message, retryStatus, remember);
        content.setPrefWidth(510);

        DialogPane pane = dialog.getDialogPane();
        pane.setContent(content);
        pane.getButtonTypes().addAll(LAUNCH_OFFLINE, RETRY, EXIT);
        String stylesheet = OfflineLaunchDialog.class.getResource(
                "/net/keeblekapa/craftnode/ui/craftnode.css"
        ).toExternalForm();
        pane.getStylesheets().add(stylesheet);
        pane.getStyleClass().add("offline-dialog");

        Button retryButton = (Button) pane.lookupButton(RETRY);
        retryButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            event.consume();
            session.setConnectivity(AppConnectivity.CHECKING);
            retryButton.setDisable(true);
            retryStatus.setText("Checking internet accessibility…");
            Platform.runLater(() -> {
                AppConnectivity result = deterministicOffline
                        ? AppConnectivity.OFFLINE
                        : AppConnectivity.ONLINE;
                session.setConnectivity(result);
                retryStatus.setText(result == AppConnectivity.ONLINE
                        ? "Connection restored. Close this dialog and continue."
                        : "Internet access is still unavailable. Local server management remains available.");
                retryButton.setDisable(false);
            });
        });

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() == EXIT) {
            Platform.exit();
            return;
        }
        if (remember.isSelected()) {
            AppPreferences current = session.preferences().current();
            session.preferences().update(ignored -> current.withConnectivityOptions(
                    false,
                    current.automaticallyReconnect(),
                    current.automaticallyResumeDownloads(),
                    current.notifyWhenConnectionLost(),
                    current.notifyWhenConnectionRestored(),
                    current.forceOfflineMode()
            ));
        }
    }
}

