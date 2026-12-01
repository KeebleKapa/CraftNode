package net.keeblekapa.craftnode.ui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import net.keeblekapa.craftnode.application.CraftNodeSession;
import net.keeblekapa.craftnode.domain.instance.ServerInstance;
import net.keeblekapa.craftnode.domain.preferences.AppPreferences;
import net.keeblekapa.craftnode.domain.preferences.Appearance;
import net.keeblekapa.craftnode.domain.preferences.InterfaceMode;
import net.keeblekapa.craftnode.domain.preferences.ThemeFamily;
import net.keeblekapa.craftnode.domain.status.AppConnectivity;
import net.keeblekapa.craftnode.domain.status.ExternalHostingState;
import net.keeblekapa.craftnode.domain.status.ProcessState;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

public final class CraftNodeShell extends BorderPane {
    private final CraftNodeSession session;
    private final ObservableList<ServerInstance> instanceItems;
    private final ListView<ServerInstance> instanceList = new ListView<>();
    private final Label instanceHeader = new Label();
    private final Label processHeader = new Label();
    private final Label connectivityBadge = new Label();
    private final Button modeBadge = new Button();
    private final Label activityMessage = new Label("Ready. All server actions in this milestone are simulated.");
    private final StackPane pageHost = new StackPane();
    private final Map<Section, ToggleButton> navigation = new EnumMap<>(Section.class);
    private Section currentSection = Section.OVERVIEW;

    public CraftNodeShell(CraftNodeSession session) {
        this.session = session;
        this.instanceItems = FXCollections.observableArrayList(session.instances());
        getStyleClass().addAll("craftnode-root", "theme-overworld", "appearance-dark");

        setTop(createTopBar());
        setLeft(createSidebar());
        setCenter(createPageArea());
        setBottom(createFooter());

        registerListeners();
        restoreSelection();
        applyAppearance(session.preferences().current());
        refreshChrome();
        showSection(Section.OVERVIEW);
    }

    private Node createTopBar() {
        Label mark = new Label("CN");
        mark.getStyleClass().add("brand-mark");

        Label brand = new Label("CraftNode");
        brand.getStyleClass().add("brand-name");
        Label subtitle = new Label("Local Java server control");
        subtitle.getStyleClass().add("muted-label");
        VBox brandCopy = new VBox(1, brand, subtitle);

        Region brandSpacer = new Region();
        brandSpacer.setPrefWidth(22);

        instanceHeader.getStyleClass().add("top-instance-name");
        processHeader.getStyleClass().add("muted-label");
        VBox selectedCopy = new VBox(1, instanceHeader, processHeader);

        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);

        connectivityBadge.getStyleClass().addAll("status-pill", "connectivity-pill");
        modeBadge.getStyleClass().addAll("status-pill", "mode-pill");
        modeBadge.setOnAction(event -> toggleInterfaceMode());

        Button preferences = new Button("Preferences");
        preferences.getStyleClass().add("quiet-button");
        preferences.setOnAction(event -> selectSection(Section.PREFERENCES));

        HBox topBar = new HBox(
                12,
                mark,
                brandCopy,
                brandSpacer,
                selectedCopy,
                grow,
                connectivityBadge,
                modeBadge,
                preferences
        );
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12, 18, 12, 18));
        topBar.getStyleClass().add("top-bar");
        return topBar;
    }

    private Node createSidebar() {
        Label libraryTitle = new Label("SERVER LIBRARY");
        libraryTitle.getStyleClass().add("section-kicker");
        Label sample = new Label("DEVELOPMENT SAMPLE · 3 INSTANCES");
        sample.getStyleClass().add("sample-label");

        instanceList.setItems(instanceItems);
        instanceList.setCellFactory(ignored -> new InstanceCell());
        instanceList.setPrefHeight(215);
        instanceList.setMinHeight(160);
        instanceList.getStyleClass().add("instance-list");

        Button addInstance = new Button("+ New instance");
        addInstance.setMaxWidth(Double.MAX_VALUE);
        addInstance.getStyleClass().add("primary-button");
        addInstance.setOnAction(event -> showStubAlert(
                "New instance wizard",
                "The guided creation wizard is planned for the next milestone."
        ));

        VBox nav = new VBox(3);
        ToggleGroup group = new ToggleGroup();
        for (Section section : Section.values()) {
            if (section == Section.PREFERENCES) {
                continue;
            }
            ToggleButton button = navigationButton(section, group);
            navigation.put(section, button);
            nav.getChildren().add(button);
        }

        Separator separator = new Separator(Orientation.HORIZONTAL);
        ToggleButton preferences = navigationButton(Section.PREFERENCES, group);
        navigation.put(Section.PREFERENCES, preferences);

        VBox sidebar = new VBox(
                8,
                libraryTitle,
                sample,
                instanceList,
                addInstance,
                separator,
                nav,
                new Separator(),
                preferences
        );
        sidebar.setPadding(new Insets(16, 12, 16, 12));
        sidebar.setPrefWidth(255);
        sidebar.setMinWidth(230);
        sidebar.getStyleClass().add("sidebar");
        VBox.setVgrow(nav, Priority.ALWAYS);
        return sidebar;
    }

    private ToggleButton navigationButton(Section section, ToggleGroup group) {
        ToggleButton button = new ToggleButton(section.label);
        button.setToggleGroup(group);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.getStyleClass().add("navigation-button");
        button.setOnAction(event -> selectSection(section));
        return button;
    }

    private Node createPageArea() {
        ScrollPane scroll = new ScrollPane(pageHost);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("page-scroll");
        pageHost.setAlignment(Pos.TOP_LEFT);
        return scroll;
    }

    private Node createFooter() {
        Label safety = new Label("DEVELOPMENT FOUNDATION · NO REAL SERVER, FILE, FIREWALL, OR DNS ACTIONS");
        safety.getStyleClass().add("footer-safety");
        activityMessage.getStyleClass().add("footer-message");
        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);
        HBox footer = new HBox(12, safety, grow, activityMessage);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(7, 14, 7, 14));
        footer.getStyleClass().add("footer");
        return footer;
    }

    private void registerListeners() {
        instanceList.getSelectionModel().selectedItemProperty().addListener((observable, previous, selected) -> {
            if (selected == null) {
                return;
            }
            session.selectInstance(selected.id());
            refreshChrome();
            showSection(currentSection);
        });
        session.preferences().addListener(preferences -> Platform.runLater(() -> {
            applyAppearance(preferences);
            refreshChrome();
            showSection(currentSection);
        }));
        session.connectivityService().addListener(state -> Platform.runLater(() -> {
            refreshConnectivity();
            if (currentSection == Section.OVERVIEW || currentSection == Section.NETWORKING) {
                showSection(currentSection);
            }
        }));
    }

    private void restoreSelection() {
        ServerInstance selected = session.selectedInstance();
        instanceList.getSelectionModel().select(
                instanceItems.stream()
                        .filter(instance -> instance.id().equals(selected.id()))
                        .findFirst()
                        .orElse(instanceItems.getFirst())
        );
    }

    private void selectSection(Section section) {
        currentSection = section;
        ToggleButton button = navigation.get(section);
        if (button != null) {
            button.setSelected(true);
        }
        showSection(section);
    }

    private void showSection(Section section) {
        Node page = switch (section) {
            case OVERVIEW -> createOverviewPage();
            case NETWORKING -> createNetworkingPage();
            case PREFERENCES -> createPreferencesPage();
            default -> createPlaceholderPage(section);
        };
        pageHost.getChildren().setAll(page);
    }

    private Node createOverviewPage() {
        ServerInstance instance = session.selectedInstance();
        VBox page = page("Overview", "A safe development snapshot of the selected local server instance.");

        HBox hero = new HBox(24);
        hero.getStyleClass().addAll("panel", "hero-panel");
        VBox heroCopy = new VBox(7);
        HBox.setHgrow(heroCopy, Priority.ALWAYS);
        Label kicker = new Label("PRIMARY INSTANCE · LOCAL MACHINE");
        kicker.getStyleClass().add("section-kicker");
        Label name = new Label(instance.name());
        name.getStyleClass().add("page-title");
        Label metadata = new Label(
                instance.software().displayName() + " " + instance.minecraftVersion()
                        + "  ·  Java " + instance.javaVersion()
                        + "  ·  " + instance.localAddress()
        );
        metadata.getStyleClass().add("muted-label");
        metadata.setWrapText(true);
        FlowPane controls = new FlowPane(8, 8);
        Button power = new Button(instance.processState() == ProcessState.RUNNING ? "Stop server" : "Start server");
        power.getStyleClass().add(instance.processState() == ProcessState.RUNNING ? "danger-button" : "primary-button");
        power.setOnAction(event -> {
            if (instance.processState() == ProcessState.RUNNING) {
                session.simulateStopSelected();
                activityMessage.setText("Simulated stop completed. No Java process was affected.");
            } else {
                session.simulateStartSelected();
                activityMessage.setText("Simulated start completed. No Java process was launched.");
            }
            refreshAfterInstanceChange();
        });
        Button restart = new Button("Restart");
        restart.getStyleClass().add("secondary-button");
        restart.setDisable(instance.processState() != ProcessState.RUNNING);
        restart.setOnAction(event -> {
            session.simulateRestartSelected();
            activityMessage.setText("Simulated restart completed. Player countdown would happen here.");
            refreshAfterInstanceChange();
        });
        Button console = new Button("Open console");
        console.getStyleClass().add("quiet-button");
        console.setOnAction(event -> selectSection(Section.CONSOLE));
        controls.getChildren().addAll(power, restart, console);
        heroCopy.getChildren().addAll(kicker, name, metadata, controls);

        VBox playerSummary = new VBox(5);
        playerSummary.getStyleClass().add("hero-stat");
        Label playerLabel = new Label("PLAYERS ONLINE");
        playerLabel.getStyleClass().add("section-kicker");
        Label players = new Label(instance.onlinePlayers() + " / " + instance.maximumPlayers());
        players.getStyleClass().add("hero-stat-value");
        Label playerNote = new Label(instance.processState() == ProcessState.RUNNING ? "Instance is accepting local connections" : "Instance is stopped");
        playerNote.getStyleClass().add("muted-label");
        playerSummary.getChildren().addAll(playerLabel, players, playerNote);
        hero.getChildren().addAll(heroCopy, playerSummary);

        TilePane statusGrid = new TilePane(12, 12);
        statusGrid.setPrefColumns(4);
        statusGrid.setPrefTileWidth(205);
        statusGrid.getChildren().addAll(
                statusCard("Server process", instance.processState().displayName(), processTone(instance.processState()),
                        "Independent from internet access"),
                statusCard("Local network", instance.localHostingState().displayName(),
                        instance.localHostingState().displayName().equals("Active") ? "success" : "neutral",
                        instance.localAddress()),
                statusCard("External hosting", externalStatus(instance.externalHostingState()),
                        externalTone(instance.externalHostingState()),
                        session.connectivity().isOffline() ? "Cannot verify while offline" : "Advanced configuration"),
                statusCard("Application", session.connectivity().displayName(),
                        connectivityTone(session.connectivity()),
                        "Does not stop local server processes")
        );

        HBox resourcePanels = new HBox(12);
        resourcePanels.getChildren().addAll(
                metricPanel("CPU load", "18%", 0.18, "Development sample"),
                metricPanel("Memory", "2.1 / 6 GB", 0.35, "G1GC · sample"),
                metricPanel("Tick rate", "20.0 TPS", 1.0, "12.4 ms MSPT")
        );
        resourcePanels.getChildren().forEach(node -> HBox.setHgrow(node, Priority.ALWAYS));

        VBox advanced = new VBox(
                8,
                label("ADVANCED INSTANCE DETAILS", "section-kicker"),
                label("server-port=25565  ·  online-mode=true  ·  view-distance=12", "mono-label"),
                label("Startup preview: java -Xms2G -Xmx6G -jar fabric-server-launch.jar nogui", "mono-label"),
                label("These values remain active if Advanced mode is hidden.", "muted-label")
        );
        advanced.getStyleClass().addAll("panel", "advanced-panel");
        setAdvancedVisibility(advanced);

        page.getChildren().addAll(hero, statusGrid, resourcePanels, advanced);
        return page;
    }

    private Node createNetworkingPage() {
        ServerInstance instance = session.selectedInstance();
        VBox page = page(
                "Networking",
                "Local hosting is available in both modes. External hosting and DNS remain Advanced features."
        );

        HBox localCard = new HBox(16);
        localCard.setAlignment(Pos.CENTER_LEFT);
        localCard.getStyleClass().add("panel");
        VBox copy = new VBox(
                4,
                label("LOCAL CONNECTION", "section-kicker"),
                label(instance.localAddress(), "card-value"),
                label("Players on this computer or LAN can use this address.", "muted-label")
        );
        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);
        Button copyButton = new Button("Copy address");
        copyButton.getStyleClass().add("primary-button");
        copyButton.setOnAction(event -> {
            ClipboardContent content = new ClipboardContent();
            content.putString(instance.localAddress());
            Clipboard.getSystemClipboard().setContent(content);
            activityMessage.setText("Copied local address: " + instance.localAddress());
        });
        localCard.getChildren().addAll(copy, grow, copyButton);

        VBox checklist = new VBox(
                8,
                label("GUIDED STATUS", "section-kicker"),
                checklistRow("Server process", instance.processState().displayName(), instance.processState() == ProcessState.RUNNING),
                checklistRow("Local network hosting", instance.localHostingState().displayName(), instance.processState() == ProcessState.RUNNING),
                checklistRow("Internet accessibility", session.connectivity().displayName(), !session.connectivity().isOffline())
        );
        checklist.getStyleClass().add("panel");

        VBox advanced = new VBox(10);
        advanced.getStyleClass().addAll("panel", "advanced-panel");
        advanced.getChildren().addAll(
                label("EXTERNAL HOSTING · PLANNED", "section-kicker"),
                label("Custom domain", "card-heading"),
                label("play.example.com", "card-value"),
                label("Example records: A play → 203.0.113.10  ·  SRV _minecraft._tcp → port 25565", "mono-label"),
                label("This milestone does not inspect public IPs, modify DNS, configure UPnP, or change firewall rules.", "warning-copy")
        );
        setAdvancedVisibility(advanced);

        page.getChildren().addAll(localCard, checklist, advanced);
        return page;
    }

    private Node createPreferencesPage() {
        AppPreferences preferences = session.preferences().current();
        VBox page = page(
                "Application Preferences",
                "These choices apply to the CraftNode application, not to one Minecraft server."
        );

        VBox modePanel = new VBox(12);
        modePanel.getStyleClass().add("panel");
        modePanel.getChildren().addAll(
                label("INTERFACE MODE", "section-kicker"),
                label("Switching mode changes visibility only. Hidden advanced server values stay active.", "muted-label")
        );
        ToggleGroup modeGroup = new ToggleGroup();
        RadioButton basic = new RadioButton("Basic · friendly language and guided defaults");
        RadioButton advanced = new RadioButton("Advanced · raw config, JVM, networking, files, and diagnostics");
        basic.setToggleGroup(modeGroup);
        advanced.setToggleGroup(modeGroup);
        basic.setSelected(preferences.interfaceMode() == InterfaceMode.BASIC);
        advanced.setSelected(preferences.interfaceMode() == InterfaceMode.ADVANCED);
        basic.setOnAction(event -> session.setInterfaceMode(InterfaceMode.BASIC));
        advanced.setOnAction(event -> session.setInterfaceMode(InterfaceMode.ADVANCED));
        modePanel.getChildren().addAll(basic, advanced);

        VBox appearancePanel = new VBox(12);
        appearancePanel.getStyleClass().add("panel");
        appearancePanel.getChildren().add(label("APPEARANCE", "section-kicker"));
        ComboBox<ThemeFamily> themes = new ComboBox<>(
                FXCollections.observableArrayList(ThemeFamily.values())
        );
        themes.setValue(preferences.themeFamily());
        themes.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(ThemeFamily theme) {
                return theme == null ? "" : theme.displayName();
            }

            @Override
            public ThemeFamily fromString(String string) {
                return null;
            }
        });
        themes.setOnAction(event -> session.preferences().update(
                current -> current.withThemeFamily(themes.getValue())
        ));

        ToggleGroup appearanceGroup = new ToggleGroup();
        HBox appearanceChoices = new HBox(14);
        for (Appearance appearance : Appearance.values()) {
            RadioButton choice = new RadioButton(appearance.displayName());
            choice.setToggleGroup(appearanceGroup);
            choice.setUserData(appearance);
            choice.setSelected(preferences.appearance() == appearance);
            choice.setOnAction(event -> session.preferences().update(
                    current -> current.withAppearance((Appearance) choice.getUserData())
            ));
            appearanceChoices.getChildren().add(choice);
        }
        appearancePanel.getChildren().addAll(
                labeledControl("Theme family", themes),
                labeledControl("Light or dark", appearanceChoices)
        );

        VBox connectivityPanel = new VBox(5);
        connectivityPanel.getStyleClass().add("panel");
        connectivityPanel.getChildren().addAll(
                label("CONNECTIVITY", "section-kicker"),
                label("Offline operation never changes server.properties online-mode.", "muted-label")
        );
        CheckBox prompt = preferenceCheckBox(
                "Prompt before launching offline",
                preferences.promptBeforeOfflineLaunch()
        );
        CheckBox reconnect = preferenceCheckBox(
                "Automatically reconnect",
                preferences.automaticallyReconnect()
        );
        CheckBox resume = preferenceCheckBox(
                "Automatically resume downloads",
                preferences.automaticallyResumeDownloads()
        );
        CheckBox notifyLost = preferenceCheckBox(
                "Notify when connection is lost",
                preferences.notifyWhenConnectionLost()
        );
        CheckBox notifyRestored = preferenceCheckBox(
                "Notify when connection is restored",
                preferences.notifyWhenConnectionRestored()
        );
        CheckBox forceOffline = preferenceCheckBox(
                "Force offline mode",
                preferences.forceOfflineMode()
        );
        Consumer<Boolean> saveConnectivity = ignored -> {
            session.preferences().update(current -> current.withConnectivityOptions(
                    prompt.isSelected(),
                    reconnect.isSelected(),
                    resume.isSelected(),
                    notifyLost.isSelected(),
                    notifyRestored.isSelected(),
                    forceOffline.isSelected()
            ));
            session.setConnectivity(forceOffline.isSelected()
                    ? AppConnectivity.FORCED_OFFLINE
                    : AppConnectivity.ONLINE);
        };
        for (CheckBox checkBox : new CheckBox[]{
                prompt, reconnect, resume, notifyLost, notifyRestored, forceOffline
        }) {
            checkBox.setOnAction(event -> saveConnectivity.accept(checkBox.isSelected()));
        }
        connectivityPanel.getChildren().addAll(
                prompt,
                reconnect,
                resume,
                notifyLost,
                notifyRestored,
                new Separator(),
                forceOffline
        );

        page.getChildren().addAll(modePanel, appearancePanel, connectivityPanel);
        return page;
    }

    private Node createPlaceholderPage(Section section) {
        VBox page = page(section.label, section.description);
        VBox notice = new VBox(
                10,
                label("FOUNDATION PLACEHOLDER", "section-kicker"),
                label(section.placeholderHeadline, "card-value"),
                label(section.placeholderDetail, "muted-label")
        );
        notice.getStyleClass().add("panel");

        FlowPane actions = new FlowPane(8, 8);
        Button preview = new Button("Preview planned flow");
        preview.getStyleClass().add("primary-button");
        preview.setOnAction(event -> showStubAlert(
                section.label,
                section.placeholderDetail + "\n\nNo server or filesystem state was changed."
        ));
        Button returnButton = new Button("Return to overview");
        returnButton.getStyleClass().add("quiet-button");
        returnButton.setOnAction(event -> selectSection(Section.OVERVIEW));
        actions.getChildren().addAll(preview, returnButton);
        notice.getChildren().add(actions);

        VBox advanced = new VBox(
                7,
                label("ADVANCED MODE", "section-kicker"),
                label("The raw controls for this section will be implemented behind tested service boundaries.", "mono-label"),
                label("Switching back to Basic mode will hide them without clearing their values.", "muted-label")
        );
        advanced.getStyleClass().addAll("panel", "advanced-panel");
        setAdvancedVisibility(advanced);

        page.getChildren().addAll(notice, advanced);
        return page;
    }

    private VBox page(String title, String description) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("page-title");
        Label descriptionLabel = new Label(description);
        descriptionLabel.setWrapText(true);
        descriptionLabel.getStyleClass().add("page-description");
        VBox page = new VBox(14, titleLabel, descriptionLabel);
        page.setPadding(new Insets(26));
        page.setMaxWidth(1320);
        page.getStyleClass().add("page");
        return page;
    }

    private Node statusCard(String label, String value, String tone, String detail) {
        VBox card = new VBox(
                6,
                label(label.toUpperCase(), "section-kicker"),
                label(value, "card-value"),
                label(detail, "muted-label")
        );
        card.getStyleClass().addAll("status-card", "tone-" + tone);
        return card;
    }

    private Node metricPanel(String title, String value, double progress, String note) {
        VBox card = new VBox(
                7,
                label(title.toUpperCase(), "section-kicker"),
                label(value, "card-value")
        );
        ProgressBar bar = new ProgressBar(progress);
        bar.setMaxWidth(Double.MAX_VALUE);
        card.getChildren().addAll(bar, label(note, "muted-label"));
        card.getStyleClass().add("panel");
        card.setMinWidth(180);
        return card;
    }

    private Node checklistRow(String label, String value, boolean positive) {
        Label mark = new Label(positive ? "✓" : "!");
        mark.getStyleClass().addAll("check-mark", positive ? "check-positive" : "check-warning");
        Label title = new Label(label);
        title.getStyleClass().add("card-heading");
        Label state = new Label(value);
        state.getStyleClass().add("muted-label");
        VBox copy = new VBox(1, title, state);
        HBox row = new HBox(10, mark, copy);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("check-row");
        return row;
    }

    private Node labeledControl(String title, Node control) {
        VBox box = new VBox(5, label(title, "card-heading"), control);
        return box;
    }

    private CheckBox preferenceCheckBox(String text, boolean selected) {
        CheckBox checkBox = new CheckBox(text);
        checkBox.setSelected(selected);
        return checkBox;
    }

    private Label label(String text, String styleClass) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add(styleClass);
        return label;
    }

    private void setAdvancedVisibility(Node node) {
        boolean visible = session.interfaceMode() == InterfaceMode.ADVANCED;
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private void toggleInterfaceMode() {
        session.setInterfaceMode(session.interfaceMode() == InterfaceMode.BASIC
                ? InterfaceMode.ADVANCED
                : InterfaceMode.BASIC);
        activityMessage.setText(
                session.interfaceMode().displayName()
                        + " mode enabled. Server configuration values were not changed."
        );
    }

    private void refreshAfterInstanceChange() {
        ServerInstance selected = session.selectedInstance();
        instanceItems.setAll(session.instances());
        instanceList.getSelectionModel().select(
                instanceItems.stream()
                        .filter(instance -> instance.id().equals(selected.id()))
                        .findFirst()
                        .orElse(null)
        );
        instanceList.refresh();
        refreshChrome();
        showSection(currentSection);
    }

    private void refreshChrome() {
        ServerInstance instance = session.selectedInstance();
        instanceHeader.setText(instance.name());
        processHeader.setText(
                "● " + instance.processState().displayName()
                        + "  ·  " + instance.software().displayName()
                        + " " + instance.minecraftVersion()
        );
        modeBadge.setText(session.interfaceMode().displayName() + " mode");
        modeBadge.getStyleClass().removeAll("basic-mode", "advanced-mode");
        modeBadge.getStyleClass().add(
                session.interfaceMode() == InterfaceMode.ADVANCED ? "advanced-mode" : "basic-mode"
        );
        refreshConnectivity();
    }

    private void refreshConnectivity() {
        AppConnectivity state = session.connectivity();
        connectivityBadge.setText("● " + state.displayName());
        connectivityBadge.getStyleClass().removeAll(
                "connectivity-online",
                "connectivity-offline",
                "connectivity-checking"
        );
        connectivityBadge.getStyleClass().add(switch (state) {
            case ONLINE -> "connectivity-online";
            case CHECKING -> "connectivity-checking";
            case OFFLINE, FORCED_OFFLINE -> "connectivity-offline";
        });
    }

    private void applyAppearance(AppPreferences preferences) {
        getStyleClass().removeIf(style -> style.startsWith("theme-") || style.startsWith("appearance-"));
        getStyleClass().add("theme-" + preferences.themeFamily().name().toLowerCase().replace('_', '-'));
        Appearance appearance = preferences.appearance() == Appearance.SYSTEM
                ? Appearance.DARK
                : preferences.appearance();
        getStyleClass().add("appearance-" + appearance.name().toLowerCase());
    }

    private String externalStatus(ExternalHostingState state) {
        if (session.connectivity().isOffline() && state != ExternalHostingState.DISABLED) {
            return "Unverified";
        }
        return state.displayName();
    }

    private String externalTone(ExternalHostingState state) {
        if (session.connectivity().isOffline() && state != ExternalHostingState.DISABLED) {
            return "warning";
        }
        return state == ExternalHostingState.AVAILABLE ? "success"
                : state == ExternalHostingState.UNAVAILABLE ? "danger"
                : "neutral";
    }

    private String processTone(ProcessState state) {
        return switch (state) {
            case RUNNING -> "success";
            case STARTING, STOPPING -> "warning";
            case CRASHED -> "danger";
            case STOPPED -> "neutral";
        };
    }

    private String connectivityTone(AppConnectivity state) {
        return switch (state) {
            case ONLINE -> "success";
            case CHECKING -> "warning";
            case OFFLINE, FORCED_OFFLINE -> "danger";
        };
    }

    private void showStubAlert(String title, String detail) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("CraftNode Development Foundation");
        alert.setHeaderText(title);
        alert.setContentText(detail);
        alert.getDialogPane().getStylesheets().add(
                CraftNodeShell.class.getResource("craftnode.css").toExternalForm()
        );
        alert.showAndWait();
    }

    private final class InstanceCell extends ListCell<ServerInstance> {
        @Override
        protected void updateItem(ServerInstance instance, boolean empty) {
            super.updateItem(instance, empty);
            if (empty || instance == null) {
                setGraphic(null);
                setText(null);
                return;
            }
            Label name = new Label(instance.name());
            name.getStyleClass().add("instance-name");
            Label metadata = new Label(
                    "● " + instance.processState().displayName()
                            + " · " + instance.software().displayName()
            );
            metadata.getStyleClass().add(
                    instance.processState() == ProcessState.RUNNING
                            ? "instance-running"
                            : "muted-label"
            );
            setGraphic(new VBox(2, name, metadata));
        }
    }

    private enum Section {
        OVERVIEW("Overview", "Instance health and common controls",
                "Overview is active.", "The overview is implemented in this milestone."),
        CONSOLE("Console", "Live server output and commands",
                "Console service boundary is ready for the process milestone.",
                "A production console will stream stdout/stderr and validate commands without blocking JavaFX."),
        PLAYERS("Players", "Roles, allowlist, operators, bans, and activity",
                "Player management will be driven by server commands and cached identity data.",
                "No player action is sent by this foundation."),
        WORLDS("Worlds", "World saves, dimensions, imports, and snapshots",
                "World safety comes before file operations.",
                "The future implementation will stop or snapshot active worlds before moves, restores, or exports."),
        MODS("Mods & Plugins", "Installed content, compatibility, and updates",
                "Provider integrations are intentionally offline in this milestone.",
                "Modrinth, CurseForge, and direct provider references will sit behind permission-aware services."),
        FILES("Files", "Safe file browsing and structured configuration editors",
                "Structured editors will explain properties instead of exposing only raw text.",
                "Raw editing, validation, recovery copies, and restart indicators are planned for Advanced mode."),
        BACKUPS("Backups", "Restore points, schedules, verification, and retention",
                "Backup scheduling is not active yet.",
                "The implementation will use atomic snapshots, checksums, retention rules, and restore safeguards."),
        NETWORKING("Networking", "LAN, external hosting, domains, and diagnostics",
                "Local network status is implemented.", "Advanced external hosting is planned."),
        SETTINGS("Server Settings", "Friendly settings plus complete advanced configuration",
                "Settings storage will be per instance.",
                "Basic and Advanced views will edit one canonical configuration without losing hidden values."),
        PREFERENCES("Application Preferences", "Global interface, appearance, and connectivity behavior",
                "Preferences are implemented.", "Preferences are stored outside individual server settings.");

        private final String label;
        private final String description;
        private final String placeholderHeadline;
        private final String placeholderDetail;

        Section(String label, String description, String placeholderHeadline, String placeholderDetail) {
            this.label = label;
            this.description = description;
            this.placeholderHeadline = placeholderHeadline;
            this.placeholderDetail = placeholderDetail;
        }
    }
}
