package me.yt04ka.punishmenu;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;

/** Local history of mute commands sent from the moderation menu. */
public final class MuteHistory {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
        .resolve("punishmenu-mute-history.txt");
    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.systemDefault());
    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static boolean loaded;

    private MuteHistory() {}

    public record Entry(String player, String duration, String reason, long timestamp) {
        public String date() {
            return DATE_FORMAT.format(Instant.ofEpochMilli(timestamp));
        }
    }

    public static synchronized List<Entry> entries() {
        load();
        return Collections.unmodifiableList(new ArrayList<>(ENTRIES));
    }

    public static synchronized void clear() {
        load();
        ENTRIES.clear();
        save();
    }

    /** Removes all local mute records for a player when their history is explicitly cleared. */
    public static synchronized void removePlayer(String player) {
        if (player == null || player.isBlank()) return;
        load();
        String normalized = player.trim();
        ENTRIES.removeIf(entry -> entry.player().equalsIgnoreCase(normalized));
        save();
    }

    public static synchronized void add(String player, String duration, String reason) {
        load();
        ENTRIES.add(0, new Entry(player, duration, reason, System.currentTimeMillis()));
        save();
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        if (!Files.exists(FILE)) return;
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] parts = line.split("\\|", -1);
                if (parts.length != 4) continue;
                try {
                    ENTRIES.add(new Entry(decode(parts[1]), decode(parts[2]),
                        decode(parts[3]), Long.parseLong(parts[0])));
                } catch (IllegalArgumentException ignored) {
                    // Ignore a malformed history row and continue loading the rest.
                }
            }
        } catch (IOException exception) {
            System.getLogger(MuteHistory.class.getName()).log(
                System.Logger.Level.WARNING, "Could not read local mute history from " + FILE, exception);
        }
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            List<String> lines = new ArrayList<>();
            for (Entry entry : ENTRIES) {
                lines.add(entry.timestamp() + "|" + encode(entry.player()) + "|"
                    + encode(entry.duration()) + "|" + encode(entry.reason()));
            }
            Files.write(FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.getLogger(MuteHistory.class.getName()).log(
                System.Logger.Level.WARNING, "Could not save local mute history to " + FILE, exception);
        }
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }
}
