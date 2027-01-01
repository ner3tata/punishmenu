package me.yt04ka.punishmenu.mixin;

import java.util.Locale;
import me.yt04ka.punishmenu.MuteHistory;
import me.yt04ka.punishmenu.PunishmentHistory;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ChatCommandHistoryMixin {
    @org.spongepowered.asm.mixin.Unique
    private static String punishmenu$lastProcessedCommand = "";
    @org.spongepowered.asm.mixin.Unique
    private static long punishmenu$lastProcessedAt;

    @Inject(method = "sendChatCommand", at = @At("RETURN"))
    private void punishmenu$recordSentCommand(String chatText, CallbackInfo ci) {
        punishmenu$processCommand(chatText);
    }

    // Some clickable chat actions submit a slash command through sendChatMessage.
    @Inject(method = "sendChatMessage", at = @At("RETURN"))
    private void punishmenu$recordClickedCommand(String chatText, CallbackInfo ci) {
        if (chatText != null && chatText.trim().startsWith("/")) {
            punishmenu$processCommand(chatText);
        }
    }

    @org.spongepowered.asm.mixin.Unique
    private void punishmenu$processCommand(String chatText) {
        if (chatText == null) return;
        String command = chatText.trim();
        if (command.startsWith("/")) command = command.substring(1);
        String[] parts = command.split("\\s+", 4);
        if (parts.length < 2) return;

        String root = parts[0].toLowerCase(Locale.ROOT);
        long now = System.currentTimeMillis();
        if (command.equalsIgnoreCase(punishmenu$lastProcessedCommand)
            && now - punishmenu$lastProcessedAt < 500L) return;
        punishmenu$lastProcessedCommand = command;
        punishmenu$lastProcessedAt = now;

        if (root.equals("unmute")) {
            if (parts.length == 2 && parts[1].matches("[A-Za-z0-9_]{3,16}")) {
                PunishmentHistory.clearMutesForPlayer(parts[1]);
            }
            return;
        }

        boolean permanentBan = root.equals("ban");
        boolean timedBan = root.equals("tempban");
        boolean mute = root.equals("mute") || root.equals("tempmute");
        if (!permanentBan && !timedBan && !mute) return;

        String target = parts[1];
        if (!target.matches("[A-Za-z0-9_]{3,16}")) return;

        String duration;
        String reason;
        if (permanentBan) {
            if (parts.length != 3 || parts[2].isBlank()) return;
            duration = "Навсегда";
            reason = parts[2].trim();
        } else {
            if (parts.length != 4) return;
            duration = parts[2].trim();
            reason = parts[3].trim();
            // The duration must be in the expected number + unit format.
            if (!duration.matches("(?i)[1-9][0-9]*[smhd]")) return;
            if (reason.isBlank() || reason.matches("(?i)[1-9][0-9]*[smhd]")) return;
        }

        boolean ban = permanentBan || timedBan;
        PunishmentHistory.add(target, ban ? "БАН" : "МУТ", reason, duration);
        if (!ban) MuteHistory.add(target, duration, reason);
    }
}
