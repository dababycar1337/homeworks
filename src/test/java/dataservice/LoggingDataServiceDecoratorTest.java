package dataservice;

import dataservice.api.DataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoggingDataServiceDecoratorTest {

    private final StubDataService delegate = new StubDataService();
    private final List<String> messages = new ArrayList<>();
    private final DataService logging =
            new LoggingDataServiceDecorator(delegate, messages::add);

    @Test
    void exactMessagesForAllThreeOperations() {
        delegate.directPut("k", "v");

        logging.findDataByKey("k");
        logging.findDataByKey("missing");
        logging.saveData("s", "d");
        delegate.directPut("d", "x");
        logging.deleteData("d");
        logging.deleteData("absent");

        assertEquals(List.of(
                "find key=k found=true",
                "find key=missing found=false",
                "save key=s",
                "delete key=d deleted=true",
                "delete key=absent deleted=false"
        ), messages);
    }

    @Test
    void noMessageWhenDelegateThrows() {
        delegate.failOnFind = new IllegalStateException("boom");

        assertThrows(IllegalStateException.class, () -> logging.findDataByKey("k"));
        assertTrue(messages.isEmpty());
    }
}