package dataservice;

import dataservice.api.DataService;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

final class StubDataService implements DataService {

    private final Map<String, String> storage = new HashMap<>();

    int findCalls;
    int saveCalls;
    int deleteCalls;

    RuntimeException failOnFind;
    RuntimeException failOnSave;
    RuntimeException failOnDelete;
    boolean returnNullOptionalOnFind;

    @Override
    public Optional<String> findDataByKey(String key) {
        findCalls++;
        if (failOnFind != null) {
            throw failOnFind;
        }
        if (returnNullOptionalOnFind) {
            return null;
        }
        return Optional.ofNullable(storage.get(key));
    }

    @Override
    public void saveData(String key, String data) {
        saveCalls++;
        if (failOnSave != null) {
            throw failOnSave;
        }
        storage.put(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        deleteCalls++;
        if (failOnDelete != null) {
            throw failOnDelete;
        }
        return storage.remove(key) != null;
    }

    void directPut(String key, String data) {
        storage.put(key, data);
    }

    String directGet(String key) {
        return storage.get(key);
    }
}