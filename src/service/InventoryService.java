package service;

import model.Device;
import model.NetworkAddress;
import repository.DeviceRepository;
import repository.DuplicateDeviceException;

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
}
