package me.yt04ka.punishmenu;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class StaffChatOverlay {
    private static final int MAX_MESSAGES = 6;
    private static final int PANEL_WIDTH = 230;
    private static final Pattern STAFF_LINE = Pattern.compile(
        "^(?:\\[\\s*(?:SC|STAFF\\s*CHAT|STAFF)\\s*\\]|<\\s*(?:SC|STAFF\\s*CHAT)\\s*>|(?:SC|STAFF\\s*CHAT)\\s*[|:])\\s*([A-Za-z0-9_]{1,16})\\s*[:»>]\\s*(.+)$",
        Pattern.CASE_INSENSITIVE
    );
    private static final java.util.Set<String> ALLOWED = java.util.Set.of(
        "papaww", "yt04ka", "leaderggs", "frezzywhite", "loading", "kinroge",
        "sasharu", "monetkin", "russianparadise", "polishmaybe", "mrmoris", "senyabur"
    );
    private static final Deque<String> MESSAGES = new ArrayDeque<>();

    private StaffChatOverlay() {}

    public static void accept(Text message) {
        if (message == null) return;
        String raw = message.getString().replaceAll("\\s+", " ").trim();
        Matcher matcher = STAFF_LINE.matcher(raw);
        if (!matcher.matches()) return;
        String player = matcher.group(1);
        if (!ALLOWED.contains(player.toLowerCase(Locale.ROOT))) return;
        String line = player + ": " + matcher.group(2).trim();
        if (line.endsWith(":")) return;
        if (!MESSAGES.isEmpty() && MESSAGES.peekLast().equals(line)) return;
        MESSAGES.addLast(line);
        while (MESSAGES.size() > MAX_MESSAGES) MESSAGES.removeFirst();
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || MESSAGES.isEmpty()) return;
        int x = 8;
        int y = 8;
        int lineHeight = 12;
        int height = 22 + MESSAGES.size() * lineHeight;
        context.fill(x, y, x + PANEL_WIDTH, y + height, 0xD9101820);
        context.fill(x, y, x + PANEL_WIDTH, y + 2, 0xFFEAF6FF);
        context.drawTextWithShadow(client.textRenderer, Text.literal("STAFF CHAT"), x + 8, y + 6, 0xFFFFFFFF);
        int lineY = y + 20;
        for (String line : MESSAGES) {
            String clipped = client.textRenderer.trimToWidth(line, PANEL_WIDTH - 16);
            context.drawTextWithShadow(client.textRenderer, clipped, x + 8, lineY, 0xFFEAF2FA);
            lineY += lineHeight;
        }
    }
}
