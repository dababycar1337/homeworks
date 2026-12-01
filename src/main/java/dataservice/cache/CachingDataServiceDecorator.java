package dataservice.cache;

import dataservice.api.DataService;
import dataservice.decorator.DataServiceDecorator;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class CachingDataServiceDecorator extends DataServiceDecorator {

    private final Map<String, Optional<String>> cache = new HashMap<>();
    private final CachePolicy cachePolicy;

    public CachingDataServiceDecorator(DataService delegate, CachePolicy cachePolicy) {
        super(delegate);
        this.cachePolicy = Objects.requireNonNull(cachePolicy, "cachePolicy must not be null");
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        Objects.requireNonNull(key, "key must not be null");

        Optional<String> cached = cache.get(key);
        if (cached != null) {
            return cached;
        }

        Optional<String> result = Objects.requireNonNull(
                delegate.findDataByKey(key),
                "delegate must not return null instead of Optional");

        if (cachePolicy.shouldCache(key, result)) {
            cache.put(key, result);
        }
        return result;
    }

    @Override
    public void saveData(String key, String data) {
        delegate.saveData(key, data);
        cache.put(key, Optional.of(data));
    }

    @Override
    public boolean deleteData(String key) {
        boolean deleted = delegate.deleteData(key);
        cache.remove(key);
        return deleted;
    }
}