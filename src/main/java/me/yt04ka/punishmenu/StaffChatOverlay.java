package me.yt04ka.punishmenu;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class StaffChatOverlay {
    private static final int MAX_MESSAGES = 6;
    private static final int PANEL_WIDTH = 230;

    // OreMine format example:
    // [13:57:07] СТАФФ ОМ [СТ.ХЕЛПЕР] <rank icon> yt04ka » message
    private static final Pattern STAFF_MARKER = Pattern.compile("СТАФФ", Pattern.CASE_INSENSITIVE);
    private static final Pattern PLAYER_TOKEN = Pattern.compile("[A-Za-z0-9_]{1,16}");
    private static final Set<String> ALLOWED = Set.of(
        "papaww", "yt04ka", "leaderggs", "frezzywhite", "loading", "kinroge",
        "sasharu", "monetkin", "russianparadise", "polishmaybe", "mrmoris", "senyabur"
    );
    private static final Deque<String> MESSAGES = new ArrayDeque<>();

    private StaffChatOverlay() {}

    /** Clear messages when leaving a server to avoid showing another server's chat. */
    public static void clear() {
        MESSAGES.clear();
    }

    public static void accept(Text message) {
        if (message == null) return;
        String raw = message.getString().replaceAll("\\s+", " ").trim();

        Matcher marker = STAFF_MARKER.matcher(raw);
        if (!marker.find()) return;

        int arrow = raw.indexOf('»', marker.end());
        if (arrow < 0 || arrow + 1 >= raw.length()) return;

        // Find the allowed staff nickname between the STAFF marker and the message arrow.
        String header = raw.substring(marker.end(), arrow);
        Matcher names = PLAYER_TOKEN.matcher(header);
        String player = null;
        while (names.find()) {
            String candidate = names.group();
            if (ALLOWED.contains(candidate.toLowerCase(Locale.ROOT))) {
                player = candidate;
            }
        }
        if (player == null) return;

        String body = raw.substring(arrow + 1).trim();
        if (body.isEmpty()) return;
        String line = player + ": " + body;
        // Repeated identical messages are valid; do not deduplicate consecutive chat lines.
        MESSAGES.addLast(line);
        while (MESSAGES.size() > MAX_MESSAGES) MESSAGES.removeFirst();
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        int x = 8;
        int y = 8;
        int lineHeight = 12;
        int height = 34 + Math.max(1, MESSAGES.size()) * lineHeight;
        context.fill(x, y, x + PANEL_WIDTH, y + height, 0xD9101820);
        context.fill(x, y, x + PANEL_WIDTH, y + 2, 0xFFEAF6FF);
        context.drawTextWithShadow(client.textRenderer, Text.literal("STAFF CHAT"), x + 8, y + 6, 0xFFFFFFFF);
        int lineY = y + 20;
        if (MESSAGES.isEmpty()) {
            context.drawTextWithShadow(client.textRenderer, Text.literal("Нет сообщений"), x + 8, lineY, 0xFFB9C7D6);
            return;
        }
        for (String line : MESSAGES) {
            String clipped = client.textRenderer.trimToWidth(line, PANEL_WIDTH - 16);
            context.drawTextWithShadow(client.textRenderer, clipped, x + 8, lineY, 0xFFEAF2FA);
            lineY += lineHeight;
        }
    }
}
