import ds.CustomSortedList;
import model.Record;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CustomSortedListUnitTest {
    private final CustomSortedList list = new CustomSortedList();
    private final Record first = new Record(1, "A", 10);

    @Test
    void U01_firstInsert() {
        assertTrue(list.insert(first));
        assertEquals(1, list.size());
        assertSame(first, list.get(0));
    }

    @Test
    void U02_middleInsert() {
        list.insert(new Record(3, "C", 30));
        list.insert(first);
        list.insert(new Record(2, "B", 20));
        assertEquals(1, list.get(0).getId());
        assertEquals(2, list.get(1).getId());
        assertEquals(3, list.get(2).getId());
    }

    @Test
    void U03_duplicateId() {
        list.insert(first);
        assertFalse(list.insert(new Record(1, "B", 99)));
        assertEquals(1, list.size());
        assertSame(first, list.get(0));
    }

    @Test
    void U04_nullRecord() {
        assertFalse(list.insert(null));
        assertEquals(0, list.size());
    }

    @Test
    void U05_indexLimits() {
        list.insert(first);
        assertNull(list.get(-1));
        assertSame(first, list.get(0));
        assertNull(list.get(1));
    }

    @Test
    void U06_copyIsSeparate() {
        list.insert(first);
        list.getAll().clear();
        assertEquals(1, list.size());
        assertSame(first, list.get(0));
    }
}
