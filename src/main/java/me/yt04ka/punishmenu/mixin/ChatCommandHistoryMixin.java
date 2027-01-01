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
    @Inject(method = "sendChatCommand", at = @At("RETURN"))
    private void punishmenu$recordSentCommand(String chatText, CallbackInfo ci) {
        if (chatText == null) return;
        String command = chatText.trim();
        if (command.startsWith("/")) command = command.substring(1);
        String[] parts = command.split("\\s+", 4);
        if (parts.length < 2) return;

        String root = parts[0].toLowerCase(Locale.ROOT);
        if (root.equals("unmute")) {
            PunishmentHistory.clearMutesForPlayer(parts[1]);
            return;
        }

        boolean permanentBan = root.equals("ban");
        boolean timedBan = root.equals("tempban");
        boolean mute = root.equals("mute") || root.equals("tempmute");
        if (!permanentBan && !timedBan && !mute) return;
        if ((timedBan || mute) && parts.length < 3) return;

        String target = parts[1];
        String duration = permanentBan ? "Навсегда" : parts[2];
        String reason;
        if (permanentBan) {
            reason = parts.length >= 3 ? parts[2].trim() : "";
        } else {
            reason = parts.length >= 4 ? parts[3].trim() : "";
        }
        if (reason.isBlank()) reason = "Без причины";

        boolean ban = permanentBan || timedBan;
        PunishmentHistory.add(target, ban ? "БАН" : "МУТ", reason, duration);
        if (!ban) MuteHistory.add(target, duration, reason);
    }
}
