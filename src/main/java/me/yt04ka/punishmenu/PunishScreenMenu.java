package me.yt04ka.punishmenu;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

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
        p("5.13. Реклама сторонних проектов и медиа ресурсов", "90d", "Реклама"),
        p("5.14. Оскорбления родных / некорректные упоминания / само оскорбление", "20d", "5.14. Оскорбления родных / некорректные упоминания / само оскорбление"),
        p("5.15. Критика проекта", "5d", "5.15. Критика проекта"),
        p("5.16. Критика персонала проекта", "6h", "5.16. Критика персонала проекта"),
        p("5.17. Неуважительное общение с администрацией", "6h", "5.17. Неуважительное общение с администрацией"),
        p("5.18. Выпрашивание ресурсов или привилегий у администрации", "1h", "5.18. Выпрашивание ресурсов или привилегий у администрации"),
        p("5.19. Оскорбление проекта OreMine", "300d", "Оскорбление проекта"),
        p("5.20. Политическая агитация", "7d", "5.20. Политическая агитация"),
        p("5.21. Выпрашивание снятия или выдачи наказаний у администрации", "1h", "5.21. Выпрашивание снятия или выдачи наказаний у администрации"),
        p("5.22. Затрагивание расы", "12h", "5.22. Затрагивание расы"),
        p("5.23. Использование звуковых программ в голосовом чате", "1h", "5.23. Использование звуковых программ в голосовом чате"),
        p("5.24. Признание в наличии читов", "6h", "5.24. Признание в наличии читов"),
        p("Шум в войсе", "10m", "Шум в войсе")
    );

    private static final List<Punishment> BANS = List.of(
        p("6.1. Оскорбление родных администрации", "30d", "6.1. Оскорбление родных администрации"),
        p("6.2. Оскорбление администрации", "10d", "6.2. Оскорбление администрации"),
        p("6.3. Шуточные или рофельные высказывания в сторону администрации", "3d", "6.3. Шуточные или рофельные высказывания в сторону администрации"),
        p("6.4. Выдача себя за администрацию или модерацию", "3d", "6.4. Выдача себя за администрацию или модерацию"),
        p("6.5. Оскорбление родных ютуберов", "10d", "6.5. Оскорбление родных ютуберов"),
        p("6.6. Оскорбление ютуберов", "2d", "6.6. Оскорбление ютуберов"),
        p("6.7. Шуточные и рофельные высказывания в сторону ютуберов", "6h", "6.7. Шуточные и рофельные высказывания в сторону ютуберов"),
        p("6.8. Telegram", "1d", "упом тг"),
        p("6.9. Политическая агитация", "7d", "6.9. Политическая агитация"),
        p("6.10. Пропаганда нацизма", "2d", "6.10. Пропаганда нацизма"),
        p("6.11. Упоминание денежных операций", "1d", "6.11. Упоминание денежных операций"),
        p("6.12. Бартер между игроками", "1d", "6.12. Бартер между игроками"),
        p("6.13. Некорректное сообщение в /bc", "12h", "6.13. Некорректное сообщение в /bc"),
        p("6.14. Сторонние ссылки", "3d", "6.14. Сторонние ссылки"),
        p("6.15. Некорректный текст на табличках/предметах/аукционе", "15d", "6.15. Некорректный текст на табличках/предметах/аукционе"),
        p("6.16. Докс / сват / деанон", "Навсегда", "6.16. Докс / сват / деанон"),
        p("6.17. Торговля игровыми ресурсами, передача аккаунтов / продажа", "Навсегда", "6.17. Торговля игровыми ресурсами, передача аккаунтов / продажа"),
        p("6.18. Взлом / попытка взлома чужих аккаунтов", "Навсегда", "6.18. Взлом / попытка взлома чужих аккаунтов"),
        p("6.19. Использование читов и запрещённого программного обеспечения", "30d", "6.19. Использование читов и запрещённого программного обеспечения"),
        p("6.20. Некорректные названия кланов", "7d", "6.20. Некорректные названия кланов"),
        p("6.21. Некорректный никнейм", "Навсегда", "6.21. Некорректный никнейм"),
        p("6.22. Использование запрещённых трапок, ловушек возле варпа", "6h", "6.22. Использование запрещённых трапок, ловушек возле варпа"),
        p("6.23. Помеха администрации и медийным личностям проекта", "12h", "6.23. Помеха администрации и медийным личностям проекта"),
        p("6.24. Признание в использовании читов и запрещённого программного обеспечения", "20d", "6.24. Признание в использовании читов и запрещённого программного обеспечения"),
        p("6.25. Использование запрещённых модификаций", "5d", "6.25. Использование запрещённых модификаций"),
        p("6.26. Тим с читером", "30d", "6.26. Тим с читером"),
        p("6.27. Обход бана за читы", "60d", "6.27. Обход бана за читы"),
        p("6.28. Использование багов или уязвимостей сервера", "15d", "6.28. Использование багов или уязвимостей сервера"),
        p("6.29. Намеренное причинение вреда проекту", "12d", "6.29. Намеренное причинение вреда проекту")
    );

    private record Outline(int x, int y, int width, int height, boolean selected, boolean favorite) {}
    private String target;
    private final boolean manualOpen;
    private TextFieldWidget targetField;
    private boolean banTab;
    private boolean historyTab;
    private boolean otherTab;
    private String searchNick = "";
    private int searchScroll = 0;
    private TextFieldWidget searchField;
    private boolean confirmClear;
    private int page = 0;
    private int historyScroll = 0;
    private String historySearch = "";
    private String historySearchInput = "";
    private TextFieldWidget historySearchField;
    private String openSubmenu = "";

    private record HistoryRow(String dateLabel, PunishmentHistory.Entry entry, int number) {
        boolean isHeader() { return entry == null; }
    }

    private List<HistoryRow> historyRows() {
        List<PunishmentHistory.Entry> entries = PunishmentHistory.entries();
        List<HistoryRow> rows = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate previous = null;
        String query = historySearch.trim();
        Integer wantedNumber = query.matches("\\d+") ? Integer.valueOf(query) : null;
        for (int i = 0; i < entries.size(); i++) {
            PunishmentHistory.Entry entry = entries.get(i);
            int number = entries.size() - i;
            if (wantedNumber != null && number != wantedNumber) continue;
            LocalDate date = Instant.ofEpochMilli(entry.timestamp()).atZone(ZoneId.systemDefault()).toLocalDate();
            if (!date.equals(previous)) {
                String label = date.equals(today) ? "СЕГОДНЯ"
                    : date.equals(today.minusDays(1)) ? "ВЧЕРА"
                    : date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
                rows.add(new HistoryRow(label, null, -1));
                previous = date;
            }
            rows.add(new HistoryRow("", entry, number));
        }
        return rows;
    }
    private int panelLeft, panelTop, panelWidth, panelHeight, rowPitch, buttonHeight, columnWidth;
    private final List<Outline> outlines = new ArrayList<>();
    private int popupX, popupY, popupWidth, popupHeight;

    public PunishScreenMenu() {
        this(null);
    }

    public PunishScreenMenu(String target) {
        super(Text.literal("Punish Menu"));
        this.manualOpen = target == null || target.isBlank();
        this.target = target == null ? "" : target;
    }

    private List<Punishment> currentList() {
        List<Punishment> ordered = new ArrayList<>(banTab ? BANS : MUTES);
        ordered.sort((a, b) -> Boolean.compare(FavoriteStore.isFavorite(favoriteKey(b)), FavoriteStore.isFavorite(favoriteKey(a))));
        return ordered;
    }

    private String favoriteKey(Punishment punishment) {
        return (banTab ? "ban:" : "mute:") + punishment.label();
    }

    private void toggleFavorite(Punishment punishment) {
        FavoriteStore.toggle(favoriteKey(punishment));
        openSubmenu = "";
        init();
    }

    private List<PunishmentHistory.RuleStat> playerRuleStats() {
        return searchNick.isBlank() ? List.of() : PunishmentHistory.rulesForPlayer(searchNick.trim());
    }

    private int pageStart() {
        if (historyTab) return page * 6;
        if (otherTab) return searchScroll;
        if (!banTab && page > 0) return 12 + (page - 1) * 13;
        return page * PAGE_SIZE;
    }

    private int pageSize() {
        if (historyTab) return 6;
        if (otherTab) return 7;
        return !banTab && page > 0 ? 13 : PAGE_SIZE;
    }

    // Fit as many complete punishment cards as possible above the history footer.
    private int historyVisibleCount() {
        int topOffset = manualOpen ? 120 : 98;
        int availableHeight = panelHeight - topOffset - 68;
        return Math.max(1, availableHeight / 34);
    }

    private int pageCount() {
        if (historyTab) {
            int visible = historyVisibleCount();
            return Math.max(1, (PunishmentHistory.entries().size() + visible - 1) / visible);
        }
        if (otherTab) return Math.max(1, (playerRuleStats().size() + 6) / 7);
        int size = currentList().size();
        if (!banTab) return size <= 12 ? 1 : 1 + (size - 12 + 12) / 13;
        return Math.max(1, (size + PAGE_SIZE - 1) / PAGE_SIZE);
    }

    private int rows() {
        int size = otherTab ? playerRuleStats().size() : currentList().size();
        int start = pageStart();
        return Math.max(1, (Math.min(pageSize(), Math.max(0, size - start)) + 1) / 2);
    }

    private int rowY(int row) {
        return panelTop + (manualOpen ? (otherTab ? 116 : 98) : 76) + row * rowPitch;
    }

    private int colX(int col) {
        return panelLeft + 10 + col * (columnWidth + 8);
    }

    private static final class StaticTextButton extends ButtonWidget {
        private final boolean danger;
        private final boolean ruleStyle;

        private StaticTextButton(int x, int y, int width, int height, Text message, boolean danger, PressAction action) {
            this(x, y, width, height, message, danger, false, action);
        }

        private StaticTextButton(int x, int y, int width, int height, Text message, boolean danger, boolean ruleStyle, PressAction action) {
            super(x, y, width, height, message, action, DEFAULT_NARRATION_SUPPLIER);
            this.danger = danger;
            this.ruleStyle = ruleStyle;
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            context.fill(x, y, x + w, y + h, 0xFF20252B);
            context.fill(x + 1, y + 1, x + w - 1, y + h - 1, danger ? 0xFF792D27 : 0xFFB9C7D6);
            int shade = ((y / 2 + x / 3) % 3 == 0) ? 0xFF9EADBC : 0xFF8998A8;
            int ruleShade = ((y / 2 + x / 3) % 3 == 0) ? 0xFF8797A5 : 0xFF788A99;
            context.fill(x + 2, y + 2, x + w - 2, y + h - 2,
                danger ? (isHovered() ? 0xFFB9473B : 0xFF85342C)
                    : ruleStyle ? (isHovered() ? 0xFFB7C7D3 : ruleShade)
                    : (isHovered() ? 0xFFDCE6F0 : shade));
            context.fill(x + 3, y + 3, x + w - 3, y + 4, danger ? 0xFFE18A70 : 0xFFEAF2FA);
            context.fill(x + 3, y + h - 4, x + w - 3, y + h - 3, danger ? 0xFF4A211D : 0xFF667687);
            context.fill(x + 4, y + 5, x + 6, y + 7, danger ? 0xFFFFB29A : 0xFFF4FAFF);
            context.fill(x + w - 6, y + 5, x + w - 4, y + 7, danger ? 0xFFC85A4D : 0xFF8A6944);
            context.enableScissor(x + 3, y + 1, x + w - 3, y + h - 1);
            Text message = getMessage();
            String label = message.getString();
            if (label.equals("‹") || label.equals("›")) {
                context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer,
                    message, x + w / 2, y + (h - 8) / 2, 0xFFFFFF);
            } else {
                context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                    message, x + 7, y + (h - 8) / 2, 0xFFFFFF);
            }
            context.disableScissor();
        }
    }

    private void addMenuButton(Text label, int x, int y, int w, int h, boolean selected, ButtonWidget.PressAction action) {
        addMenuButton(label, x, y, w, h, selected, false, action);
    }

    private void addMenuButton(Text label, int x, int y, int w, int h, boolean selected,
                               boolean favorite, ButtonWidget.PressAction action) {
        addDrawableChild(new StaticTextButton(x, y, w, h, label, false, action));
        outlines.add(new Outline(x, y, w, h, selected, favorite));
    }

    private void addRuleButton(Text label, int x, int y, int w, int h, boolean favorite, ButtonWidget.PressAction action) {
        addDrawableChild(new StaticTextButton(x, y, w, h, label, false, true, action));
        outlines.add(new Outline(x, y, w, h, false, favorite));
    }

    private void addDangerButton(Text label, int x, int y, int w, int h, ButtonWidget.PressAction action) {
        addDrawableChild(new StaticTextButton(x, y, w, h, label, true, action));
        outlines.add(new Outline(x, y, w, h, false, false));
    }

    private String submenuKey(int index) {
        List<Punishment> list = currentList();
        if (index < 0 || index >= list.size()) return "";
        return switch (list.get(index).label()) {
            case "5.1. Флуд" -> "flood";
            case "5.3. Организация массового флуда" -> "massflood";
            case "5.8. Неадекватное поведение" -> "inappropriate";
            case "5.14. Оскорбления родных / некорректные упоминания / само оскорбление" -> "family";
            case "5.22. Затрагивание расы" -> "religion";
            case "6.8. Telegram" -> "ban_social";
            case "6.13. Некорректное сообщение в /bc" -> "ban_bc";
            case "6.21. Некорректный никнейм" -> "ban_nickname";
            case "6.25. Использование запрещённых модификаций" -> "ban_mods";
            default -> "";
        };
    }

    private List<Punishment> submenuChoices(String key) {
        return switch (key) {
            case "flood" -> List.of(
                p("Участник группового флуда", "1h", "Участник группового флуда")
            );
            case "massflood" -> List.of(
                p("Участник массового флуда", "1h", "Участник массового флуда")
            );
            case "inappropriate" -> List.of(
                p("5.8. Неадекватное поведение", "10h", "5.8. Неадекватное поведение")
            );
            case "family" -> List.of(
                p("Некк. упом родни", "7h", "Некк. упом родни"),
                p("Само оскорбление родни", "7h", "Само оскорбление родни")
            );
            case "religion" -> List.of(
                p("Затрагивание религии", "12h", "Затрагивание религии")
            );
            case "ban_social" -> List.of(
                p("Discord", "1d", "упом дс"),
                p("ВКонтакте", "1d", "упом вк")
            );
            case "ban_bc" -> List.of(
                p("Бан на 5 дней", "5d", "6.13. Некорректное сообщение в /bc")
            );
            case "ban_nickname" -> List.of(
                p("Некорректный фейк никнейм", "2d", "6.21. Некорректный фейк никнейм")
            );
            case "ban_mods" -> List.of(
                p("Бан на 7 дней", "7d", "6.25. Использование запрещённых модификаций"),
                p("Бан на 15 дней", "15d", "6.25. Использование запрещённых модификаций")
            );
            default -> List.of();
        };
    }

    private int submenuIndex(String key) {
        int absolute = switch (key) {
            case "flood" -> 0;
            case "massflood" -> 2;
            case "inappropriate" -> 7;
            case "family" -> 14;
            case "religion" -> 22;
            case "ban_social" -> 7;
            case "ban_bc" -> 12;
            case "ban_nickname" -> 20;
            case "ban_mods" -> 24;
            default -> -1;
        };
        if (absolute < 0) return -1;
        String wanted = switch (key) {
            case "flood" -> "5.1. Флуд";
            case "massflood" -> "5.3. Организация массового флуда";
            case "inappropriate" -> "5.8. Неадекватное поведение";
            case "family" -> "5.14. Оскорбления родных / некорректные упоминания / само оскорбление";
            case "religion" -> "5.22. Затрагивание расы";
            case "ban_social" -> "6.8. Telegram";
            case "ban_bc" -> "6.13. Некорректное сообщение в /bc";
            case "ban_nickname" -> "6.21. Некорректный никнейм";
            case "ban_mods" -> "6.25. Использование запрещённых модификаций";
            default -> "";
        };
        List<Punishment> list = currentList();
        int start = pageStart();
        for (int i = start; i < Math.min(start + pageSize(), list.size()); i++) {
            if (list.get(i).label().equals(wanted)) return i - start;
        }
        return -1;
    }

    private int popupTargetX(int index, int popupW) {
        int col = index % 2;
        int rowX = colX(col);
        int arrowWidth = 24;
        int starWidth = 20;
        int arrowX = col == 0 ? rowX : rowX + columnWidth - starWidth - arrowWidth;

        // The submenu must open in the direction the arrow points:
        // ‹ opens to the left, › opens to the right.
        int desiredX = col == 0
            ? arrowX - popupW - 6
            : arrowX + arrowWidth + 6;

        return Math.max(6, Math.min(desiredX, width - popupW - 6));
    }

    private int popupTargetY(int index, int popupH) {
        int row = index / 2;
        return Math.max(6, Math.min(rowY(row), height - popupH - 6));
    }

    private boolean pointerInActiveArea(double mx, double my) {
        if (openSubmenu.isEmpty()) return false;
        int idx = submenuIndex(openSubmenu);
        int row = idx / 2, col = idx % 2;
        int ax = colX(col), ay = rowY(row);
        int arrowX = col == 0 ? ax : ax + columnWidth - 44;
        int minX = Math.min(arrowX, popupX);
        int maxX = Math.max(arrowX + 20, popupX + popupWidth);
        if (mx >= minX - 4 && mx <= maxX + 4 && my >= Math.min(ay, popupY) - 4
            && my <= Math.max(ay + buttonHeight, popupY + popupHeight) + 4) return true;
        return false;
    }

    @Override
    protected void init() {
        clearChildren();
        outlines.clear();
        List<Punishment> list = currentList();
        panelWidth = Math.min(520, width - 16);
        panelHeight = Math.min(380, height - 12);
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;
        columnWidth = (panelWidth - 28) / 2;
        int rowCount = rows();
        rowPitch = Math.max(18, Math.min(25, (panelHeight - 128) / Math.max(1, rowCount)));
        buttonHeight = Math.max(16, Math.min(20, rowPitch - 2));

        if (manualOpen) {
            targetField = new TextFieldWidget(textRenderer, panelLeft + 12, panelTop + 37,
                panelWidth - 152, 20, Text.literal("Ник игрока"));
            targetField.setMaxLength(16);
            targetField.setText(target);
            targetField.setPlaceholder(Text.literal("Введите ник игрока..."));
            addDrawableChild(targetField);
            addMenuButton(Text.literal("ВЫБРАТЬ И СМЕНИТЬ"), panelLeft + panelWidth - 132,
                panelTop + 37, 120, 20, false, b -> {
                    String entered = targetField.getText().trim();
                    if (!entered.isEmpty() && entered.matches("[A-Za-z0-9_]{1,16}")) {
                        target = entered;
                    }
                });
        }
        int tabY = panelTop + (manualOpen ? 65 : 42);
        int tabGap = 10;
        int tabW = (panelWidth - 20 - tabGap) / 2;
        int tabX0 = panelLeft + 10;
        Text muteText = Text.literal(!banTab && !historyTab && !otherTab ? "✓ МУТЫ" : "МУТЫ")
            .formatted(!banTab && !historyTab && !otherTab ? Formatting.WHITE : Formatting.WHITE, Formatting.BOLD);
        Text banText = Text.literal(banTab && !otherTab ? "✓ БАНЫ" : "БАНЫ")
            .formatted(banTab && !otherTab ? Formatting.WHITE : Formatting.WHITE, Formatting.BOLD);
        addMenuButton(muteText, tabX0, tabY, tabW, 22, !banTab && !historyTab && !otherTab, b -> {
            banTab = false; historyTab = false; otherTab = false; page = 0; openSubmenu = ""; init();
        });
        addMenuButton(banText, tabX0 + tabW + tabGap, tabY, tabW, 22, banTab && !otherTab, b -> {
            banTab = true; historyTab = false; otherTab = false; page = 0; openSubmenu = ""; init();
        });

        int pageStart = pageStart();
        int pageEnd = Math.min(pageStart + pageSize(), list.size());
        if (!historyTab && !otherTab) for (int i = pageStart; i < pageEnd; i++) {
            Punishment punishment = list.get(i);
            int relative = i - pageStart;
            int col = relative % 2, row = relative / 2;
            int x = colX(col), y = rowY(row);
            String key = submenuKey(i);
            int arrowWidth = key.isEmpty() ? 0 : 24;
            int starWidth = 20;
            int arrowGap = key.isEmpty() ? 0 : 4;
            int textWidth = columnWidth - arrowWidth - starWidth - arrowGap;
            boolean favorite = FavoriteStore.isFavorite(favoriteKey(punishment));
            if (!key.isEmpty() && col == 0) {
                addMenuButton(Text.literal("‹"), x, y, arrowWidth, buttonHeight, false, favorite, b -> {
                    openSubmenu = openSubmenu.equals(key) ? "" : key;
                    init();
                });
                addRuleButton(Text.literal(punishment.label() + " · " + punishment.duration()),
                    x + arrowWidth + arrowGap, y, textWidth, buttonHeight, false, favorite, b -> punish(punishment));
            } else if (!key.isEmpty()) {
                addRuleButton(Text.literal(punishment.label() + " · " + punishment.duration()),
                    x, y, textWidth, buttonHeight, false, favorite, b -> punish(punishment));
                addMenuButton(Text.literal("›"), x + textWidth + arrowGap, y, arrowWidth, buttonHeight, false, favorite, b -> {
                    openSubmenu = openSubmenu.equals(key) ? "" : key;
                    init();
                });
            } else {
                addRuleButton(Text.literal(punishment.label() + " · " + punishment.duration()),
                    x, y, columnWidth - starWidth, buttonHeight, false, favorite, b -> punish(punishment));
            }
            addMenuButton(Text.literal(favorite ? "★" : "☆").formatted(Formatting.WHITE),
                x + columnWidth - starWidth, y, starWidth, buttonHeight, false, favorite, b -> toggleFavorite(punishment));
        }

        if (!openSubmenu.isEmpty() && !historyTab && !otherTab) {
            int idx = submenuIndex(openSubmenu);
            List<Punishment> choices = submenuChoices(openSubmenu);
            popupWidth = columnWidth;
            popupHeight = choices.size() * (buttonHeight + 2) + 8;
            popupX = popupTargetX(idx, popupWidth);
            popupY = popupTargetY(idx, popupHeight);
            for (int i = 0; i < choices.size(); i++) {
                Punishment choice = choices.get(i);
                addRuleButton(Text.literal(choice.label() + " · " + choice.duration()),
                    popupX + 4, popupY + 4 + i * (buttonHeight + 2), popupWidth - 8, buttonHeight, false, b -> punish(choice));
            }
        }

        int footerY = panelTop + panelHeight - 39;
        // Keep the user's toggle for the in-chat /unmute notification.
        if (!historyTab && !otherTab) {
            boolean notifications = MuteNoticeSettings.isEnabled();
            addMenuButton(Text.literal("УВЕДОМЛЕНИЯ: " + (notifications ? "ВКЛ" : "ВЫКЛ")),
                panelLeft + 10, footerY - 48, 150, 19, notifications, b -> {
                    MuteNoticeSettings.toggle();
                    init();
                });
        }
        if (!historyTab) {
            addMenuButton(Text.literal(otherTab ? "✓ ПОИСК ПО НИКУ" : "ПОИСК ПО НИКУ"),
                panelLeft + 10, footerY - 25, 150, 19, otherTab, b -> {
                    otherTab = !otherTab;
                    historyTab = false;
                    banTab = false;
                    page = 0;
                    searchScroll = 0;
                    openSubmenu = "";
                    init();
                });
        }
        if (otherTab) {
            searchField = new TextFieldWidget(textRenderer, panelLeft + 12, panelTop + 91,
                panelWidth - 24, 20, Text.literal("Ник игрока"));
            searchField.setMaxLength(16);
            searchField.setText(searchNick);
            searchField.setPlaceholder(Text.literal("Введите ник игрока..."));
            searchField.setChangedListener(value -> {
                searchNick = value;
                searchScroll = 0;
                confirmClear = false;
            });
            addDrawableChild(searchField);

            // Keep the clear control present whenever the player-search tab is open.
            addDangerButton(Text.literal(confirmClear ? "ТОЧНО ОЧИСТИТЬ?" : "ОЧИСТИТЬ"),
                panelLeft + 170, footerY - 25, 126, 19, b -> {
                    if (searchNick.isBlank()) return;
                    if (confirmClear) {
                        PunishmentHistory.clearPlayer(searchNick.trim());
                        searchScroll = 0;
                        confirmClear = false;
                    } else {
                        confirmClear = true;
                    }
                    init();
                });
        }
        if (historyTab) {
            int searchY = panelTop + (manualOpen ? 91 : 68);
            historySearchField = new TextFieldWidget(textRenderer, panelLeft + 12,
                searchY, panelWidth - 104, 20, Text.literal("Номер наказания"));
            historySearchField.setMaxLength(8);
            historySearchField.setText(historySearchInput);
            historySearchField.setPlaceholder(Text.literal("Номер наказания..."));
            addDrawableChild(historySearchField);
            addMenuButton(Text.literal("НАЙТИ"), panelLeft + panelWidth - 84, searchY, 72, 20,
                false, b -> {
                    historySearchInput = historySearchField.getText();
                    historySearch = historySearchInput.replaceAll("[^0-9]", "");
                    historyScroll = 0;
                    init();
                });

            List<HistoryRow> rows = historyRows();
            int y = panelTop + (manualOpen ? 120 : 98);
            int bottom = panelTop + panelHeight - 68;
            int index = Math.min(historyScroll, Math.max(0, rows.size() - 1));
            for (int i = index; i < rows.size(); i++) {
                HistoryRow row = rows.get(i);
                int rowHeight = row.isHeader() ? 18 : 34;
                if (y + rowHeight > bottom) break;
                if (!row.isHeader() && row.entry().type().equalsIgnoreCase("МУТ")) {
                    PunishmentHistory.Entry entry = row.entry();
                    addDangerButton(Text.literal("АНМУТ").formatted(Formatting.WHITE, Formatting.BOLD),
                        panelLeft + panelWidth - 91, y + 5, 76, 19, b -> {
                            MinecraftClient client = MinecraftClient.getInstance();
                            if (client.getNetworkHandler() != null) {
                                client.getNetworkHandler().sendChatCommand("unmute " + entry.player());
                                PunishmentHistory.remove(entry);
                                historyScroll = Math.min(historyScroll,
                                    Math.max(0, historyRows().size() - historyVisibleCount()));
                                confirmClear = false;
                                init();
                            }
                        });
                }
                y += rowHeight;
            }
        }
        if (historyTab) {
            addDangerButton(Text.literal(confirmClear ? "ТОЧНО ОЧИСТИТЬ ИСТОРИЮ?" : "ОЧИСТИТЬ ИСТОРИЮ"),
                panelLeft + 10, footerY - 25, 190, 19, b -> {
                    if (confirmClear) {
                        PunishmentHistory.clearAll();
                        historyScroll = 0;
                        page = 0;
                        confirmClear = false;
                    } else {
                        confirmClear = true;
                    }
                    init();
                });
        }
        addMenuButton(Text.literal("ЗАКРЫТЬ"), panelLeft + (panelWidth - 120) / 2,
            footerY, 120, 21, false, b -> close());
        // History is a utility action in the lower-right, not a third top-level tab.
        addMenuButton(Text.literal(historyTab ? "НАЗАД" : "ИСТОРИЯ"),
            panelLeft + panelWidth - 98, footerY - 25, 88, 19, historyTab, b -> {
                historyTab = !historyTab;
                otherTab = false;
                banTab = false;
                page = 0;
                confirmClear = false;
                openSubmenu = "";
                init();
            });
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (otherTab) {
            int maxScroll = Math.max(0, playerRuleStats().size() - 7);
            int next = Math.max(0, Math.min(maxScroll, searchScroll + (verticalAmount < 0 ? 1 : -1)));
            if (next != searchScroll) { searchScroll = next; init(); return true; }
        } else if (historyTab) {
            int maxScroll = Math.max(0, historyRows().size() - historyVisibleCount());
            int next = Math.max(0, Math.min(maxScroll, historyScroll + (verticalAmount < 0 ? 1 : -1)));
            if (next != historyScroll) {
                historyScroll = next;
                init();
                return true;
            }
        } else {
            int next = Math.max(0, Math.min(pageCount() - 1, page + (verticalAmount < 0 ? 1 : -1)));
            if (next != page) {
                page = next;
                openSubmenu = "";
                init();
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (!historyTab && !otherTab) {
            String hovered = "";
            List<Punishment> list = currentList();
            int pageStart = pageStart();
            int pageEnd = Math.min(pageStart + pageSize(), list.size());
            for (int i = pageStart; i < pageEnd; i++) {
                String key = submenuKey(i);
                if (key.isEmpty()) continue;
                int relative = i - pageStart;
                int col = relative % 2, row = relative / 2;
                int x = colX(col), y = rowY(row);
                int arrowX = col == 0 ? x : x + columnWidth - 44;
                if (mouseX >= arrowX - 3 && mouseX <= arrowX + 23 && mouseY >= y - 3 && mouseY <= y + buttonHeight + 3) {
                    hovered = key;
                    break;
                }
            }
            if (!hovered.isEmpty() && !hovered.equals(openSubmenu)) {
                openSubmenu = hovered;
                init();
            } else if (hovered.isEmpty() && !openSubmenu.isEmpty() && !pointerInActiveArea(mouseX, mouseY)) {
                openSubmenu = "";
                init();
            }
        }
        super.mouseMoved(mouseX, mouseY);
    }

    private void punish(Punishment punishment) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.getNetworkHandler() == null || target == null || target.isBlank()) return;
        String command;
        if (banTab && punishment.duration().equals("Навсегда")) {
            command = "ban " + target + " " + punishment.reason();
        } else {
            String root = banTab ? "tempban" : "tempmute";
            command = root + " " + target + " " + punishment.duration() + " " + punishment.reason();
        }
        client.getNetworkHandler().sendChatCommand(command);
        PunishmentHistory.add(target, banTab ? "БАН" : "МУТ", punishment.label(), punishment.duration());
        if (!banTab) {
            MuteHistory.add(target, punishment.duration(), punishment.reason());
            if (MuteNoticeSettings.isEnabled()) {
                Text unmute = Text.literal("РАЗМУТИТЬ")
                    .styled(style -> style.withColor(Formatting.GREEN).withBold(true)
                        .withUnderline(true)
                        .withClickEvent(new net.minecraft.text.ClickEvent(
                            net.minecraft.text.ClickEvent.Action.RUN_COMMAND, "/unmute " + target))
                        .withHoverEvent(new net.minecraft.text.HoverEvent(
                            net.minecraft.text.HoverEvent.Action.SHOW_TEXT,
                            Text.literal("Нажмите, чтобы выполнить /unmute " + target))));
                Text notice = Text.literal(" Игрок ")
                    .formatted(Formatting.WHITE)
                    .append(Text.literal(target).formatted(Formatting.YELLOW, Formatting.BOLD))
                    .append(Text.literal(" успешно наказан! ").formatted(Formatting.WHITE))
                    .append(unmute);
                client.player.sendMessage(notice, false);
            }
        }
        close();
    }

    private void drawInfoRow(DrawContext context, int y, String first, String second) {
        int left = panelLeft + 10, right = panelLeft + panelWidth - 10;
        context.fill(left, y, right, y + 28, 0xFF20252B);
        context.fill(left + 1, y + 1, right - 1, y + 27, 0xFFB9C7D6);
        context.fill(left + 3, y + 3, right - 3, y + 25, 0xFF3D4854);
        context.fill(left + 4, y + 4, right - 4, y + 5, 0xFFB9854D);
        context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(first, panelWidth - 38),
            left + 9, y + 4, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(second, panelWidth - 38),
            left + 9, y + 16, 0xFFFFFFFF);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        // Industrial Create-inspired control console: dark steel, copper and aged brass.
        context.fill(panelLeft - 3, panelTop - 3, panelLeft + panelWidth + 3, panelTop + panelHeight + 3, 0xFF101820);
        context.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xFF202832);
        context.fill(panelLeft + 2, panelTop + 2, panelLeft + panelWidth - 2, panelTop + panelHeight - 2, 0xFF3D4854);
        context.fill(panelLeft + 4, panelTop + 4, panelLeft + panelWidth - 4, panelTop + 6, 0xFFB9854D);
        context.fill(panelLeft + 4, panelTop + 7, panelLeft + panelWidth - 4, panelTop + 8, 0xFF8A9BAD);
        context.fill(panelLeft + 4, panelTop + 12, panelLeft + panelWidth - 4, panelTop + 13, 0xFFB9C7D6);
        context.fill(panelLeft + panelWidth / 2 - 42, panelTop + 15, panelLeft + panelWidth / 2 + 42, panelTop + 16, 0xFFDAE5F0);
        int tabDividerY = panelTop + (manualOpen ? 89 : 68);
        context.fill(panelLeft + 4, tabDividerY, panelLeft + panelWidth - 4, tabDividerY + 2, 0xFFDAE5F0);
        context.fill(panelLeft + 10, tabDividerY + 4, panelLeft + panelWidth - 10, tabDividerY + 5, 0xFFB9C7D6);
        if (!manualOpen) {
            context.fill(panelLeft + 4, panelTop + 57, panelLeft + panelWidth - 4, panelTop + 59, 0xFF8A9BAD);
        }
        context.fill(panelLeft + 4, panelTop + panelHeight - 35, panelLeft + panelWidth - 4, panelTop + panelHeight - 33, 0xFFDAE5F0);
        context.fill(panelLeft + 2, panelTop + 4, panelLeft + 4, panelTop + panelHeight - 4, 0xFFDAE5F0);
        context.fill(panelLeft + 6, panelTop + 73, panelLeft + 8, panelTop + panelHeight - 40, 0xFFB9D7EE);
        context.fill(panelLeft + panelWidth - 8, panelTop + 73, panelLeft + panelWidth - 6, panelTop + panelHeight - 40, 0xFFB9D7EE);
        context.fill(panelLeft + panelWidth - 4, panelTop + 4, panelLeft + panelWidth - 2, panelTop + panelHeight - 4, 0xFFDAE5F0);
        // Corner rivets and small industrial markings.
        int rivet = 0xFFF4FAFF;
        context.fill(panelLeft + 8, panelTop + 10, panelLeft + 12, panelTop + 14, rivet);
        context.fill(panelLeft + panelWidth - 12, panelTop + 10, panelLeft + panelWidth - 8, panelTop + 14, rivet);
        context.fill(panelLeft + 8, panelTop + panelHeight - 14, panelLeft + 12, panelTop + panelHeight - 10, rivet);
        context.fill(panelLeft + panelWidth - 12, panelTop + panelHeight - 14, panelLeft + panelWidth - 8, panelTop + panelHeight - 10, rivet);
        // Winter garland and snowflake accents.
        for (int i = 0; i < 9; i++) {
            int sx = panelLeft + 22 + i * (panelWidth - 44) / 8;
            int sy = panelTop + 19 + (i % 2 == 0 ? 0 : 2);
            context.fill(sx, sy, sx + 2, sy + 2, 0xFFEAF6FF);
        }
        context.drawCenteredTextWithShadow(textRenderer, manualOpen
            ? (target.isBlank() ? "Выберите игрока для наказания" : "Наказание игрока: " + target)
            : "Наказание игрока: " + target, width / 2, panelTop + 27, 0xFFFFFFFF);
        String sectionName = historyTab ? "ЖУРНАЛ НАКАЗАНИЙ" : (otherTab ? "ПОИСК НАРУШЕНИЙ" : (banTab ? "БАНЫ" : "МУТЫ"));
        context.drawCenteredTextWithShadow(textRenderer, "❄ " + sectionName + " ❄"
            + (historyTab ? "   /   ЗАПИСЕЙ: " + PunishmentHistory.entries().size() : "   /   СТРАНИЦА " + (page + 1)),
            width / 2, panelTop + panelHeight - 14, 0xFFFFFFFF);
        if (otherTab) {
            List<PunishmentHistory.RuleStat> stats = playerRuleStats();
            if (searchNick.isBlank()) {
                context.drawCenteredTextWithShadow(textRenderer, "Введите ник, чтобы посмотреть нарушения",
                    width / 2, panelTop + 145, 0xFFEAF2FA);
            } else if (stats.isEmpty()) {
                context.drawCenteredTextWithShadow(textRenderer, "Для игрока " + searchNick + " записей нет",
                    width / 2, panelTop + 145, 0xFFEAF2FA);
            } else {
                int start = Math.min(searchScroll, Math.max(0, stats.size() - 7));
                int end = Math.min(start + 7, stats.size());
                for (int i = start; i < end; i++) {
                    PunishmentHistory.RuleStat stat = stats.get(i);
                    int y = panelTop + 126 + (i - start) * 29;
                    int left = panelLeft + 10, right = panelLeft + panelWidth - 10;
                    context.fill(left, y, right, y + 25, 0xFF20252B);
                    context.fill(left + 1, y + 1, right - 1, y + 24, 0xFFB9C7D6);
                    context.fill(left + 3, y + 3, right - 3, y + 22, 0xFF3D4854);
                    context.drawTextWithShadow(textRenderer,
                        textRenderer.trimToWidth(stat.rule(), panelWidth - 92),
                        left + 9, y + 8, 0xFFFFFFFF);
                    String count = "x" + stat.count();
                    context.drawTextWithShadow(textRenderer, count,
                        right - 12 - textRenderer.getWidth(count), y + 8, 0xFFFFFFFF);
                }
            }
        }
        if (historyTab) {
            List<HistoryRow> rows = historyRows();
            int contentTop = panelTop + (manualOpen ? 120 : 98);
            int contentBottom = panelTop + panelHeight - 68;
            context.enableScissor(panelLeft + 8, contentTop, panelLeft + panelWidth - 8, contentBottom);
            if (rows.isEmpty()) {
                context.drawCenteredTextWithShadow(textRenderer,
                    historySearch.isBlank() ? "История наказаний пока пуста" : "Наказание с таким номером не найдено",
                    width / 2, contentTop + 10, 0xFFEAF2FA);
            } else {
                int y = contentTop;
                for (int i = Math.min(historyScroll, rows.size() - 1); i < rows.size(); i++) {
                    HistoryRow row = rows.get(i);
                    if (row.isHeader()) {
                        int h = 18;
                        if (y + h > contentBottom) break;
                        context.fill(panelLeft + 12, y + 7, panelLeft + panelWidth - 12, y + 9, 0xFF8A6B25);
                        context.drawTextWithShadow(textRenderer, row.dateLabel(),
                            panelLeft + 20, y, 0xFFE0B64C);
                        y += h;
                    } else {
                        int h = 34;
                        if (y + h > contentBottom) break;
                        PunishmentHistory.Entry entry = row.entry();
                        int left = panelLeft + 10, right = panelLeft + panelWidth - 10;
                        context.fill(left, y, right, y + 30, 0xFF20252B);
                        context.fill(left + 1, y + 1, right - 1, y + 29, 0xFFB9C7D6);
                        context.fill(left + 3, y + 3, right - 3, y + 27, 0xFF3D4854);
                        context.fill(left + 4, y + 4, right - 4, y + 5, 0xFFB9854D);
                        String number = "№" + row.number();
                        String first = "  " + entry.player() + "  ·  " + entry.type()
                            + "  ·  " + entry.duration() + "  ·  " + entry.date();
                        String second = "Причина: " + entry.rule();
                        context.drawTextWithShadow(textRenderer, number, left + 9, y + 4, 0xFFFFFFFF);
                        context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(first,
                            panelWidth - 132 - textRenderer.getWidth(number)),
                            left + 9 + textRenderer.getWidth(number), y + 4, 0xFFFFFFFF);
                        context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(second, panelWidth - 132),
                            left + 9, y + 16, 0xFFFFFFFF);
                        y += h;
                    }
                }
            }
            context.disableScissor();
        }
        if (!openSubmenu.isEmpty() && !banTab && !historyTab) {
            context.fill(popupX - 2, popupY - 2, popupX + popupWidth + 2, popupY + popupHeight + 2, 0xFF20252B);
            context.fill(popupX, popupY, popupX + popupWidth, popupY + popupHeight, 0xFFB9C7D6);
            context.fill(popupX + 2, popupY + 2, popupX + popupWidth - 2, popupY + popupHeight - 2, 0xFF302A23);
        }
        super.render(context, mouseX, mouseY, delta);
        // Cyan outline for hover; selected tab gets a persistent blue outline.
        for (Outline outline : outlines) {
            boolean hovered = mouseX >= outline.x() && mouseX < outline.x() + outline.width()
                && mouseY >= outline.y() && mouseY < outline.y() + outline.height();
            if (hovered || outline.selected() || outline.favorite()) {
                int color = outline.favorite()
                    ? 0xFFD97820
                    : (hovered || outline.selected() ? 0xFFFFFFFF : 0xFFEAF6FF);
                context.fill(outline.x(), outline.y(), outline.x() + outline.width(), outline.y() + 1, color);
                context.fill(outline.x(), outline.y() + outline.height() - 1, outline.x() + outline.width(), outline.y() + outline.height(), color);
                context.fill(outline.x(), outline.y(), outline.x() + 1, outline.y() + outline.height(), color);
                context.fill(outline.x() + outline.width() - 1, outline.y(), outline.x() + outline.width(), outline.y() + outline.height(), color);
            }
        }
    }
}