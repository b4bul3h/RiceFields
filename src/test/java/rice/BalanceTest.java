package rice;

import java.util.Comparator;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static rice.Game.*;

/** Сравнение семи вариантов ограничения числа домов. */
class BalanceTest {
    /** Фиксирует фактическую длительность и счёт для повторения опыта. */
    @Test void compareStrategies() {
        int[][] expected = {{21, 6, 13}, {23, 10, 13}, {23, 13, 12},
                {20, 13, 11}, {19, 13, 11}, {20, 13, 11}, {20, 13, 11}};
        for (int limit = 1; limit <= expected.length; limit++) {
            Game game = new Game();
            while (game.outcome().isEmpty() && game.day() < 100)
                game.play(command(game, limit));
            assertArrayEquals(expected[limit - 1], new int[]{game.day(),
                    game.now().player().land(), game.now().bot().land()});
        }
    }

    /** Меняет только предел строительства при прочих равных условиях. */
    private int command(Game game, int limit) {
        Farm f = game.now().player();
        if (f.houses() < limit && f.error(BUILD, 0).isEmpty()) return BUILD;
        int fallback = f.water() >= 4 && f.rice() < 12 ? IRRIGATE : WATER;
        return IntStream.range(0, COUNT).boxed()
                .filter(i -> game.owner(i) == 0 && cost(i) <= f.people())
                .min(Comparator.comparingInt(Game::cost)
                        .thenComparingInt(Integer::intValue))
                .orElse(fallback);
    }
}
