package dataservice;

import dataservice.api.DataService;
import dataservice.decorator.ValidationDataServiceDecorator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationDataServiceDecoratorTest {

    private final StubDataService delegate = new StubDataService();
    private final DataService service = new ValidationDataServiceDecorator(delegate);

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t\n"})
    void blankKeyRejectedOnFindAndDelegateIsNotCalled(String key) {
        assertThrows(IllegalArgumentException.class, () -> service.findDataByKey(key));
        assertEquals(0, delegate.findCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void blankKeyRejectedOnSaveAndDelegateIsNotCalled(String key) {
        assertThrows(IllegalArgumentException.class, () -> service.saveData(key, "value"));
        assertEquals(0, delegate.saveCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void blankKeyRejectedOnDeleteAndDelegateIsNotCalled(String key) {
        assertThrows(IllegalArgumentException.class, () -> service.deleteData(key));
        assertEquals(0, delegate.deleteCalls);
    }

    @Test
    void nullKeyRejectedOnFind() {
        assertThrows(NullPointerException.class, () -> service.findDataByKey(null));
        assertEquals(0, delegate.findCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void blankValueRejectedOnSave(String value) {
        assertThrows(IllegalArgumentException.class, () -> service.saveData("key", value));
        assertEquals(0, delegate.saveCalls);
    }

    @Test
    void nullValueRejectedOnSave() {
        assertThrows(NullPointerException.class, () -> service.saveData("key", null));
        assertEquals(0, delegate.saveCalls);
    }

    @Test
    void valueOfExactly1000CharactersIsAccepted() {
        String value = "a".repeat(1000);
        service.saveData("key", value);
        assertEquals(1, delegate.saveCalls);
        assertEquals(value, delegate.directGet("key"));
    }

    @Test
    void valueOf1001CharactersIsRejected() {
        String value = "a".repeat(1001);
        assertThrows(IllegalArgumentException.class, () -> service.saveData("key", value));
        assertEquals(0, delegate.saveCalls);
    }

    @Test
    void validDeleteIsDelegated() {
        delegate.directPut("key", "value");
        assertEquals(true, service.deleteData("key"));
        assertEquals(1, delegate.deleteCalls);
    }
}