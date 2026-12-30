package flow;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AllocationTest {
    @Test void matchesBrowserVector() {
        assertEquals(8668, Allocation.bucket("shop", "dev", "checkout", "v1", "उदय"));
    }

    @Test void rejectsMissingSubject() {
        assertThrows(IllegalArgumentException.class,
            () -> Allocation.bucket("shop", "dev", "checkout", "v1", " "));
    }
}
