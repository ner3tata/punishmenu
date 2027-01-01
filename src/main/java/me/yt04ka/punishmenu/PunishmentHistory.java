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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

/** Local all-time punishment records created by this client. */
public final class PunishmentHistory {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
        .resolve("punishmenu-player-history.txt");
    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.systemDefault());
    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static boolean loaded;

    private PunishmentHistory() {}

    public record Entry(String player, String type, String rule, String duration, long timestamp) {
        public String date() {
            return DATE_FORMAT.format(Instant.ofEpochMilli(timestamp));
        }
    }

    public record RuleStat(String rule, int count, String type) {}

    /** Snapshot of all locally sent punishment commands. */
    public static synchronized List<Entry> entries() {
        load();
        return Collections.unmodifiableList(new ArrayList<>(ENTRIES));
    }

    public static synchronized void clearAll() {
        load();
        ENTRIES.clear();
        MuteHistory.clear();
        save();
    }

    /** Removes one selected punishment from the local journal. */
    public static synchronized void remove(Entry entry) {
        if (entry == null) return;
        load();
        ENTRIES.remove(entry);
        save();
    }

    public static synchronized List<Entry> forPlayer(String player) {
        load();
        List<Entry> result = new ArrayList<>();
        for (Entry entry : ENTRIES) {
            if (entry.player().equalsIgnoreCase(player)) result.add(entry);
        }
        return Collections.unmodifiableList(result);
    }

    /** Returns only rules that have actually been recorded for this player. */
    public static synchronized List<RuleStat> rulesForPlayer(String player) {
        Map<String, int[]> counts = new LinkedHashMap<>();
        for (Entry entry : forPlayer(player)) {
            String key = entry.type() + "|" + entry.rule();
            int[] value = counts.computeIfAbsent(key, ignored -> new int[1]);
            value[0]++;
        }
        List<RuleStat> result = new ArrayList<>();
        for (Map.Entry<String, int[]> item : counts.entrySet()) {
            int split = item.getKey().indexOf('|');
            result.add(new RuleStat(item.getKey().substring(split + 1), item.getValue()[0],
                item.getKey().substring(0, split)));
        }
        return Collections.unmodifiableList(result);
    }


    /** Removes only mute records for a player after an unmute command; bans remain intact. */
    public static synchronized void clearMutesForPlayer(String player) {
        if (player == null || player.isBlank()) return;
        load();
        String normalized = player.trim();
        ENTRIES.removeIf(entry -> entry.type().equalsIgnoreCase("МУТ")
            && entry.player().equalsIgnoreCase(normalized));
        MuteHistory.removePlayer(normalized);
        save();
    }

    /** Removes only the locally recorded punishments for the requested player. */
    public static synchronized void clearPlayer(String player) {
        if (player == null || player.isBlank()) return;
        load();
        String normalized = player.trim();
        ENTRIES.removeIf(entry -> entry.player().equalsIgnoreCase(normalized));
        MuteHistory.removePlayer(normalized);
        save();
    }

    public static synchronized void add(String player, String type, String rule, String duration) {
        load();
        ENTRIES.add(0, new Entry(player, type, rule, duration, System.currentTimeMillis()));
        save();
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        if (Files.exists(FILE)) {
            try {
                for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                    String[] p = line.split("\\|", -1);
                    if (p.length != 5) continue;
                    try {
                        ENTRIES.add(new Entry(decode(p[1]), decode(p[2]), decode(p[3]),
                            decode(p[4]), Long.parseLong(p[0])));
                    } catch (IllegalArgumentException ignored) {
                        // Skip malformed records.
                    }
                }
            } catch (IOException exception) {
                System.getLogger(PunishmentHistory.class.getName()).log(
                    System.Logger.Level.WARNING, "Could not read local punishment history from " + FILE, exception);
            }
            return;
        }

        // One-time migration of older local mute records so the new player view
        // includes the punishments already collected by previous mod versions.
        for (MuteHistory.Entry old : MuteHistory.entries()) {
            ENTRIES.add(new Entry(old.player(), "МУТ", old.reason(), old.duration(), old.timestamp()));
        }
        if (!ENTRIES.isEmpty()) save();
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            List<String> lines = new ArrayList<>();
            for (Entry entry : ENTRIES) {
                lines.add(entry.timestamp() + "|" + encode(entry.player()) + "|"
                    + encode(entry.type()) + "|" + encode(entry.rule()) + "|"
                    + encode(entry.duration()));
            }
            Files.write(FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.getLogger(PunishmentHistory.class.getName()).log(
                System.Logger.Level.WARNING, "Could not save local punishment history to " + FILE, exception);
        }
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }
}