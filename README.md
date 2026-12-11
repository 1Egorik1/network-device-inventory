# C9 - Network Device Inventory
Консольное приложение на Java для учёта маршрутизаторов, коммутаторов, серверов и рабочих станций.
## Возможности

- Регистрация по имени, типу, IPv4 и MAC с проверкой формата и дубликатов.
- Просмотр реестра по имени и отдельного списка устройств с отметкой уязвимости. Отметку можно установить или снять по IPv4.
- Отчёт о количестве устройств каждого типа.
- Автосохранение в `devices.csv` и загрузка записей при следующем запуске.

## Запуск

Понадобится JDK 17 или новее. В IntelliJ IDEA откройте папку проекта и запустите `src/ui/Main.java`.
Для запуска из PowerShell выполните команды из корня проекта.

```powershell
javac -encoding UTF-8 -d out -sourcepath src src/ui/Main.java
java -cp out ui.Main
```

При первом запуске реестр пуст. После регистрации или изменения отметки программа сохраняет CSV в рабочей папке. Если файл повреждён, программа сообщит об ошибке загрузки и сохранит его содержимое.

## Пример работы

Пункт `1` регистрирует устройство, `2` ставит отметку, `5` показывает отмеченные устройства, `6` выводит отчёт. После выхода через `0` можно снова запустить программу и проверить записи через `4`. Ниже фрагмент вывода после перезапуска.

![Консоль C9 с примером отчёта и списка отмеченных устройств](docs/demo-console.png)

## Где смотреть критерии в коде

| Критерий | Реализация и проверка |
| --- | --- |
| UML | [Диаграмма классов PNG](docs/class-diagram.png) · [SVG](docs/class-diagram.svg) |
| Инкапсуляция | [Device](src/model/Device.java) хранит закрытые поля. [NetworkAddress](src/model/NetworkAddress.java) проверяет IPv4 и MAC. `findAll()` возвращает список, у которого нельзя менять состав. |
| Наследование и перегрузка | `Device → Computer → Server`. Два конструктора [Server](src/model/Server.java) передают параметры через `super(...)`. Вариант с `boolean` восстанавливает отметку из CSV. |
| Полиморфизм | `Device::getType` в `countByType()` вызывает реализацию конкретного типа для каждого элемента реестра. |
| Абстракция и Repository | `Device` и `Computer` — абстрактные классы. [InventoryService](src/service/InventoryService.java) работает через [DeviceRepository](src/repository/DeviceRepository.java) и [DeviceStorage](src/repository/DeviceStorage.java). |
| Исключения и валидация | `InvalidAddressException` и `DuplicateDeviceException`. [ConsoleMenu](src/ui/ConsoleMenu.java) показывает ошибки ввода и возвращает пользователя в меню. [Main](src/ui/Main.java) закрывает `Scanner` через try-with-resources. |
| Коллекции и generics | [InMemoryDeviceRepository](src/repository/InMemoryDeviceRepository.java) ищет по IP через `Map`, проверяет MAC через `Set`, возвращает `List<Device>`. Ввод-вывод описан интерфейсом `DeviceStorage<T>`, а вывод списков использует `printList<T>()`. |
| Comparable и Comparator | `Device.compareTo()` сортирует реестр по имени (пункт `4`). `Comparator` в `vulnerableDevices()` сортирует отмеченные устройства по типу и имени (пункт `5`). |
| Stream API и лямбды | В `InventoryService` три конвейера. `listDevices()` сортирует и преобразует записи, `vulnerableDevices()` фильтрует по отметке, `countByType()` группирует и подсчитывает. |
| Файлы | [CsvDeviceStorage](src/repository/CsvDeviceStorage.java) читает и записывает UTF-8 через `Path` и `Files`. Чтобы проверить сохранение, отметьте устройство и откройте пункт `5` после перезапуска. |
