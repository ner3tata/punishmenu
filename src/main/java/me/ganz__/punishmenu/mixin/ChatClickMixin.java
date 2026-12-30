package me.ganz__.punishmenu.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.client.network.PlayerListEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatClickMixin {
    private record StyledRange(int start, int end, boolean red) {}
    private record WordAtMouse(String word, boolean highlighted, int start) {}

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void punishmenu$onChatClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button != 1) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.inGameHud == null || client.getNetworkHandler() == null) return;

        ChatHud hud = client.inGameHud.getChatHud();
        ChatHudAccessor accessor = (ChatHudAccessor) hud;
        double x = accessor.punishmenu$toChatLineX(mouseX);
        double y = accessor.punishmenu$toChatLineY(mouseY);
        int index = accessor.punishmenu$getMessageLineIndex(x, y);
        List<ChatHudLine.Visible> lines = accessor.punishmenu$getVisibleMessages();
        if (index < 0 || index >= lines.size()) return;

        OrderedText ordered = lines.get(index).content();
        WordAtMouse clicked = punishmenu$getWordAtX(client.textRenderer, ordered, (int) x);
        if (clicked == null) return;

        // Preserve the original click-on-player-name behavior.
        if (!clicked.highlighted()
            && client.getNetworkHandler().getPlayerListEntry(clicked.word()) != null) {
            client.setScreen(new me.ganz__.punishmenu.PunishScreenMenu(clicked.word()));
            cir.setReturnValue(true);
            return;
        }

        // AlphaStaff renders configured prohibited words in a red style.
        if (clicked.highlighted()) {
            String fullLine = punishmenu$plainText(ordered);
            String author = punishmenu$findMessageAuthor(client, fullLine, clicked.start());
            if (author != null) {
                client.setScreen(new me.ganz__.punishmenu.QuickMuteScreen(author));
                cir.setReturnValue(true);
            }
        }
    }

    private WordAtMouse punishmenu$getWordAtX(TextRenderer renderer, OrderedText ordered, int mouseX) {
        StringBuilder text = new StringBuilder();
        List<StyledRange> ranges = new ArrayList<>();
        ordered.accept((index, style, codePoint) -> {
            int start = text.length();
            text.appendCodePoint(codePoint);
            ranges.add(new StyledRange(start, text.length(), punishmenu$isHighlightRed(style)));
            return true;
        });

        Matcher matcher = Pattern.compile("\\S+").matcher(text);
        while (matcher.find()) {
            int left = renderer.getWidth(text.substring(0, matcher.start()));
            int right = left + renderer.getWidth(matcher.group());
            if (mouseX >= left && mouseX <= right) {
                boolean red = false;
                for (StyledRange range : ranges) {
                    if (range.end() > matcher.start() && range.start() < matcher.end() && range.red()) {
                        red = true;
                        break;
                    }
                }
                return new WordAtMouse(matcher.group(), red, matcher.start());
            }
        }
        return null;
    }

    private boolean punishmenu$isHighlightRed(Style style) {
        if (style == null || style.getColor() == null) return false;
        int rgb = style.getColor().getRgb();
        int red = (rgb >> 16) & 0xFF;
        int green = (rgb >> 8) & 0xFF;
        int blue = rgb & 0xFF;
        return red >= 150 && red > green * 1.35 && red > blue * 1.35;
    }

    private String punishmenu$plainText(OrderedText ordered) {
        StringBuilder text = new StringBuilder();
        ordered.accept((index, style, codePoint) -> {
            text.appendCodePoint(codePoint);
            return true;
        });
        return text.toString();
    }

    private String punishmenu$findMessageAuthor(MinecraftClient client, String line, int beforeIndex) {
        String beforeWord = line.substring(0, Math.min(beforeIndex, line.length()));
        String found = null;
        int latestIndex = -1;
        for (PlayerListEntry entry : client.getNetworkHandler().getPlayerList()) {
            String name = entry.getProfile().getName();
            Matcher matcher = Pattern.compile("(?<![A-Za-z0-9_])" + Pattern.quote(name) + "(?![A-Za-z0-9_])")
                .matcher(beforeWord);
            if (matcher.find() && matcher.start() > latestIndex) {
                latestIndex = matcher.start();
                found = name;
            }
        }
        return found;
    }
}
