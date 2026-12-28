package me.ganz__.punishmenu;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class PunishScreenMenu extends Screen {
    private static final int PAGE_SIZE = 12;

    private static Punishment p(String label, String duration, String reason) {
        return new Punishment(label, duration, reason);
    }

    private static final List<Punishment> MUTES = List.of(
        p("5.1. Флуд", "1h", "5.1. Флуд"),
        p("5.2. Обход Флуда", "4h", "5.2. Обход Флуда"),
        p("5.3. Организация массового флуда", "4h", "5.3. Организация массового флуда"),
        p("5.4. Флуд символами", "30m", "5.4. Флуд символами"),
        p("5.5. Использование CapsLock (капс)", "30m", "5.5. Использование CapsLock (капс)"),
        p("5.6. Оскорбительное поведение", "3h", "5.6. Оскорбительное поведение"),
        p("5.7. Аморальное поведение", "2h", "5.7. Аморальное поведение"),
        p("5.8. Неадекватное поведение", "1h", "5.8. Неадекватное поведение"),
        p("5.9. Внеигровой обман", "3h", "5.9. Внеигровой обман"),
        p("5.10. Дезинформация игроков", "6h", "5.10. Дезинформация игроков"),
        p("5.11. Упоминание сторонних проектов", "1h", "5.11. Упоминание сторонних проектов"),
        p("5.12. Призывы к суициду", "4h", "5.12. Призывы к суициду"),
        p("5.13. Реклама сторонних проектов и медиа ресурсов", "90d", "5.13. Реклама сторонних проектов и медиа ресурсов"),
        p("5.14. Оскорбления родных / некорректные упоминания / само оскорбление", "20d", "5.14. Оскорбления родных / некорректные упоминания / само оскорбление"),
        p("5.15. Критика проекта", "5d", "5.15. Критика проекта"),
        p("5.16. Критика персонала проекта", "6h", "5.16. Критика персонала проекта"),
        p("5.17. Неуважительное общение с администрацией", "6h", "5.17. Неуважительное общение с администрацией"),
        p("5.18. Выпрашивание ресурсов или привилегий у администрации", "1h", "5.18. Выпрашивание ресурсов или привилегий у администрации"),
        p("5.19. Оскорбление проекта OreMine", "300d", "5.19. Оскорбление проекта OreMine"),
        p("5.20. Политическая агитация", "7d", "5.20. Политическая агитация"),
        p("5.21. Выпрашивание снятия или выдачи наказаний у администрации", "1h", "5.21. Выпрашивание снятия или выдачи наказаний у администрации"),
        p("5.22. Затрагивание религии, расы", "12h", "5.22. Затрагивание религии, расы"),
        p("5.23. Использование звуковых программ в голосовом чате", "1h", "5.23. Использование звуковых программ в голосовом чате"),
        p("5.24. Признание в наличии читов (в любом виде чата)", "6h", "5.24. Признание в наличии читов (в любом виде чата)")
    );

    private static final List<Punishment> BANS = List.of(
        p("6.1. Оскорбление родных администрации", "30d", "6.1. Оскорбление родных администрации"),
        p("6.2. Оскорбление администрации", "10d", "6.2. Оскорбление администрации"),
        p("6.3. Шуточные или рофельные высказывания в сторону администрации", "3d", "6.3. Шуточные или рофельные высказывания в сторону администрации"),
        p("6.4. Выдача себя за администрацию или модерацию", "3d", "6.4. Выдача себя за администрацию или модерацию"),
        p("6.5. Оскорбление родных ютуберов", "10d", "6.5. Оскорбление родных ютуберов"),
        p("6.6. Оскорбление ютуберов", "2d", "6.6. Оскорбление ютуберов"),
        p("6.7. Шуточные и рофельные высказывания в сторону ютуберов", "6h", "6.7. Шуточные и рофельные высказывания в сторону ютуберов"),
        p("6.8. Упоминание дискорда / вконтакте / телеграма", "1d", "6.8. Упоминание дискорда / вконтакте / телеграма"),
        p("6.9. Политическая агитация", "7d", "6.9. Политическая агитация"),
        p("6.10. Пропаганда нацизма", "2d", "6.10. Пропаганда нацизма"),
        p("6.11. Упоминание денежных операций", "1d", "6.11. Упоминание денежных операций"),
        p("6.12. Бартер между игроками", "1d", "6.12. Бартер между игроками"),
        p("6.13. Некорректное сообщение в /bc", "12h", "6.13. Некорректное сообщение в /bc"),
        p("6.14. Сторонние ссылки", "3d", "6.14. Сторонние ссылки"),
        p("6.15. Некорректный текст на табличках/предметах/аукционе", "15d", "6.15. Некорректный текст на табличках/предметах/аукционе"),
        p("6.16. Докс / сват / деанон", "永久", "6.16. Докс / сват / деанон"),
        p("6.17. Торговля игровыми ресурсами, передача аккаунтов / продажа", "永久", "6.17. Торговля игровыми ресурсами, передача аккаунтов / продажа"),
        p("6.18. Взлом / попытка взлома чужих аккаунтов", "永久", "6.18. Взлом / попытка взлома чужих аккаунтов"),
        p("6.19. Использование читов и запрещённого программного обеспечения", "30d", "6.19. Использование читов и запрещённого программного обеспечения"),
        p("6.20. Некорректные названия кланов", "7d", "6.20. Некорректные названия кланов"),
        p("6.21. Некорректное название никнейма и фейк ника", "2d", "6.21. Некорректное название никнейма и фейк ника"),
        p("6.22. Использование запрещённых трапок, ловушек возле варпа", "6h", "6.22. Использование запрещённых трапок, ловушек возле варпа"),
        p("6.23. Помеха администрации и медийным личностям проекта", "12h", "6.23. Помеха администрации и медийным личностям проекта"),
        p("6.24. Признание в использовании читов и запрещённого программного обеспечения", "20d", "6.24. Признание в использовании читов и запрещённого программного обеспечения"),
        p("6.25. Использование запрещённых модификаций", "5d", "6.25. Использование запрещённых модификаций"),
        p("6.26. Тим с читером", "30d", "6.26. Тим с читером"),
        p("6.27. Обход бана за читы", "60d", "6.27. Обход бана за читы"),
        p("6.28. Использование багов или уязвимостей сервера", "15d", "6.28. Использование багов или уязвимостей сервера"),
        p("6.29. Намеренное причинение вреда проекту", "12d", "6.29. Намеренное причинение вреда проекту")
    );

    private final String target;
    private boolean banTab;
    private int page;
    private String openSubmenu = "";
    private int panelLeft;
    private int panelTop;

    public PunishScreenMenu(String target) {
        super(Text.literal("Punish Menu"));
        this.target = target;
    }

    private int rowY(int relative) { return panelTop + 56 + (relative / 2) * 25; }
    private int colX(int relative) { return panelLeft + 8 + (relative % 2) * 161; }

    private boolean isSubmenuAt(double mx, double my, String key) {
        List<Punishment> list = banTab ? BANS : MUTES;
        int idx = key.equals("flood") ? 0 : 21;
        if (banTab || idx < page * PAGE_SIZE || idx >= Math.min((page + 1) * PAGE_SIZE, list.size())) return false;
        int rel = idx - page * PAGE_SIZE;
        int x = colX(rel), y = rowY(rel);
        return mx >= x - 1 && mx <= x + 156 && my >= y - 2 && my <= y + 67;
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = 330;
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - 270) / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Муты"), b -> { banTab = false; page = 0; openSubmenu = ""; init(); })
            .dimensions(panelLeft + 8, panelTop + 28, 153, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Баны"), b -> { banTab = true; page = 0; openSubmenu = ""; init(); })
            .dimensions(panelLeft + 169, panelTop + 28, 153, 20).build());

        List<Punishment> list = banTab ? BANS : MUTES;
        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, list.size());
        for (int i = start; i < end; i++) {
            Punishment p = list.get(i);
            int relative = i - start;
            int x = colX(relative), y = rowY(relative);
            boolean hasMenu = !banTab && (i == 0 || i == 21);
            if (hasMenu) {
                String key = i == 0 ? "flood" : "religion";
                addDrawableChild(ButtonWidget.builder(Text.literal("›"), b -> { openSubmenu = openSubmenu.equals(key) ? "" : key; init(); })
                    .dimensions(x, y, 20, 20).build());
                addDrawableChild(ButtonWidget.builder(Text.literal(p.label() + " · " + p.duration()), b -> punish(p))
                    .dimensions(x + 24, y, 129, 20).build());
            } else {
                addDrawableChild(ButtonWidget.builder(Text.literal(p.label() + " · " + p.duration()), b -> punish(p))
                    .dimensions(x, y, 153, 20).build());
            }
        }

        if (!openSubmenu.isEmpty() && !banTab) addSubmenuButtons();

        addDrawableChild(ButtonWidget.builder(Text.literal("‹"), b -> { if (page > 0) { page--; openSubmenu = ""; init(); } })
            .dimensions(panelLeft + 8, panelTop + 238, 50, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
            .dimensions(panelLeft + 111, panelTop + 238, 108, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("›"), b -> {
            if ((page + 1) * PAGE_SIZE < list.size()) { page++; openSubmenu = ""; init(); }
        }).dimensions(panelLeft + 272, panelTop + 238, 50, 20).build());
    }

    private void addSubmenuButtons() {
        int idx = openSubmenu.equals("flood") ? 0 : 21;
        int rel = idx - page * PAGE_SIZE;
        if (rel < 0 || rel >= PAGE_SIZE) return;
        int x = colX(rel) + 24;
        int y = rowY(rel) + 22;
        List<Punishment> choices = openSubmenu.equals("flood")
            ? List.of(p("5.1. Флуд", "1h", "5.1. Флуд"), p("5.3. Организация массового флуда (участник)", "1h", "5.3. Организация массового флуда"))
            : List.of(p("5.22. Затрагивание религии", "12h", "5.22. Затрагивание религии, расы"), p("5.22. Затрагивание расы", "12h", "5.22. Затрагивание религии, расы"));
        for (int i = 0; i < choices.size(); i++) {
            Punishment choice = choices.get(i);
            addDrawableChild(ButtonWidget.builder(Text.literal(choice.label() + " · " + choice.duration()), b -> punish(choice))
                .dimensions(x, y + i * 22, 129, 20).build());
        }
    }

    @Override
    public boolean mouseMoved(double mouseX, double mouseY) {
        if (!banTab) {
            String next = "";
            if (isSubmenuAt(mouseX, mouseY, "flood")) next = "flood";
            else if (isSubmenuAt(mouseX, mouseY, "religion")) next = "religion";
            if (!next.isEmpty() && !next.equals(openSubmenu)) {
                openSubmenu = next;
                init();
            } else if (next.isEmpty() && !openSubmenu.isEmpty()) {
                int idx = openSubmenu.equals("flood") ? 0 : 21;
                int rel = idx - page * PAGE_SIZE;
                int x = colX(rel) + 24, y = rowY(rel) + 22;
                if (mouseX < x || mouseX > x + 129 || mouseY < y || mouseY > y + 42) {
                    openSubmenu = "";
                    init();
                }
            }
        }
        return super.mouseMoved(mouseX, mouseY);
    }

    private void punish(Punishment p) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.getNetworkHandler() == null) return;
        String command;
        if (banTab && p.duration().equals("永久")) {
            command = "ban " + target + " " + p.reason();
        } else {
            String root = banTab ? "tempban" : "tempmute";
            command = root + " " + target + " " + p.duration() + " " + p.reason();
        }
        client.getNetworkHandler().sendChatCommand(command);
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
        context.drawCenteredTextWithShadow(textRenderer, (banTab ? "Баны" : "Муты") + " · страница " + (page + 1), width / 2, top + 254, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }
}