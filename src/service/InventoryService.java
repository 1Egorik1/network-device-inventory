package service;

import model.Device;
import model.NetworkAddress;
import repository.DeviceRepository;
import repository.DeviceStorage;
import repository.DuplicateDeviceException;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class InventoryService {
    private final DeviceRepository repository;
    private final DeviceStorage<Device> storage;

    public InventoryService(DeviceRepository repository, DeviceStorage<Device> storage) {
        this.repository = repository;
        this.storage = storage;
    }

    public void load() throws IOException, DuplicateDeviceException {
        for (Device device : storage.load()) {
            repository.add(device);
        }
    }

    private void save() throws IOException {
        storage.save(repository.findAll());
    }

    public void register(Device device) throws DuplicateDeviceException, IOException {
        repository.add(device);
        save();
    }

    public void setVulnerable(String ip, boolean vulnerable) throws IOException {
        String address = NetworkAddress.validateIp(ip);
        Device device = repository.findByIp(address)
                .orElseThrow(() -> new IllegalArgumentException("Device not found: " + address));
        device.setVulnerable(vulnerable);
        save();
    }

    public List<String> listDevices() {
        return repository.findAll().stream()
                .sorted()
                .map(Device::toString)
                .toList();
    }

    public List<Device> vulnerableDevices() {
        Comparator<Device> byTypeAndName = Comparator.comparing(Device::getType)
                .thenComparing(Device::getName, String.CASE_INSENSITIVE_ORDER);

        return repository.findAll().stream()
                .filter(Device::isVulnerable)
                .sorted(byTypeAndName)
                .toList();
    }

    public Map<String, Long> countByType() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(Device::getType, TreeMap::new, Collectors.counting()));
    }
}
