package repository;

import model.Device;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class InMemoryDeviceRepository implements DeviceRepository {
    private final Map<String, Device> byIp = new LinkedHashMap<>();
    private final Set<String> macAddresses = new HashSet<>();

    @Override
    public void add(Device device) throws DuplicateDeviceException {
        String ip = device.getAddress().getIp();
        String mac = device.getAddress().getMac();

        if (byIp.containsKey(ip)) {
            throw new DuplicateDeviceException("IP address is already registered: " + ip);
        }
        if (macAddresses.contains(mac)) {
            throw new DuplicateDeviceException("MAC address is already registered: " + mac);
        }

        byIp.put(ip, device);
        macAddresses.add(mac);
    }

    @Override
    public Optional<Device> findByIp(String ip) {
        if (ip == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(byIp.get(ip.strip()));
    }

    @Override
    public List<Device> findAll() {
        return List.copyOf(byIp.values());
    }
}
