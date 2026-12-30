package me.ganz__.punishmenu.mixin;

import java.util.Locale;
import me.ganz__.punishmenu.MuteHistory;
import me.ganz__.punishmenu.PunishmentHistory;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
public abstract class ChatCommandHistoryMixin {
    @Inject(method = "sendMessage", at = @At("HEAD"))
    private void punishmenu$recordManualPunishment(String chatText, boolean addToHistory, CallbackInfo ci) {
        if (chatText == null) return;
        String command = chatText.trim();
        if (command.startsWith("/")) command = command.substring(1);
        String[] parts = command.split("\\s+", 4);
        if (parts.length < 2) return;

        String root = parts[0].toLowerCase(Locale.ROOT);
        if (!root.equals("mute") && !root.equals("tempmute") && !root.equals("tempban")) return;
        String target = parts[1];
        String duration;
        String reason;
        boolean ban = root.equals("tempban");

        if (root.equals("mute")) {
            duration = "Навсегда";
            reason = parts.length >= 3 ? command.substring(command.indexOf(target) + target.length()).trim() : "Без причины";
        } else {
            if (parts.length < 3) return;
            duration = parts[2];
            int reasonStart = command.indexOf(duration, command.indexOf(target) + target.length()) + duration.length();
            reason = reasonStart >= duration.length() ? command.substring(reasonStart).trim() : "";
            if (reason.isBlank()) reason = "Без причины";
        }

        String type = ban ? "БАН" : "МУТ";
        PunishmentHistory.add(target, type, reason, duration);
        if (!ban) MuteHistory.add(target, duration, reason);
    }
}