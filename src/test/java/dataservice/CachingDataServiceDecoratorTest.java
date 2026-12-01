package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CachingDataServiceDecoratorTest {

    private final StubDataService delegate = new StubDataService();

    @Test
    void secondFindOfSameKeyUsesCache() {
        delegate.directPut("k", "v");
        DataService caching = new CachingDataServiceDecorator(
                delegate, CachePolicies.presentResultsOnly());

        assertEquals(Optional.of("v"), caching.findDataByKey("k"));
        assertEquals(Optional.of("v"), caching.findDataByKey("k"));

        assertEquals(1, delegate.findCalls);
    }

    @Test
    void presentResultsOnlyDoesNotCacheEmptyResult() {
        DataService caching = new CachingDataServiceDecorator(
                delegate, CachePolicies.presentResultsOnly());

        assertEquals(Optional.empty(), caching.findDataByKey("missing"));
        assertEquals(Optional.empty(), caching.findDataByKey("missing"));

        assertEquals(2, delegate.findCalls);
    }

    @Test
    void allResultsPerformsNegativeCaching() {
        DataService caching = new CachingDataServiceDecorator(
                delegate, CachePolicies.allResults());

        assertEquals(Optional.empty(), caching.findDataByKey("missing"));
        assertEquals(Optional.empty(), caching.findDataByKey("missing"));

        assertEquals(1, delegate.findCalls);
    }

    @Test
    void saveUpdatesCachedValue() {
        delegate.directPut("k", "old");
        DataService caching = new CachingDataServiceDecorator(
                delegate, CachePolicies.presentResultsOnly());

        caching.findDataByKey("k");
        caching.saveData("k", "new");

        assertEquals(Optional.of("new"), caching.findDataByKey("k"));
        assertEquals(1, delegate.findCalls);
    }

    @Test
    void deleteInvalidatesCache() {
        DataService caching = new CachingDataServiceDecorator(
                delegate, CachePolicies.presentResultsOnly());

        caching.saveData("k", "v");
        caching.deleteData("k");

        assertEquals(Optional.empty(), caching.findDataByKey("k"));
        assertEquals(1, delegate.findCalls);
    }

    @Test
    void failedSaveKeepsPreviousCacheContent() {
        DataService caching = new CachingDataServiceDecorator(
                delegate, CachePolicies.presentResultsOnly());
        caching.saveData("k", "v");

        delegate.failOnSave = new IllegalStateException("boom");
        assertThrows(IllegalStateException.class, () -> caching.saveData("k", "x"));

        assertEquals(Optional.of("v"), caching.findDataByKey("k"));
        assertEquals(0, delegate.findCalls);
    }

    @Test
    void failedDeleteKeepsPreviousCacheContent() {
        DataService caching = new CachingDataServiceDecorator(
                delegate, CachePolicies.presentResultsOnly());
        caching.saveData("k", "v");

        delegate.failOnDelete = new IllegalStateException("boom");
        assertThrows(IllegalStateException.class, () -> caching.deleteData("k"));

        assertEquals(Optional.of("v"), caching.findDataByKey("k"));
        assertEquals(0, delegate.findCalls);
    }

    @Test
    void nullOptionalFromDelegateIsRejected() {
        delegate.returnNullOptionalOnFind = true;
        DataService caching = new CachingDataServiceDecorator(
                delegate, CachePolicies.presentResultsOnly());

        assertThrows(NullPointerException.class, () -> caching.findDataByKey("k"));
    }
}