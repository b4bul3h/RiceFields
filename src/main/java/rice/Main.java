package rice;

import javafx.application.Application;
import org.apache.logging.log4j.*;

/** Точка входа для запуска JAR с графикой и без неё. */
public final class Main {
    private static final Logger LOG = LogManager.getLogger(Main.class);

    /** Закрывает служебный конструктор. */
    private Main() {}

    /** Открывает окно либо выполняет демонстрацию по ключу --demo. */
    public static void main(String[] args) {
        try {
            if (args.length == 1 && args[0].equals("--demo")) demo();
            else Application.launch(RiceApp.class, args);
        } catch (RuntimeException | LinkageError ex) {
            LOG.error("Проверьте JDK 17, графическую среду и папку lib.", ex);
            System.exit(1);
        }
    }

    /** Показывает партию с пассивным игроком до объявления победителя. */
    private static void demo() {
        Game game = new Game();
        String newline = System.lineSeparator();
        while (game.outcome().isEmpty()) {
            game.play(Game.WATER);
            Game.Day day = game.now();
            LOG.info("День {}{}  Игрок — {}{}    {}{}  Соперник — {}{}    {}",
                    game.day(), newline,
                    Game.label(day.yours()), newline, resources(day.player()), newline,
                    Game.label(day.theirs()), newline, resources(day.bot()));
        }
        LOG.info("{}: {} / {}", game.outcome(),
                game.now().player().land(), game.now().bot().land());
    }

    /** Перечисляет показатели хозяйства после завершения дня. */
    private static String resources(Farm farm) {
        return "Вода: %d | Рис: %d | Крестьяне: %d | Дома: %d | Участки: %d | Урожай: %d"
                .formatted(farm.water(), farm.rice(), farm.people(),
                        farm.houses(), farm.land(), farm.crop());
    }
}
