package dataservice;

import dataservice.api.DataService;
import dataservice.decorator.MetricsDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.LongSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MetricsDataServiceDecoratorTest {

    private final StubDataService delegate = new StubDataService();
    private final Deque<Long> ticks = new ArrayDeque<>();
    private final LongSupplier nanoTime = ticks::removeFirst;
    private final List<String> recorded = new ArrayList<>();
    private final DataService metrics = new MetricsDataServiceDecorator(
            delegate, nanoTime, (operation, elapsed) -> recorded.add(operation + ":" + elapsed));

    @Test
    void metricRecordedForSuccessfulCall() {
        ticks.add(100L);
        ticks.add(250L);

        metrics.findDataByKey("k");

        assertEquals(List.of("find:150"), recorded);
    }

    @Test
    void metricRecordedForEachOperation() {
        ticks.add(0L);
        ticks.add(10L);
        metrics.saveData("k", "v");

        ticks.add(20L);
        ticks.add(25L);
        metrics.deleteData("k");

        assertEquals(List.of("save:10", "delete:5"), recorded);
    }

    @Test
    void metricRecordedAndExceptionPropagatedWhenDelegateThrows() {
        ticks.add(10L);
        ticks.add(40L);
        IllegalStateException boom = new IllegalStateException("boom");
        delegate.failOnSave = boom;

        IllegalStateException thrown =
                assertThrows(IllegalStateException.class, () -> metrics.saveData("k", "v"));

        assertSame(boom, thrown);
        assertEquals(List.of("save:30"), recorded);
    }
}