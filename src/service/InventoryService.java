package service;

import model.Device;
import model.NetworkAddress;
import repository.DeviceRepository;
import repository.DuplicateDeviceException;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class InventoryService {
    private final DeviceRepository repository;

    public InventoryService(DeviceRepository repository) {
        this.repository = repository;
    }

    public void register(Device device) throws DuplicateDeviceException {
        repository.add(device);
    }

    public void setVulnerable(String ip, boolean vulnerable) {
        String address = NetworkAddress.validateIp(ip);
        Device device = repository.findByIp(address)
                .orElseThrow(() -> new IllegalArgumentException("Device not found: " + address));
        device.setVulnerable(vulnerable);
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
