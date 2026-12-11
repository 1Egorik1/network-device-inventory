package ui;

import model.Device;
import repository.CsvDeviceStorage;
import repository.DeviceRepository;
import repository.DeviceStorage;
import repository.DuplicateDeviceException;
import repository.InMemoryDeviceRepository;
import service.InventoryService;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        DeviceRepository repository = new InMemoryDeviceRepository();
        DeviceStorage<Device> storage = new CsvDeviceStorage(Path.of("devices.csv"));
        InventoryService service = new InventoryService(repository, storage);

        try {
            service.load();
        } catch (IOException | DuplicateDeviceException e) {
            System.err.println("Cannot load devices.csv: " + e.getMessage());
            return;
        }

        try (Scanner input = new Scanner(System.in)) {
            ConsoleMenu menu = new ConsoleMenu(service, input);
            menu.run();
        } catch (IOException e) {
            System.err.println("Could not save the change to devices.csv: " + e.getMessage());
        }
    }
}
