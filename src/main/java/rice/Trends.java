package rice;

import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Графики показателей обеих сторон с общей осью дней. */
final class Trends {
    static final List<String> NAMES = List.of("Вода", "Рис", "Крестьяне",
            "Дома", "Участки", "Урожай");
    private final ComboBox<String> metric = new ComboBox<>();
    private final LineChart<Number, Number> chart =
            new LineChart<>(new NumberAxis(), new NumberAxis());
    private List<Game.Day> days = List.of();

    /** Создаёт переключатель показателя и область графика. */
    VBox panel() {
        metric.getItems().addAll(NAMES);
        metric.getSelectionModel().select(4);
        metric.setOnAction(e -> plot());
        chart.setAnimated(false);
        chart.getXAxis().setLabel("Завершённые дни");
        VBox.setVgrow(chart, Priority.ALWAYS);
        return new VBox(12, new HBox(15, new Label("Показатель"), metric), chart);
    }

    /** Принимает снимки из текущей или загруженной партии. */
    void update(Game game) {
        days = game.history();
        plot();
    }

    /** Перестраивает обе линии для выбранной величины. */
    private void plot() {
        chart.getData().clear();
        chart.getYAxis().setLabel(metric.getValue());
        series("Вы", Game.Day::player);
        series("Соперник", Game.Day::bot);
    }

    /** Добавляет по одной точке на день, включая начальное состояние. */
    private void series(String name, Function<Game.Day, Farm> side) {
        var line = new XYChart.Series<Number, Number>();
        line.setName(name);
        int index = metric.getSelectionModel().getSelectedIndex();
        IntStream.range(0, days.size()).forEach(i -> line.getData().add(
                new XYChart.Data<>(i, side.apply(days.get(i)).value(index))));
        chart.getData().add(line);
    }
}
