package me.yt04ka.punishmenu.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import me.yt04ka.punishmenu.PunishScreenMenu;
import me.yt04ka.punishmenu.PunishmentHistory;
import me.yt04ka.punishmenu.MuteHistory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatClickMixin {
    @Unique private String punishmenu$hoverTarget;
    @Unique private int punishmenu$buttonX;
    @Unique private int punishmenu$buttonY;
    @Unique private static final int PUNISHMENU_BUTTON_W = 30;
    @Unique private static final int PUNISHMENU_BUTTON_H = 14;

    private record StyledRange(int start, int end, boolean red) {}
    private record WordAtMouse(String word, boolean highlighted, int start) {}

    @Inject(method = "render", at = @At("TAIL"))
    private void punishmenu$renderQuickChoices(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.inGameHud == null || client.getNetworkHandler() == null) return;

        if (punishmenu$hoverTarget != null && punishmenu$isOverButtons(mouseX, mouseY)) {
            punishmenu$drawButtons(context, mouseX, mouseY);
            return;
        }

        String target = punishmenu$getHighlightedTarget(client, mouseX, mouseY);
        if (target == null) {
            punishmenu$hoverTarget = null;
            return;
        }
        punishmenu$hoverTarget = target;
        punishmenu$buttonX = Math.max(2, Math.min(mouseX - 33, ((ChatScreen)(Object)this).width - 66 - 2));
        punishmenu$buttonY = Math.max(2, mouseY - 19);
        punishmenu$drawButtons(context, mouseX, mouseY);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void punishmenu$onChatClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button != 0 && button != 1) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.inGameHud == null || client.getNetworkHandler() == null) return;

        if (button == 0 && punishmenu$hoverTarget != null && punishmenu$isOverButtons((int)mouseX, (int)mouseY)) {
            int relativeX = (int)mouseX - punishmenu$buttonX;
            String duration = relativeX < PUNISHMENU_BUTTON_W + 3 ? "3h" : "2h";
            String reason = relativeX < PUNISHMENU_BUTTON_W + 3
                ? "5.6. Оскорбительное поведение" : "5.7. Аморальное поведение";
            String target = punishmenu$hoverTarget;
            client.getNetworkHandler().sendChatCommand("tempmute " + target + " " + duration + " " + reason);
            punishmenu$hoverTarget = null;
            cir.setReturnValue(true);
            return;
        }

        String target = punishmenu$getHighlightedTarget(client, mouseX, mouseY);
        if (target != null) return;

        ChatHud hud = client.inGameHud.getChatHud();
        ChatHudAccessor accessor = (ChatHudAccessor) hud;
        double x = accessor.punishmenu$toChatLineX(mouseX);
        double y = accessor.punishmenu$toChatLineY(mouseY);
        int index = accessor.punishmenu$getMessageLineIndex(x, y);
        List<ChatHudLine.Visible> lines = accessor.punishmenu$getVisibleMessages();
        if (index < 0 || index >= lines.size()) return;
        OrderedText clickedLine = lines.get(index).content();
        WordAtMouse clicked = punishmenu$getWordAtX(client.textRenderer, clickedLine, (int)x);
        String clickedName = clicked == null ? null : clicked.word().replaceAll("^[^A-Za-z0-9_]+|[^A-Za-z0-9_]+$", "");

        // The server's green "РАЗМУТИТЬ" chat action may be handled by vanilla
        // without passing through sendChatCommand on every client/version.
        // Clear the matching local mute entry directly when that exact action is clicked.
        if (button == 0 && clicked != null && clicked.word().replaceAll("[^\\p{L}]", "")
            .equalsIgnoreCase("РАЗМУТИТЬ")) {
            String line = punishmenu$plainText(clickedLine);
            Matcher unmuteMatcher = Pattern.compile("(?i)Игрок\\s+([A-Za-z0-9_]{3,16})\\s+успешно\\s+наказан").matcher(line);
            if (unmuteMatcher.find()) {
                PunishmentHistory.clearMutesForPlayer(unmuteMatcher.group(1));
            }
        }
        if (clicked != null && !clicked.highlighted() && !clickedName.isEmpty()
            && client.getNetworkHandler().getPlayerListEntry(clickedName) != null) {
            client.setScreen(new PunishScreenMenu(clickedName));
            cir.setReturnValue(true);
        }
    }

    @Unique
    private String punishmenu$getHighlightedTarget(MinecraftClient client, double mouseX, double mouseY) {
        ChatHud hud = client.inGameHud.getChatHud();
        ChatHudAccessor accessor = (ChatHudAccessor) hud;
        double x = accessor.punishmenu$toChatLineX(mouseX);
        double y = accessor.punishmenu$toChatLineY(mouseY);
        int index = accessor.punishmenu$getMessageLineIndex(x, y);
        List<ChatHudLine.Visible> lines = accessor.punishmenu$getVisibleMessages();
        if (index < 0 || index >= lines.size()) return null;
        OrderedText ordered = lines.get(index).content();
        WordAtMouse word = punishmenu$getWordAtX(client.textRenderer, ordered, (int)x);
        if (word == null || !word.highlighted()) return null;
        return punishmenu$findMessageAuthor(client, punishmenu$plainText(ordered), word.start());
    }

    @Unique
    private boolean punishmenu$isOverButtons(int x, int y) {
        return x >= punishmenu$buttonX && x < punishmenu$buttonX + 63
            && y >= punishmenu$buttonY && y < punishmenu$buttonY + PUNISHMENU_BUTTON_H;
    }

    @Unique
    private void punishmenu$drawButtons(DrawContext context, int mouseX, int mouseY) {
        context.fill(punishmenu$buttonX - 1, punishmenu$buttonY - 1,
            punishmenu$buttonX + 64, punishmenu$buttonY + PUNISHMENU_BUTTON_H + 1, 0xEE101820);
        int first = mouseX >= punishmenu$buttonX && mouseX < punishmenu$buttonX + 30
            && mouseY >= punishmenu$buttonY && mouseY < punishmenu$buttonY + PUNISHMENU_BUTTON_H
            ? 0xFF3D789B : 0xFF244C68;
        int second = mouseX >= punishmenu$buttonX + 33 && mouseX < punishmenu$buttonX + 63
            && mouseY >= punishmenu$buttonY && mouseY < punishmenu$buttonY + PUNISHMENU_BUTTON_H
            ? 0xFF3D789B : 0xFF244C68;
        context.fill(punishmenu$buttonX, punishmenu$buttonY, punishmenu$buttonX + 30,
            punishmenu$buttonY + PUNISHMENU_BUTTON_H, first);
        context.fill(punishmenu$buttonX + 33, punishmenu$buttonY, punishmenu$buttonX + 63,
            punishmenu$buttonY + PUNISHMENU_BUTTON_H, second);
        context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer,
            Text.literal("5.6").formatted(Formatting.WHITE, Formatting.BOLD),
            punishmenu$buttonX + 15, punishmenu$buttonY + 3, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer,
            Text.literal("5.7").formatted(Formatting.WHITE, Formatting.BOLD),
            punishmenu$buttonX + 48, punishmenu$buttonY + 3, 0xFFFFFFFF);
    }

    @Unique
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

    @Unique
    private boolean punishmenu$isHighlightRed(Style style) {
        if (style == null || style.getColor() == null) return false;
        int rgb = style.getColor().getRgb();
        int red = (rgb >> 16) & 255, green = (rgb >> 8) & 255, blue = rgb & 255;
        return red >= 150 && red > green * 1.35 && red > blue * 1.35;
    }

    @Unique
    private String punishmenu$plainText(OrderedText ordered) {
        StringBuilder text = new StringBuilder();
        ordered.accept((index, style, codePoint) -> { text.appendCodePoint(codePoint); return true; });
        return text.toString();
    }

    @Unique
    private String punishmenu$findMessageAuthor(MinecraftClient client, String line, int beforeIndex) {
        String beforeWord = line.substring(0, Math.min(beforeIndex, line.length()));
        String found = null;
        int latestIndex = -1;
        for (PlayerListEntry entry : client.getNetworkHandler().getPlayerList()) {
            String name = entry.getProfile().getName();
            Matcher matcher = Pattern.compile("(?<![A-Za-z0-9_])" + Pattern.quote(name) + "(?![A-Za-z0-9_])").matcher(beforeWord);
            if (matcher.find() && matcher.start() > latestIndex) {
                latestIndex = matcher.start();
                found = name;
            }
        }
        return found;
    }
}