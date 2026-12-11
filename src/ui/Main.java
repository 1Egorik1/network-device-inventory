package ui;

import repository.DeviceRepository;
import repository.InMemoryDeviceRepository;
import service.InventoryService;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        DeviceRepository repository = new InMemoryDeviceRepository();
        InventoryService service = new InventoryService(repository);

        try (Scanner input = new Scanner(System.in)) {
            ConsoleMenu menu = new ConsoleMenu(service, input);
            menu.run();
        }
    }
}
