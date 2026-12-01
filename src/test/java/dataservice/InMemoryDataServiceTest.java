package dataservice;

import dataservice.api.DataService;
import dataservice.core.InMemoryDataService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryDataServiceTest {

    private final DataService service = new InMemoryDataService();

    @Test
    void savedValueCanBeFound() {
        service.saveData("k", "v");
        assertEquals(Optional.of("v"), service.findDataByKey("k"));
    }

    @Test
    void saveReplacesExistingValue() {
        service.saveData("k", "v1");
        service.saveData("k", "v2");
        assertEquals(Optional.of("v2"), service.findDataByKey("k"));
    }

    @Test
    void missingKeyReturnsEmptyOptional() {
        assertEquals(Optional.empty(), service.findDataByKey("missing"));
    }

    @Test
    void deleteExistingValueReturnsTrueAndRemovesIt() {
        service.saveData("k", "v");
        assertTrue(service.deleteData("k"));
        assertEquals(Optional.empty(), service.findDataByKey("k"));
    }

    @Test
    void deleteMissingKeyReturnsFalse() {
        assertFalse(service.deleteData("missing"));
    }

    @Test
    void blankValueIsStoredBecauseBusinessValidationBelongsToDecorator() {
        service.saveData("k", "");
        assertEquals(Optional.of(""), service.findDataByKey("k"));
    }

    @Test
    void nullKeyRejectedOnFind() {
        assertThrows(NullPointerException.class, () -> service.findDataByKey(null));
    }

    @Test
    void nullKeyRejectedOnSave() {
        assertThrows(NullPointerException.class, () -> service.saveData(null, "v"));
    }

    @Test
    void nullValueRejectedOnSave() {
        assertThrows(NullPointerException.class, () -> service.saveData("k", null));
    }

    @Test
    void nullKeyRejectedOnDelete() {
        assertThrows(NullPointerException.class, () -> service.deleteData(null));
    }

    @Test
    void instancesDoNotShareStorage() {
        DataService other = new InMemoryDataService();
        service.saveData("k", "v");
        assertEquals(Optional.empty(), other.findDataByKey("k"));
    }
}