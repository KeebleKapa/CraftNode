package net.keeblekapa.craftnode.domain.preferences;

import net.keeblekapa.craftnode.domain.instance.InstanceId;

import java.util.Objects;
import java.util.Optional;

public record AppPreferences(
        InterfaceMode interfaceMode,
        ThemeFamily themeFamily,
        Appearance appearance,
        boolean promptBeforeOfflineLaunch,
        boolean automaticallyReconnect,
        boolean automaticallyResumeDownloads,
        boolean notifyWhenConnectionLost,
        boolean notifyWhenConnectionRestored,
        boolean forceOfflineMode,
        Optional<InstanceId> lastSelectedInstance
) {
    public AppPreferences {
        Objects.requireNonNull(interfaceMode, "interfaceMode");
        Objects.requireNonNull(themeFamily, "themeFamily");
        Objects.requireNonNull(appearance, "appearance");
        Objects.requireNonNull(lastSelectedInstance, "lastSelectedInstance");
    }

    public static AppPreferences defaults() {
        return new AppPreferences(
                InterfaceMode.BASIC,
                ThemeFamily.OVERWORLD,
                Appearance.DARK,
                true,
                true,
                true,
                true,
                false,
                false,
                Optional.empty()
        );
    }

    public AppPreferences withInterfaceMode(InterfaceMode mode) {
        return new AppPreferences(
                mode, themeFamily, appearance, promptBeforeOfflineLaunch,
                automaticallyReconnect, automaticallyResumeDownloads,
                notifyWhenConnectionLost, notifyWhenConnectionRestored,
                forceOfflineMode, lastSelectedInstance
        );
    }

    public AppPreferences withThemeFamily(ThemeFamily theme) {
        return new AppPreferences(
                interfaceMode, theme, appearance, promptBeforeOfflineLaunch,
                automaticallyReconnect, automaticallyResumeDownloads,
                notifyWhenConnectionLost, notifyWhenConnectionRestored,
                forceOfflineMode, lastSelectedInstance
        );
    }

    public AppPreferences withAppearance(Appearance newAppearance) {
        return new AppPreferences(
                interfaceMode, themeFamily, newAppearance, promptBeforeOfflineLaunch,
                automaticallyReconnect, automaticallyResumeDownloads,
                notifyWhenConnectionLost, notifyWhenConnectionRestored,
                forceOfflineMode, lastSelectedInstance
        );
    }

    public AppPreferences withConnectivityOptions(
            boolean prompt,
            boolean reconnect,
            boolean resumeDownloads,
            boolean notifyLost,
            boolean notifyRestored,
            boolean forceOffline
    ) {
        return new AppPreferences(
                interfaceMode, themeFamily, appearance, prompt, reconnect,
                resumeDownloads, notifyLost, notifyRestored, forceOffline,
                lastSelectedInstance
        );
    }

    public AppPreferences withLastSelectedInstance(InstanceId id) {
        return new AppPreferences(
                interfaceMode, themeFamily, appearance, promptBeforeOfflineLaunch,
                automaticallyReconnect, automaticallyResumeDownloads,
                notifyWhenConnectionLost, notifyWhenConnectionRestored,
                forceOfflineMode, Optional.ofNullable(id)
        );
    }
}

