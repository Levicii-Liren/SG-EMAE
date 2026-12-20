import ds.CustomSortedList;
import service.ProcessingService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ProcessingIntegrationTest {
    private final CustomSortedList list = new CustomSortedList();
    private final ProcessingService service = new ProcessingService(list);

    @Test
    void I01_minimumId() {
        assertTrue(service.processAndStore(1, "A", 10));
        assertEquals(1, list.get(0).getId());
    }

    @Test
    void I02_zeroId() {
        assertFalse(service.processAndStore(0, "A", 10));
        assertEquals(0, list.size());
    }

    @Test
    void I03_nullName() {
        assertFalse(service.processAndStore(2, null, 10));
        assertEquals(0, list.size());
    }

    @Test
    void I04_blankName() {
        assertFalse(service.processAndStore(2, "   ", 10));
        assertEquals(0, list.size());
    }

    @Test
    void I05_duplicateTotal() {
        service.processAndStore(2, "A", 10);
        assertFalse(service.processAndStore(2, "B", 99));
        assertEquals(10, service.calculateTotalValue(), 0.001);
    }

    @Test
    void I06_sumDecimals() {
        service.processAndStore(2, "B", 2.25);
        service.processAndStore(1, "A", 4.50);
        assertEquals(6.75, service.calculateTotalValue(), 0.001);
    }
}
