# Рисовые поля (Java 17 + JavaFX)

Пошаговая экономическая игра. Побеждает тот, кто первым займет 13 из 25 участков.

## Требования

- JDK 17
- Windows x64, macOS (Intel или Apple Silicon) или Linux x86-64 с GTK 3

## Автор и цель

- Грознова София Дмитриевна
- Учебный процесс 2026 года
- Преподаватель Цветков А.Ю.

## Порядок игры

За ход можно занять свободный участок, набрать воду, полить рис или построить дом. Первый дом ежедневно даёт одного крестьянина бесплатно, а каждый дополнительный — ещё одного за единицу риса.

Кнопки **Сохранить** и **Открыть** работают с файлами `.rice`. На вкладке **Графики** видна история ресурсов и участков.

## Сборка

| Задача | Windows PowerShell | macOS и Linux |
| --- | --- | --- |
| Сборка и тесты | `.\gradlew.bat clean build` | `sh gradlew clean build` |
| JavaDoc | `.\gradlew.bat javadoc` | `sh gradlew javadoc` |

Новый JAR находится в `build/game/Rice.jar`. Готовая документация лежит в [docs/javadoc](docs/javadoc).

## Запуск

Выполняйте команды из папки с `Rice.jar`.

| Система | Игра | Демо без окна |
| --- | --- | --- |
| Windows PowerShell | `.\start.bat` | `.\start.bat --demo` |
| macOS | `sh start-mac.sh` | `sh start-mac.sh --demo` |
| Linux | `sh start.sh` | `sh start.sh --demo` |

[Пример вывода демо](examples/demo.log)
