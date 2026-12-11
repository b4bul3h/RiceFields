package rice;

import java.util.Comparator;
import java.util.stream.IntStream;

/** Детерминированный соперник с приоритетом роста поселения. */
final class Bot {
    /** Запрещает создание объекта без состояния. */
    private Bot() {}

    /** Выбирает приказ, исключая клетку, уже выбранную человеком. */
    static int choose(Game game, int reserved) {
        Farm farm = game.now().bot();
        if (farm.houses() < 3 && farm.error(Game.BUILD, 0).isEmpty())
            return Game.BUILD;
        int best = IntStream.range(0, Game.COUNT).boxed()
                .filter(i -> i != reserved && game.owner(i) == 0)
                .min(Comparator.comparingInt(Game::cost)
                        .thenComparingInt(Integer::intValue))
                .orElse(Game.WATER);
        if (best >= 0 && farm.people() >= Game.cost(best)) return best;
        if (farm.water() < 4) return Game.WATER;
        return farm.rice() < 12 ? Game.IRRIGATE : Game.WATER;
    }
}
