<div align="center">

# Random Events

**A dynamic event system for Minecraft 1.21.1 · NeoForge**

События, которые превращают обычное выживание в постоянно меняющееся испытание.

[Русский](#русский) · [English](#english) · [Команды](#команды) · [Установка](#установка)

</div>

---

## Русский

**Random Events** — мод для Minecraft Java Edition 1.21.1 на NeoForge, ориентированный в первую очередь на одиночное выживание. Он добавляет систему случайных игровых событий: от коротких эффектов и необычных условий мира до боевых столкновений, экспедиций и заданий с конкретными целями.

> **Текущая опубликованная версия исходников:** 150 событий. Дополнительный Epic Pack из 50 событий находится в отдельной ветке разработки и проходит проверку совместимости и сборки. До успешного CI и игрового тестирования эти 50 событий не считаются готовым релизом.

### Возможности

- **150 событий** с уникальными идентификаторами в текущей основной версии.
- **Гибкое расписание:** фиксированный или случайный интервал между событиями.
- **Управление событиями:** можно включать и отключать отдельные события.
- **Настройка вероятности:** индивидуальный вес каждого события; вес 0 исключает его из случайного выбора.
- **Сохранение состояния:** параметры планировщика и настройки хранятся в данных мира.
- **Очистка после событий:** временные сущности и эффекты обрабатываются при завершении.
- **Русский и английский языки.**
- **HUD:** отображение FPS и координат.

### Какие события встречаются

| Категория | Примеры |
|---|---|
| Изменение условий | ускорение, замедление, лунная гравитация, внезапная ночь |
| Выживание | ядовитый воздух, приступ голода, хрупкие кости |
| Бои и оборона | осада деревни, охота фантомов, защита голема |
| Исследование | затонувшая экспедиция, адский маршрут, поиск реликвий |
| Испытания | последовательности сигналов, контрольные точки, испытания на время |

### Установка

1. Установи **Minecraft Java Edition 1.21.1**.
2. Установи совместимую версию **NeoForge 21.1.x**.
3. Скачай JAR из раздела [Releases](../../releases), когда опубликован стабильный релиз.
4. Перемести файл мода в папку mods.
5. Запусти игру с профилем NeoForge.

Мод рассчитан прежде всего на одиночную игру. Перед установкой в основной мир сделай резервную копию сохранения. Не устанавливай тестовые сборки в важные миры.

### Команды

Все команды используют корень /rev.

| Команда | Назначение |
|---|---|
| /rev start | Запустить планировщик событий |
| /rev stop | Остановить планировщик и завершить активное событие |
| /rev pause | Переключить паузу |
| /rev skip | Завершить активное событие и попытаться запустить следующее |
| /rev trigger <id> | Запустить событие по ID |
| /rev list | Показать зарегистрированные события |
| /rev status | Показать состояние планировщика |
| /rev interval 30s | Установить фиксированный интервал |
| /rev interval random 30s 5m | Установить случайный интервал |
| /rev enable <id> | Разрешить событие |
| /rev disable <id> | Запретить событие |
| /rev weight <id> <number> | Изменить вес события |

Интервалы задаются в секундах (s), минутах (m) или часах (h). Допустимый диапазон — от 1 секунды до 10 часов. Команды настройки требуют уровень прав 2.

### Конфигурация

Общий конфигурационный файл NeoForge: config/random_events-common.toml.

- enabled — включение или отключение планировщика.
- hudEnabled — отображение HUD.
- intervalTicks — интервал по умолчанию в тиках.

### Сборка из исходников

Требуется **JDK 21**.

~~~bash
./gradlew build
~~~

Готовый JAR создаётся в build/libs/.

### Разработка и статус

Проект развивается на NeoForge 1.21.1 с Java 21 и Gradle. GitHub Actions используется для автоматической компиляции и проверки сборок.

- Основная ветка содержит базовый каталог из 150 событий.
- Ветка [Epic Pack](../../tree/feature/epic-events-200) предназначена для разработки расширения ещё на 50 событий.
- Публичный релиз расширения будет отмечен отдельно после успешной сборки и проверок.

Сообщения об ошибках и предложения по улучшению можно оставлять во вкладке [Issues](../../issues).

### Лицензия

Проект распространяется по лицензии [MIT](LICENSE).

---

## English

**Random Events** is a Minecraft Java Edition 1.21.1 mod for NeoForge, designed primarily for single-player survival. It introduces a configurable event scheduler that can change the conditions of a world, start combat encounters, launch exploration tasks, and challenge the player with timed objectives.

> **Currently published source baseline:** 150 events. An additional 50-event Epic Pack is being developed on a separate branch and is undergoing build and compatibility checks. Those extra events are not considered a stable release until CI and in-game validation are complete.

### Features

- **150 events** with unique IDs in the current main branch.
- **Flexible scheduling** with fixed or randomized intervals.
- **Per-event controls** to enable or disable individual events.
- **Weighted random selection** with configurable event weights; a weight of 0 excludes an event from random selection.
- **World-persistent settings** for the scheduler and event configuration.
- **Event cleanup** for temporary entities and effects.
- **Russian and English localization.**
- **HUD** with FPS and coordinates.

### Event variety

Events cover several gameplay styles:

- World and movement modifiers.
- Survival challenges and temporary status effects.
- Combat encounters and village defense.
- Exploration routes and collection objectives.
- Timed trials, checkpoints, and signal sequences.

### Installation

1. Install **Minecraft Java Edition 1.21.1**.
2. Install a compatible **NeoForge 21.1.x** version.
3. Download a stable JAR from [Releases](../../releases) when one is available.
4. Put the JAR into your Minecraft mods folder.
5. Launch the NeoForge profile.

The mod primarily targets single-player. Back up important worlds before installing or testing development builds.

### Commands

All commands use the /rev root. See the command table in the Russian section for the full list and descriptions.

### Building from source

Requires **JDK 21**:

~~~bash
./gradlew build
~~~

The resulting JAR is placed in build/libs/.

### Development status

The project uses NeoForge 1.21.1, Java 21, and Gradle. GitHub Actions is used for automated compilation and build checks.

- The main branch contains the baseline catalog of 150 events.
- The [Epic Pack branch](../../tree/feature/epic-events-200) contains work toward 50 additional events.
- The expanded release will be announced after successful CI and validation.

Bug reports and suggestions are welcome in [Issues](../../issues).

### License

Released under the [MIT License](LICENSE).
