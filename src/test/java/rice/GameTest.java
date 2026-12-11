package rice;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static rice.Game.*;

/** Правила проверяются через границу полного игрового дня. */
class GameTest {
    private final Game game = new Game();
    @TempDir Path dir;

    /** Проверяет стартовые позиции и порог на нечётном поле. */
    @Test void startState() {
        assertEquals(1, game.owner(24));
        assertEquals(2, game.owner(0));
        assertEquals(13, GOAL);
        assertEquals(new Farm(6, 12, 4, 1, 1, 4), game.now().player());
        assertEquals(game.now().player(), game.now().bot());
        assertEquals(1, game.history().size());
    }

    /** Соперник не может занять только что выбранный участок. */
    @Test void contestedPlot() {
        game.play(1);
        assertEquals(1, game.owner(1));
        assertEquals(2, game.owner(23));
        assertEquals(3, game.now().player().people());
    }

    /** Наём последнего доступного поселенца не блокирует развитие. */
    @Test void exactCost() {
        game.play(2);
        assertEquals(new Farm(6, 14, 1, 1, 2, 6), game.now().player());
    }

    /** Полив влияет на следующий сбор, а не на текущий. */
    @Test void delayedIrrigation() {
        game.play(IRRIGATE);
        assertEquals(new Farm(3, 16, 5, 1, 1, 9), game.now().player());
        game.play(WATER);
        assertEquals(new Farm(8, 25, 6, 1, 1, 3), game.now().player());
    }

    /** Дом вступает в действие в день строительства. */
    @Test void houseAccounting() {
        game.play(1);
        game.play(BUILD);
        assertEquals(new Farm(2, 11, 4, 2, 2, 4), game.now().player());
    }

    /** При дефиците риса работает базовый дом. */
    @Test void scarceRice() {
        Farm farm = new Farm(0, 0, 1, 3, 3, 7);
        assertEquals(new Farm(5, 4, 2, 3, 3, 8), farm.next(WATER, 0));
    }

    /** Вся серия недопустимых ходов сохраняет начальное состояние. */
    @Test void rejectedOrders() {
        var before = game.history();
        for (int command : new int[]{-4, 25, 0, 24, 4, BUILD}) {
            assertThrows(IllegalArgumentException.class, () -> game.play(command));
            assertEquals(before, game.history());
        }
        assertEquals(0, game.owner(4));
    }

    /** Третий подряд полив невозможен. */
    @Test void noWater() {
        game.play(IRRIGATE);
        game.play(IRRIGATE);
        assertThrows(IllegalArgumentException.class, () -> game.play(IRRIGATE));
        assertEquals(2, game.day());
        assertEquals(0, game.now().player().water());
    }

    /** Проверяет последнюю свободную клетку и блокировку после победы. */
    @Test void humanWin() {
        int[] actions = {1, BUILD, 5, WATER, BUILD, 2, 10, 16, WATER, 6,
                WATER, 3, WATER, 11, WATER, 15, WATER, 7, WATER, WATER, 4, WATER};
        IntStream.of(actions).forEach(game::play);
        assertEquals("", game.outcome());
        assertEquals(12, game.now().bot().land());
        assertEquals(12, game.now().player().land());
        game.play(20);
        assertEquals("Вы победили", game.outcome());
        assertEquals(13, game.now().player().land());
        assertThrows(IllegalStateException.class, () -> game.play(WATER));
        assertEquals(23, game.day());
    }

    /** Пассивная стратегия уступает автоматическому сопернику. */
    @Test void botWin() {
        IntStream.range(0, 18).forEach(i -> game.play(WATER));
        assertEquals("Победил соперник", game.outcome());
        assertEquals(13, game.now().bot().land());
    }

    /** Загруженная копия при том же приказе развивается идентично. */
    @Test void roundTrip() throws IOException {
        Path file = dir.resolve("поле.rice");
        Save.write(game, file);
        assertEquals(game.history(), Save.read(file).history());
        game.play(1);
        game.play(BUILD);
        Save.write(game, file);
        Game loaded = Save.read(file);
        assertEquals(game.history(), loaded.history());
        IntStream.range(0, COUNT).forEach(i -> assertEquals(game.owner(i), loaded.owner(i)));
        loaded.play(WATER);
        game.play(WATER);
        assertEquals(game.history(), loaded.history());
    }

    /** Подмена одного числового значения обнаруживается при загрузке. */
    @Test void changedSnapshot() throws IOException {
        Path file = dir.resolve("save.rice");
        game.play(WATER);
        Save.write(game, file);
        Files.writeString(file, Files.readString(file).replace("water=11,", "water=99,"));
        assertThrows(IOException.class, () -> Save.read(file));
        assertEquals(11, game.now().player().water());
    }

    /** Проверяет отсутствие файла, чужой формат и превышение лимита. */
    @Test void badFiles() throws IOException {
        Path file = dir.resolve("no.rice");
        assertThrows(IOException.class, () -> Save.read(file));
        Files.writeString(file, "unknown");
        assertThrows(IOException.class, () -> Save.read(file));
        Files.write(file, new byte[1_000_001]);
        assertThrows(IOException.class, () -> Save.read(file));
        assertThrows(IOException.class, () -> Save.write(game, dir.resolve("missing/a")));
    }

    /** Сверяет шесть значений, из которых строятся линии. */
    @Test void metrics() {
        Farm f = new Farm(3, 25, 7, 2, 8, 9);
        assertArrayEquals(new int[]{3, 25, 7, 2, 8, 9},
                IntStream.range(0, 6).map(f::value).toArray());
        assertThrows(IllegalArgumentException.class, () -> f.value(6));
    }

    /** Проверяет баланс карты и ресурсов в 500 воспроизводимых партиях. */
    @Test void randomGames() {
        Random random = new Random(2514);
        for (int n = 0; n < 500; n++) {
            Game sample = new Game();
            while (sample.outcome().isEmpty() && sample.day() < 100) {
                int[] valid = IntStream.range(BUILD, COUNT)
                        .filter(i -> i < 0 || sample.owner(i) == 0)
                        .filter(i -> sample.now().player().error(i, cost(i)).isEmpty())
                        .toArray();
                sample.play(valid[random.nextInt(valid.length)]);
                checkSide(sample, 1, sample.now().player());
                checkSide(sample, 2, sample.now().bot());
                assertEquals(sample.day() + 1, sample.history().size());
            }
            assertFalse(sample.outcome().isEmpty());
        }
    }

    /** Сверяет территорию с картой и исключает отрицательные значения. */
    private void checkSide(Game sample, int side, Farm f) {
        assertEquals(f.land(), IntStream.range(0, COUNT)
                .filter(i -> sample.owner(i) == side).count());
        assertTrue(f.houses() <= f.land());
        assertTrue(IntStream.range(0, 6).map(f::value).allMatch(v -> v >= 0));
    }
}
