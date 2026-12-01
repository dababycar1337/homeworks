package dataservice;

import dataservice.decorator.ValidationDataServiceDecorator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DataServiceDecoratorTest {

    @Test
    void decoratorConstructorRejectsNullDelegate() {
        assertThrows(NullPointerException.class,
                () -> new ValidationDataServiceDecorator(null));
    }
}