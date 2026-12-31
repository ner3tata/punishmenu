package me.yt04ka.punishmenu;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Stores whether local mute confirmation messages are enabled. */
public final class MuteNoticeSettings {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
        .resolve("punishmenu-notifications.txt");
    private static boolean loaded;
    private static boolean enabled = true;

    private MuteNoticeSettings() {}

    public static synchronized boolean isEnabled() {
        load();
        return enabled;
    }

    public static synchronized void toggle() {
        load();
        enabled = !enabled;
        save();
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        if (!Files.exists(FILE)) return;
        try {
            enabled = Boolean.parseBoolean(Files.readString(FILE, StandardCharsets.UTF_8).trim());
        } catch (IOException exception) {
            System.getLogger(MuteNoticeSettings.class.getName()).log(
                System.Logger.Level.WARNING, "Could not read notification settings from " + FILE, exception);
        }
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, Boolean.toString(enabled), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.getLogger(MuteNoticeSettings.class.getName()).log(
                System.Logger.Level.WARNING, "Could not save notification settings to " + FILE, exception);
        }
    }
}