package me.ganz__.punishmenu;

import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class PunishScreenMenu extends Screen {
    private static final int PAGE_SIZE = 12;
    private static final List<Punishment> MUTES = List.of(
        new Punishment("Флуд", "1h", "5.1 Флуд"),
        new Punishment("Обход флуда", "4h", "5.2 Обход флуда"),
        new Punishment("Организация флуда", "4h", "5.3 Организация массового флуда"),
        new Punishment("Флуд символами", "30m", "5.4 Флуд символами"),
        new Punishment("Капс", "30m", "5.5 Капс"),
        new Punishment("Оскорбительное поведение", "3h", "5.6 Оскорбительное поведение"),
        new Punishment("Аморальное поведение", "2h", "5.7 Аморальное поведение"),
        new Punishment("Неадекватное поведение", "1h", "5.8 Неадекватное поведение"),
        new Punishment("Обман", "3h", "5.9 Обман вне игры"),
        new Punishment("Дезинформация", "6h", "5.10 Дезинформация"),
        new Punishment("Упоминание проектов", "1h", "5.11 Упоминание других проектов"),
        new Punishment("Призывы к суициду", "4h", "5.12 Призывы к суициду"),
        new Punishment("Реклама", "90d", "5.13 Реклама сторонних проектов"),
        new Punishment("Оскорбление родни", "20d", "5.14 Оскорбление родни"),
        new Punishment("Критика проекта", "5d", "5.15 Критика проекта"),
        new Punishment("Критика персонала", "6h", "5.16 Критика персонала"),
        new Punishment("Неуважение к админу", "6h", "5.17 Неуважение к администратору"),
        new Punishment("Попрошайничество", "1h", "5.18 Попрошайничество"),
        new Punishment("Оскорбление OreMine", "300d", "5.19 Оскорбление OreMine"),
        new Punishment("Политическая агитация", "7d", "5.20 Политическая агитация"),
        new Punishment("Просьбы снять наказание", "1h", "5.21 Просьбы снять наказание"),
        new Punishment("Религия / расизм", "12h", "5.22 Религия или расизм"),
        new Punishment("Саунд-программы", "1h", "5.23 Саунд-программы в голосовом чате"),
        new Punishment("Признание в читах", "6h", "5.24 Признание в использовании читов")
    );
    private static final List<Punishment> BANS = List.of(
        new Punishment("Оскорбление семьи админа", "30d", "6.1 Оскорбление семьи администратора"),
        new Punishment("Оскорбление админа", "10d", "6.2 Оскорбление администратора"),
        new Punishment("Насмешки над админом", "3d", "6.3 Насмешки над администратором"),
        new Punishment("Имитация персонала", "3d", "6.4 Выдача себя за персонал"),
        new Punishment("Оскорбление семьи YouTube", "10d", "6.5 Оскорбление семьи ютубера"),
        new Punishment("Оскорбление YouTube", "2d", "6.6 Оскорбление ютубера"),
        new Punishment("Насмешки над YouTube", "6h", "6.7 Насмешки над ютубером"),
        new Punishment("Упоминание соцсетей", "1d", "6.8 Упоминание Discord/VK/Telegram"),
        new Punishment("Политическая агитация", "7d", "6.9 Политическая агитация"),
        new Punishment("Нацистская пропаганда", "2d", "6.10 Нацистская пропаганда"),
        new Punishment("Денежные переводы", "1d", "6.11 Упоминание денежных переводов"),
        new Punishment("Обмен между играми", "1d", "6.12 Бартер между играми"),
        new Punishment("Нарушение в /bc", "5d", "6.13 Некорректное сообщение в /bc"),
        new Punishment("Сторонние ссылки", "3d", "6.14 Сторонние ссылки"),
        new Punishment("Надписи / предметы", "15d", "6.15 Некорректный текст на табличках или предметах"),
        new Punishment("Читы", "30d", "6.19 Использование читов или ПО"),
        new Punishment("Название клана", "7d", "6.20 Некорректное название клана"),
        new Punishment("Ловушка у варпа", "12h", "6.22 Ловушка возле варпа"),
        new Punishment("Помеха персоналу", "12h", "6.23 Помеха работе персонала"),
        new Punishment("Признание в читах на проверке", "20d", "6.24 Признание в читах на проверке"),
        new Punishment("Запрещённые моды", "15d", "6.25 Запрещённые модификации"),
        new Punishment("Тим с читером", "30d", "6.26 Тим с читером"),
        new Punishment("Обход бана за читы", "60d", "6.27 Обход бана за читы"),
        new Punishment("Баг-абуз", "15d", "6.28 Использование багов")
    );

    private final String target;
    private boolean banTab;
    private int page;

    public PunishScreenMenu(String target) {
        super(Text.literal("Punish Menu"));
        this.target = target;
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = 330;
        int left = (width - panelWidth) / 2;
        int top = (height - 270) / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Муты"), b -> { banTab = false; page = 0; init(); })
            .dimensions(left + 8, top + 28, 153, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Баны"), b -> { banTab = true; page = 0; init(); })
            .dimensions(left + 169, top + 28, 153, 20).build());
        List<Punishment> list = banTab ? BANS : MUTES;
        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, list.size());
        for (int i = start; i < end; i++) {
            Punishment p = list.get(i);
            int relative = i - start;
            int x = left + 8 + (relative % 2) * 161;
            int y = top + 56 + (relative / 2) * 25;
            addDrawableChild(ButtonWidget.builder(Text.literal(p.label() + " · " + p.duration()), b -> punish(p))
                .dimensions(x, y, 153, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("‹"), b -> { if (page > 0) { page--; init(); } })
            .dimensions(left + 8, top + 238, 50, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
            .dimensions(left + 111, top + 238, 108, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("›"), b -> {
            if ((page + 1) * PAGE_SIZE < list.size()) { page++; init(); }
        }).dimensions(left + 272, top + 238, 50, 20).build());
    }

    private void punish(Punishment p) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.getNetworkHandler() == null) return;
        String root = banTab ? "tempban" : "tempmute";
        client.getNetworkHandler().sendChatCommand(root + " " + target + " " + p.duration() + " " + p.reason());
        close();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int panelWidth = 330;
        int left = (width - panelWidth) / 2;
        int top = (height - 270) / 2;
        context.fill(left, top, left + panelWidth, top + 270, 0xE8202020);
        context.drawCenteredTextWithShadow(textRenderer, "Наказание игрока: " + target, width / 2, top + 9, 0xFFFFFF);
        List<Punishment> list = banTab ? BANS : MUTES;
        context.drawCenteredTextWithShadow(textRenderer, (banTab ? "Баны" : "Муты") + " · страница " + (page + 1), width / 2, top + 254, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }
}
