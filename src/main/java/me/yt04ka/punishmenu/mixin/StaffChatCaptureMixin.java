package me.yt04ka.punishmenu.mixin;

import me.yt04ka.punishmenu.StaffChatOverlay;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatHud.class)
public abstract class StaffChatCaptureMixin {
    @Inject(method = "addMessage(Lnet/minecraft/text/Text;)V", at = @At("HEAD"))
    private void punishmenu$captureSimple(Text message, CallbackInfo ci) {
        StaffChatOverlay.accept(message);
    }

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V", at = @At("HEAD"))
    private void punishmenu$captureSigned(Text message, MessageSignatureData signature,
                                          MessageIndicator indicator, CallbackInfo ci) {
        StaffChatOverlay.accept(message);
    }
}
