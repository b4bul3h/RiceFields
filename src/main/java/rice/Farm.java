package rice;

/**
 * Неизменяемое состояние хозяйства на границе двух дней.
 * @param water запас воды
 * @param rice рис на складе
 * @param people свободные крестьяне
 * @param houses действующие дома
 * @param land занятые клетки
 * @param crop урожай для следующего сбора
 */
public record Farm(int water, int rice, int people,
                   int houses, int land, int crop) {
    /** Начальные запасы одинаковы у обеих сторон. */
    static Farm start() {
        return new Farm(6, 12, 4, 1, 1, 4);
    }

    /** Возвращает причину отказа или пустую строку для допустимого приказа. */
    String error(int order, int cost) {
        if (order == Game.WATER) return "";
        if (order == Game.IRRIGATE)
            return water < 3 ? "Для полива нужно 3 ед. воды." : "";
        if (order == Game.BUILD) {
            if (houses >= land) return "Сначала освойте участок для дома.";
            if (water < 4 || rice < 8 || people < 1)
                return "Для дома нужны 4 воды, 8 риса и 1 крестьянин.";
            return "";
        }
        return people < cost ? "Нужно крестьян: " + cost
                + ". Доступно: " + people + "." : "";
    }

    /** Списывает затраты, затем рассчитывает прирост, сбор и созревание. */
    Farm next(int order, int cost) {
        int built = order == Game.BUILD ? 1 : 0;
        int watered = order == Game.IRRIGATE ? 1 : 0;
        int stock = rice - 8 * built;
        int homes = houses + built;
        int plots = land + (order >= 0 ? 1 : 0);
        int births = 1 + Math.min(homes - 1, stock);
        int workers = people - cost - built + births;
        int harvest = Math.min(crop, 2 * workers);
        int growth = 2 + Math.min(plots, 3) + 6 * watered;
        int gain = order == Game.WATER ? 5 : 0;
        return new Farm(water + gain - 4 * built - 3 * watered,
                stock - (births - 1) + harvest, workers, homes, plots,
                crop - harvest + growth);
    }

    /** Выбирает значение для одной из шести серий графика. */
    int value(int index) {
        return switch (index) {
            case 0 -> water;
            case 1 -> rice;
            case 2 -> people;
            case 3 -> houses;
            case 4 -> land;
            case 5 -> crop;
            default -> throw new IllegalArgumentException("Нет показателя");
        };
    }
}
