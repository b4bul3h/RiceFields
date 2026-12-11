package rice;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.apache.logging.log4j.*;

/** Чтение с проверочным воспроизведением и запись через временный файл. */
final class Save {
    private static final Logger LOG = LogManager.getLogger(Save.class);

    /** Исключает создание экземпляров файлового сервиса. */
    private Save() {}

    /** Записывает правила, все приказы со снимками и итоговую карту. */
    private static String encode(Game game) {
        String rows = game.history().stream()
                .map(d -> d.yours() + " " + d)
                .collect(Collectors.joining("\n"));
        String map = IntStream.range(0, Game.COUNT)
                .mapToObj(i -> String.valueOf(game.owner(i)))
                .collect(Collectors.joining());
        return Game.rules() + "\n" + rows + "\nMAP " + map + "\n";
    }

    /** Заменяет файл только после полной записи данных. */
    static void write(Game game, Path file) throws IOException {
        Path temp = Files.createTempFile(file.toAbsolutePath().getParent(),
                "rice-", ".tmp");
        try {
            Files.writeString(temp, encode(game));
            replace(temp, file);
            LOG.info("Сохранение: день {}", game.day());
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    /** Использует обычное перемещение, если атомарная замена недоступна. */
    private static void replace(Path temp, Path file) throws IOException {
        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** Восстанавливает отдельную партию и сверяет каждое поле со снимками. */
    static Game read(Path file) throws IOException {
        if (Files.size(file) > 1_000_000)
            throw new IOException("Файл слишком велик.");
        String text = Files.readString(file);
        List<String> lines = text.lines().toList();
        if (lines.size() < 3 || !lines.get(0).equals(Game.rules()))
            throw new IOException("Неизвестная версия или формат файла.");
        Game copy = new Game();
        try {
            for (String line : lines.subList(2, lines.size() - 1))
                copy.play(Integer.parseInt(line.split(" ", 2)[0]));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            throw new IOException("Недопустимая последовательность ходов.", ex);
        }
        if (!encode(copy).equals(text))
            throw new IOException("Данные партии повреждены.");
        LOG.info("Загрузка: день {}", copy.day());
        return copy;
    }
}
