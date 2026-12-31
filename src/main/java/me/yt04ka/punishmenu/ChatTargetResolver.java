package me.yt04ka.punishmenu;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import me.yt04ka.punishmenu.mixin.ChatHudAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.text.OrderedText;

public final class ChatTargetResolver {
    private ChatTargetResolver() {}

    public static String getHoveredPlayer(MinecraftClient client, double mouseX, double mouseY) {
        if (client.inGameHud == null || client.getNetworkHandler() == null) return null;
        ChatHudAccessor accessor = (ChatHudAccessor) client.inGameHud.getChatHud();
        double x = accessor.punishmenu$toChatLineX(mouseX);
        double y = accessor.punishmenu$toChatLineY(mouseY);
        int index = accessor.punishmenu$getMessageLineIndex(x, y);
        var lines = accessor.punishmenu$getVisibleMessages();
        if (index < 0 || index >= lines.size()) return null;
        OrderedText ordered = lines.get(index).content();
        StringBuilder text = new StringBuilder();
        ordered.accept((charIndex, style, codePoint) -> { text.appendCodePoint(codePoint); return true; });
        Matcher matcher = Pattern.compile("\\S+").matcher(text);
        while (matcher.find()) {
            int left = client.textRenderer.getWidth(text.substring(0, matcher.start()));
            int right = left + client.textRenderer.getWidth(matcher.group());
            if (x < left || x > right) continue;
            String candidate = matcher.group().replaceAll("^[^A-Za-z0-9_]+|[^A-Za-z0-9_]+$", "");
            return candidate.matches("[A-Za-z0-9_]{1,16}")
                && client.getNetworkHandler().getPlayerListEntry(candidate) != null ? candidate : null;
        }
        return null;
    }
}
