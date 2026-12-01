package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.decorator.ValidationDataServiceDecorator;
import dataservice.event.DataEvent;
import dataservice.event.DataOperation;
import dataservice.event.ObservableDataServiceDecorator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataServiceChainIntegrationTest {

    private final InMemoryDataService storage = new InMemoryDataService();
    private final List<String> logs = new ArrayList<>();
    private final List<String> metrics = new ArrayList<>();
    private final List<DataEvent> events = new ArrayList<>();
    private final AtomicLong clock = new AtomicLong();

    private DataService service;

    @BeforeEach
    void buildChain() {
        DataService cached = new CachingDataServiceDecorator(
                storage, CachePolicies.presentResultsOnly());
        ObservableDataServiceDecorator observable =
                new ObservableDataServiceDecorator(cached);
        observable.addListener(events::add);

        service = new ValidationDataServiceDecorator(
                new LoggingDataServiceDecorator(
                        new MetricsDataServiceDecorator(
                                observable,
                                clock::getAndIncrement,
                                (operation, elapsed) -> metrics.add(operation)),
                        logs::add));
    }

    @Test
    void validSaveProducesOneLogOneMetricAndOneEvent() {
        service.saveData("k", "v");

        assertEquals(List.of("save key=k"), logs);
        assertEquals(List.of("save"), metrics);
        assertEquals(List.of(new DataEvent(DataOperation.SAVED, "k", Optional.of("v"))), events);
    }

    @Test
    void invalidCallRejectedBeforeDelegationAndProducesNothing() {
        assertThrows(IllegalArgumentException.class, () -> service.saveData("   ", "v"));

        assertTrue(logs.isEmpty());
        assertTrue(metrics.isEmpty());
        assertTrue(events.isEmpty());
        assertEquals(Optional.empty(), storage.findDataByKey("k"));
    }

    @Test
    void successfulDeleteInvalidatesCacheAndPublishesEvent() {
        service.saveData("k", "v");
        logs.clear();
        metrics.clear();
        events.clear();

        assertTrue(service.deleteData("k"));

        assertEquals(1, events.size());
        assertEquals(DataOperation.DELETED, events.get(0).operation());
        assertEquals(Optional.empty(), events.get(0).value());
        assertEquals(List.of("delete"), metrics);

        assertEquals(Optional.empty(), service.findDataByKey("k"));
    }
}