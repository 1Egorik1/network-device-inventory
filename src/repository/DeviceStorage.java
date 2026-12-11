package repository;

import java.io.IOException;
import java.util.List;

public interface DeviceStorage<T> {
    List<T> load() throws IOException;

    void save(List<T> items) throws IOException;
}
