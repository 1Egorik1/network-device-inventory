package repository;

import model.Device;

import java.util.List;
import java.util.Optional;

public interface DeviceRepository {
    void add(Device device) throws DuplicateDeviceException;

    Optional<Device> findByIp(String ip);

    List<Device> findAll();
}
