package me.ganz__.punishmenu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Compact rule picker opened when a staff member clicks an AlphaStaff-highlighted word. */
public final class QuickMuteScreen extends Screen {
    private final String target;

    public QuickMuteScreen(String target) {
        super(Text.literal("Выбор мута"));
        this.target = target;
    }

    @Override
    protected void init() {
        int panelWidth = 270;
        int left = (width - panelWidth) / 2;
        int top = height / 2 - 48;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("5.6 — Оскорбительное поведение (3 часа)").formatted(Formatting.WHITE),
            button -> punish("3h", "5.6. Оскорбительное поведение", "5.6. Оскорбительное поведение"))
            .dimensions(left + 10, top + 24, panelWidth - 20, 22).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("5.7 — Аморальное поведение (2 часа)").formatted(Formatting.WHITE),
            button -> punish("2h", "5.7. Аморальное поведение", "5.7. Аморальное поведение"))
            .dimensions(left + 10, top + 52, panelWidth - 20, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Отмена"),
            button -> close()).dimensions(left + 75, top + 82, 120, 20).build());
    }

    private void punish(String duration, String rule, String reason) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getNetworkHandler() == null) return;
        client.getNetworkHandler().sendChatCommand(
            "tempmute " + target + " " + duration + " " + reason);
        PunishmentHistory.add(target, "МУТ", rule, duration);
        MuteHistory.add(target, duration, reason);
        close();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int panelWidth = 270;
        int left = (width - panelWidth) / 2;
        int top = height / 2 - 48;
        context.fill(left, top, left + panelWidth, top + 112, 0xF0202328);
        context.fill(left, top, left + panelWidth, top + 2, 0xFFFF5555);
        context.drawCenteredTextWithShadow(textRenderer, "НАКАЗАНИЕ: " + target,
            width / 2, top + 8, 0xFFFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }
}
