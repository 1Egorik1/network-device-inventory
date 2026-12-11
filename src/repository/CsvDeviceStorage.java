package repository;

import model.Device;
import model.Router;
import model.Server;
import model.Switch;
import model.Workstation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class CsvDeviceStorage implements DeviceStorage<Device> {
    private static final String HEADER = "type,ip,mac,vulnerable,name";
    private final Path path;

    public CsvDeviceStorage(Path path) {
        this.path = path.toAbsolutePath();
    }

    @Override
    public List<Device> load() throws IOException {
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            return List.of();
        }
        if (lines.isEmpty() || !HEADER.equals(lines.get(0))) {
            throw new IOException("Invalid CSV header in " + path);
        }

        List<Device> devices = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            try {
                devices.add(parse(lines.get(i)));
            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid CSV row " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        return devices;
    }

    private Device parse(String line) {
        // Only the last column can contain commas.
        String[] fields = line.split(",", 5);
        if (fields.length != 5) {
            throw new IllegalArgumentException("Expected five fields");
        }
        String ip = fields[1];
        String mac = fields[2];
        boolean vulnerable = switch (fields[3]) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException("Expected true or false");
        };
        String name = fields[4];
        if (name.length() >= 2 && name.startsWith("\"") && name.endsWith("\"")) {
            name = name.substring(1, name.length() - 1);
            if (name.replace("\"\"", "").contains("\"")) {
                throw new IllegalArgumentException("Unescaped quote in device name");
            }
            name = name.replace("\"\"", "\"");
        } else if (name.contains("\"") || name.contains(",")) {
            throw new IllegalArgumentException("Invalid CSV device name");
        }

        return switch (fields[0]) {
            case "Router" -> new Router(name, ip, mac, vulnerable);
            case "Switch" -> new Switch(name, ip, mac, vulnerable);
            case "Server" -> new Server(name, ip, mac, vulnerable);
            case "Workstation" -> new Workstation(name, ip, mac, vulnerable);
            default -> throw new IllegalArgumentException("Unknown device type");
        };
    }

    @Override
    public void save(List<Device> items) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Device device : items) {
            lines.add(format(device));
        }

        // Replace the previous inventory only after the entire file has been written.
        Path temp = Files.createTempFile(path.getParent(), "devices-", ".tmp");
        try {
            Files.write(temp, lines, StandardCharsets.UTF_8);
            Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private String format(Device device) {
        String name = device.getName().replace("\"", "\"\"");
        return String.join(",", device.getType(), device.getAddress().getIp(),
                device.getAddress().getMac(), Boolean.toString(device.isVulnerable()), "\"" + name + "\"");
    }
}
