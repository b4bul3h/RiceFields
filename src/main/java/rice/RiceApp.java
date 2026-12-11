package rice;

import java.io.*;
import java.util.stream.IntStream;
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import org.apache.logging.log4j.*;

/** Окно игры. Все изменения состояния проходят через Game.play. */
public final class RiceApp extends Application {
    private static final Logger LOG = LogManager.getLogger(RiceApp.class);
    private final Button[] cells = new Button[Game.COUNT];
    private final Label[] values = new Label[12];
    private final Label title = new Label(), message = new Label();
    private final Trends trends = new Trends();
    private final TabPane tabs = new TabPane();
    private Game game = new Game();
    private Stage window;

    /** Собирает сцену и выводит нулевой день. */
    @Override public void start(Stage stage) {
        window = stage;
        tabs.getTabs().addAll(new Tab("Карта", board()), new Tab("Графики", trends.panel()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        message.setWrapText(true);
        message.setMinHeight(48);
        VBox root = new VBox(14, header(), tabs, message);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        Scene scene = new Scene(root, 990, 716);
        scene.getStylesheets().add(getClass().getResource("/rice.css").toExternalForm());
        stage.setTitle("Рисовые поля");
        stage.setScene(scene);
        stage.setMinWidth(975);
        stage.setMinHeight(740);
        refresh("Выберите свободный участок или один из трёх приказов.");
        stage.show();
    }

    /** Создаёт командную кнопку с единым способом привязки действия. */
    private Button button(String text, Runnable action) {
        Button b = new Button(text);
        b.setOnAction(e -> action.run());
        return b;
    }

    /** Объединяет заголовок и управление файлами. */
    private HBox header() {
        title.getStyleClass().add("title");
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox row = new HBox(10, title, gap, button("Новая игра", this::restart),
                button("Сохранить", () -> file(true)), button("Открыть", () -> file(false)));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** Подтверждает сброс незавершённой партии. */
    private void restart() {
        if (game.day() > 0 && game.outcome().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                    "Начать заново? Несохранённые ходы будут потеряны.");
            alert.initOwner(window);
            if (alert.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        }
        game = new Game();
        tabs.getSelectionModel().select(0);
        refresh("Новая партия. Для победы займите 13 участков.");
    }

    /** Строит сетку участков и панель состояния. */
    private HBox board() {
        GridPane map = new GridPane();
        map.setHgap(7);
        map.setVgap(7);
        IntStream.range(0, cells.length).forEach(i -> {
            cells[i] = button("", () -> act(i));
            cells[i].setPrefSize(94, 78);
            map.add(cells[i], i % Game.SIZE, i / Game.SIZE);
        });
        VBox left = new VBox(14, heading("Займите 13 из 25 участков"), map,
                new Label("Число на клетке — сколько крестьян нужно для освоения."));
        return new HBox(30, left, controls());
    }

    /** Оформляет заголовок раздела в окне. */
    private Label heading(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("heading");
        return label;
    }

    /** Выводит показатели и цены действий. */
    private VBox controls() {
        GridPane stats = new GridPane();
        stats.setHgap(34);
        stats.setVgap(9);
        stats.addRow(0, heading("Хозяйство"), heading("Вы"), heading("Соперник"));
        for (int i = 0; i < 6; i++) {
            values[i] = new Label();
            values[i + 6] = new Label();
            stats.addRow(i + 1, new Label(Trends.NAMES.get(i)), values[i], values[i + 6]);
        }
        return new VBox(13, stats, new Separator(), heading("Один приказ на день"),
                command("Набрать воду    +5", Game.WATER),
                command("Полить рис    −3 воды, +6 к урожаю", Game.IRRIGATE),
                command("Дом    −4 воды, −8 риса, −1 крестьянин", Game.BUILD),
                new Label("На каждом участке помещается один дом."));
    }

    /** Растягивает кнопку приказа на ширину правой панели. */
    private Button command(String text, int order) {
        Button b = button(text, () -> act(order));
        b.getStyleClass().add("action");
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }

    /** Выполняет ход или показывает причину отказа без смены дня. */
    private void act(int order) {
        try {
            game.play(order);
            refresh("Вы — " + Game.label(order) + ". Соперник — "
                    + Game.label(game.now().theirs()) + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            error(ex.getMessage());
        }
    }

    /** Синхронизирует поле, таблицу, графики и строку результата. */
    private void refresh(String info) {
        title.setText("Рисовые поля   /   День " + game.day());
        IntStream.range(0, cells.length).forEach(this::paint);
        for (int i = 0; i < 6; i++) {
            values[i].setText("" + game.now().player().value(i));
            values[i + 6].setText("" + game.now().bot().value(i));
        }
        trends.update(game);
        message.setId("info");
        String result = game.outcome();
        String score = game.now().player().land() + ":" + game.now().bot().land();
        message.setText(result.isEmpty() ? info
                : result + "! Счёт " + score + " (вы — соперник). " + info);
        LOG.info("День {}. {}", game.day(), message.getText());
    }

    /** Показывает владельца или стоимость свободного участка. */
    private void paint(int i) {
        int owner = game.owner(i);
        cells[i].setId(switch (owner) {
            case 1 -> "player";
            case 2 -> "bot";
            default -> "free";
        });
        cells[i].setText(switch (owner) {
            case 1 -> "Вы";
            case 2 -> "ИИ";
            default -> "" + Game.cost(i);
        });
    }

    /** Выбирает файл, сохраняя текущую игру при отмене или ошибке. */
    private void file(boolean saving) {
        try {
            FileChooser dialog = new FileChooser();
            dialog.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Партия", "*.rice"));
            if (saving) dialog.setInitialFileName("game.rice");
            File file = saving ? dialog.showSaveDialog(window) : dialog.showOpenDialog(window);
            if (file == null) return;
            if (saving) Save.write(game, file.toPath());
            else game = Save.read(file.toPath());
            refresh(saving ? "Партия сохранена." : "Партия загружена.");
        } catch (IOException | RuntimeException ex) {
            LOG.warn("Ошибка работы с файлом", ex);
            error("Не удалось " + (saving ? "сохранить" : "открыть")
                    + " файл. Проверьте содержимое и права доступа.");
        }
    }

    /** Сообщает о проблеме в окне и в обоих журналах. */
    private void error(String reason) {
        message.setId("error");
        message.setText(reason + " День не изменился.");
        LOG.warn("День {}. {}", game.day(), reason);
    }
}
