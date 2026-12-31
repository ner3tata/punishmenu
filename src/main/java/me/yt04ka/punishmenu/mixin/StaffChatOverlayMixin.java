package me.yt04ka.punishmenu.mixin;

import me.yt04ka.punishmenu.StaffChatOverlay;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class StaffChatOverlayMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void punishmenu$renderStaffChat(DrawContext context, float tickDelta, CallbackInfo ci) {
        StaffChatOverlay.render(context);
    }
}
