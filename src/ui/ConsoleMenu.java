package ui;

import model.Device;
import model.Router;
import model.Server;
import model.Switch;
import model.Workstation;
import repository.DuplicateDeviceException;
import service.InventoryService;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ConsoleMenu {
    private final InventoryService service;
    private final Scanner input;

    public ConsoleMenu(InventoryService service, Scanner input) {
        this.service = service;
        this.input = input;
    }

    public void run() throws IOException {
        System.out.println("C9 - Network Device Inventory");
        while (true) {
            System.out.println();
            System.out.println("1. Register device");
            System.out.println("2. Mark device as vulnerable");
            System.out.println("3. Clear vulnerability flag");
            System.out.println("4. Show all devices");
            System.out.println("5. Show vulnerable devices");
            System.out.println("6. Show device counts by type");
            System.out.println("0. Exit");

            try {
                switch (readLine("Choice: ")) {
                    case "1" -> registerDevice();
                    case "2" -> updateFlag(true);
                    case "3" -> updateFlag(false);
                    case "4" -> printList(service.listDevices(), "No devices registered.");
                    case "5" -> printList(service.vulnerableDevices(), "No devices marked as vulnerable.");
                    case "6" -> showTypeReport();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Choose a number from 0 to 6.");
                }
            } catch (IllegalArgumentException | DuplicateDeviceException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (NoSuchElementException e) {
                System.out.println("Input closed.");
                return;
            }
        }
    }

    private void registerDevice() throws DuplicateDeviceException, IOException {
        System.out.println("1. Router   2. Switch   3. Server   4. Workstation");
        String type = readLine("Device type: ");
        if (!type.matches("[1-4]")) {
            throw new IllegalArgumentException("Choose a device type from 1 to 4.");
        }

        String name = readLine("Name: ");
        String ip = readLine("IPv4: ");
        String mac = readLine("MAC: ");
        Device device = switch (type) {
            case "1" -> new Router(name, ip, mac);
            case "2" -> new Switch(name, ip, mac);
            case "3" -> new Server(name, ip, mac);
            default -> new Workstation(name, ip, mac);
        };
        service.register(device);
        System.out.println("Registered: " + device);
    }

    private void updateFlag(boolean vulnerable) throws IOException {
        String ip = readLine("IPv4: ");
        service.setVulnerable(ip, vulnerable);
        System.out.println("Vulnerability flag for " + ip + ": " + (vulnerable ? "yes" : "no"));
    }

    private void showTypeReport() {
        Map<String, Long> counts = service.countByType();
        if (counts.isEmpty()) {
            System.out.println("No devices registered.");
            return;
        }
        System.out.println("Devices by type:");
        counts.forEach((type, count) -> System.out.println(type + ": " + count));
    }

    private <T> void printList(List<T> items, String emptyMessage) {
        if (items.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        for (T item : items) {
            System.out.println(item);
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return input.nextLine().strip();
    }
}
