package rice;

import java.util.*;

/** Правила поля и последовательность завершённых дней. */
public final class Game {
    static final int WATER = -1, IRRIGATE = -2, BUILD = -3;
    static final int SIZE = 5, COUNT = SIZE * SIZE, GOAL = (COUNT + 1) / 2;
    private static final int[][] COST = {
        {0, 2, 4, 6, 8}, {3, 5, 7, 4, 6}, {4, 6, 8, 6, 4},
        {6, 4, 7, 5, 3}, {8, 6, 4, 2, 0}
    };
    private final int[] owners = new int[COUNT];
    private final List<Day> days = new ArrayList<>();

    /** Снимок двух сторон и приказы, которые к нему привели. */
    record Day(Farm player, Farm bot, int yours, int theirs) {}

    /** Размещает соперников в противоположных углах. */
    public Game() {
        owners[0] = 2;
        owners[COUNT - 1] = 1;
        days.add(new Day(Farm.start(), Farm.start(), 0, 0));
    }

    /** Отдаёт номер владельца, ноль означает свободную клетку. */
    int owner(int cell) { return owners[cell]; }

    /** Находит цену клетки или нулевые затраты поселенцев для команды. */
    static int cost(int cell) {
        return cell < 0 ? 0 : COST[cell / SIZE][cell % SIZE];
    }

    /** Возвращает снимок последнего дня. */
    Day now() { return days.get(days.size() - 1); }

    /** Возвращает номер последнего завершённого дня. */
    int day() { return days.size() - 1; }

    /** Открывает историю только для чтения. */
    List<Day> history() { return List.copyOf(days); }

    /** Вычисляет исход по текущему числу участков. */
    String outcome() {
        if (now().player.land() >= GOAL) return "Вы победили";
        if (now().bot.land() >= GOAL) return "Победил соперник";
        return "";
    }

    /** Проверяет приказ до любого изменения состояния. */
    private void validate(int order) {
        if (!outcome().isEmpty()) throw new IllegalStateException("Игра окончена.");
        if (order < BUILD || order >= COUNT)
            throw new IllegalArgumentException("Неизвестный приказ.");
        if (order >= 0 && owner(order) != 0)
            throw new IllegalArgumentException("Участок уже занят.");
        String reason = now().player.error(order, cost(order));
        if (!reason.isEmpty()) throw new IllegalArgumentException(reason);
    }

    /** Выполняет по одному приказу каждой стороны и записывает общий итог. */
    void play(int order) {
        validate(order);
        Farm player = now().player.next(order, cost(order));
        int reply = Bot.choose(this, order);
        Farm bot = now().bot.next(reply, cost(reply));
        if (order >= 0) owners[order] = 1;
        if (reply >= 0) owners[reply] = 2;
        days.add(new Day(player, bot, order, reply));
    }

    /** Формирует подпись к действию в журнале и окне игры. */
    static String label(int order) {
        return switch (order) {
            case WATER -> "набор воды";
            case IRRIGATE -> "полив";
            case BUILD -> "постройка дома";
            default -> "участок " + (order / SIZE + 1) + " × " + (order % SIZE + 1);
        };
    }

    /** Кодирует карту, версию параметров и начальную экономику для файла. */
    static String rules() {
        return "RICE/1 " + Arrays.deepToString(COST) + " " + Farm.start()
                + " water=5 irrigation=3/6 house=4/8/1 births=free+1"
                + " harvest=2 growth=2/3 goal=" + GOAL + " bot=3";
    }
}
