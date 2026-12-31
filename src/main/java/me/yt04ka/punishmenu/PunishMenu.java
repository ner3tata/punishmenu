package me.yt04ka.punishmenu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class PunishMenu implements ClientModInitializer {
    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> StaffChatOverlay.clear());

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.punishmenu.open_menu",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_M,
            "category.punishmenu"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.player == null || client.getNetworkHandler() == null) return;
                String target = null;
                if (client.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen) {
                    double scaleX = (double) client.getWindow().getScaledWidth() / client.getWindow().getWidth();
                    double scaleY = (double) client.getWindow().getScaledHeight() / client.getWindow().getHeight();
                    double mouseX = client.mouse.getX() * scaleX;
                    double mouseY = client.mouse.getY() * scaleY;
                    target = ChatTargetResolver.getHoveredPlayer(client, mouseX, mouseY);
                    // In chat, the binding is only for a hovered player name.
                    // This avoids opening the menu while the user is typing.
                    if (target == null) continue;
                }
                client.setScreen(target == null ? new PunishScreenMenu() : new PunishScreenMenu(target));
            }
        });
    }
}
