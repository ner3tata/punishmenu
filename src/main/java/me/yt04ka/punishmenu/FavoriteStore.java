package me.yt04ka.punishmenu;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;

/** Persists favorite punishment rules locally. */
public final class FavoriteStore {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
        .resolve("punishmenu-favorites.txt");
    private static final Set<String> FAVORITES = new LinkedHashSet<>();
    private static boolean loaded;

    private FavoriteStore() {}

    public static synchronized boolean isFavorite(String key) {
        load();
        return FAVORITES.contains(key);
    }

    public static synchronized void toggle(String key) {
        load();
        if (!FAVORITES.add(key)) FAVORITES.remove(key);
        save();
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        if (!Files.exists(FILE)) return;
        try {
            FAVORITES.addAll(Files.readAllLines(FILE, StandardCharsets.UTF_8));
        } catch (IOException exception) {
            System.getLogger(FavoriteStore.class.getName()).log(
                System.Logger.Level.WARNING, "Could not read local settings from " + FILE, exception);
        }
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.write(FILE, FAVORITES, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.getLogger(FavoriteStore.class.getName()).log(
                System.Logger.Level.WARNING, "Could not save local settings to " + FILE, exception);
        }
    }
}
