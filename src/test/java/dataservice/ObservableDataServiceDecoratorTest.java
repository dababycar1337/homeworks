package dataservice;

import dataservice.event.DataEvent;
import dataservice.event.DataOperation;
import dataservice.event.ObservableDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObservableDataServiceDecoratorTest {

    private final StubDataService delegate = new StubDataService();
    private final ObservableDataServiceDecorator observable =
            new ObservableDataServiceDecorator(delegate);

    @Test
    void subscriptionRejectsDuplicateAndSupportsUnsubscribe() {
        var listener = (dataservice.event.DataServiceListener) event -> { };

        assertTrue(observable.addListener(listener));
        assertFalse(observable.addListener(listener));
        assertTrue(observable.removeListener(listener));
        assertFalse(observable.removeListener(listener));
    }

    @Test
    void nullListenerRejected() {
        assertThrows(NullPointerException.class, () -> observable.addListener(null));
        assertThrows(NullPointerException.class, () -> observable.removeListener(null));
    }

    @Test
    void savePublishesSavedEventWithValue() {
        List<DataEvent> events = new ArrayList<>();
        observable.addListener(events::add);

        observable.saveData("k", "v");

        assertEquals(List.of(new DataEvent(DataOperation.SAVED, "k", Optional.of("v"))), events);
    }

    @Test
    void successfulDeletePublishesDeletedEventWithEmptyValue() {
        List<DataEvent> events = new ArrayList<>();
        observable.addListener(events::add);
        delegate.directPut("k", "v");

        observable.deleteData("k");

        assertEquals(List.of(new DataEvent(DataOperation.DELETED, "k", Optional.empty())), events);
    }

    @Test
    void unsuccessfulDeletePublishesNoEvent() {
        List<DataEvent> events = new ArrayList<>();
        observable.addListener(events::add);

        assertFalse(observable.deleteData("missing"));

        assertTrue(events.isEmpty());
    }

    @Test
    void findPublishesNoEvent() {
        List<DataEvent> events = new ArrayList<>();
        observable.addListener(events::add);

        observable.findDataByKey("k");

        assertTrue(events.isEmpty());
    }

    @Test
    void noEventWhenDelegateThrows() {
        List<DataEvent> events = new ArrayList<>();
        observable.addListener(events::add);
        delegate.failOnSave = new IllegalStateException("boom");

        assertThrows(IllegalStateException.class, () -> observable.saveData("k", "v"));

        assertTrue(events.isEmpty());
    }

    @Test
    void listenersAreNotifiedInRegistrationOrder() {
        List<String> order = new ArrayList<>();
        observable.addListener(event -> order.add("first"));
        observable.addListener(event -> order.add("second"));

        observable.saveData("k", "v");

        assertEquals(List.of("first", "second"), order);
    }

    @Test
    void subscriptionChangeInsideCallbackAffectsOnlyNextEvent() {
        List<String> order = new ArrayList<>();
        var second = (dataservice.event.DataServiceListener) event -> order.add("second");
        observable.addListener(event -> {
            order.add("first");
            observable.removeListener(second);
        });
        observable.addListener(second);

        observable.saveData("k", "v");
        observable.saveData("k2", "v2");

        assertEquals(List.of("first", "second", "first"), order);
    }
}