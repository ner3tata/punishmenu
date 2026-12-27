package me.ganz__.punishmenu.mixin;

import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.text.OrderedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatClickMixin {
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void punishmenu$onChatClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button != 1) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.inGameHud == null) return;
        ChatHud hud = client.inGameHud.getChatHud();
        ChatHudAccessor accessor = (ChatHudAccessor) hud;
        double x = accessor.punishmenu$toChatLineX(mouseX);
        double y = accessor.punishmenu$toChatLineY(mouseY);
        int index = accessor.punishmenu$getMessageLineIndex(x, y);
        List<ChatHudLine.Visible> lines = accessor.punishmenu$getVisibleMessages();
        if (index < 0 || index >= lines.size()) return;
        OrderedText text = lines.get(index).content();
        String player = punishmenu$getWordAtX(client.textRenderer, text, (int) x);
        if (player != null) {
            client.setScreen(new me.ganz__.punishmenu.PunishScreenMenu(player));
            cir.setReturnValue(true);
        }
    }

    private String punishmenu$getWordAtX(TextRenderer renderer, OrderedText ordered, int mouseX) {
        StringBuilder text = new StringBuilder();
        ordered.accept((index, style, codePoint) -> { text.appendCodePoint(codePoint); return true; });
        int currentX = 0;
        for (String part : text.toString().split("\\s+")) {
            int width = renderer.getWidth(part + " ");
            if (mouseX >= currentX && mouseX <= currentX + width) {
                String clean = part.replaceAll("[^a-zA-Z0-9_А-Яа-яЁё]", "");
                return clean.length() >= 3 && clean.length() <= 16 ? clean : null;
            }
            currentX += width;
        }
        return null;
    }
}
