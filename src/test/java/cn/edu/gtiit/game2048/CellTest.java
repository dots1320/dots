package cn.edu.gtiit.game2048;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Sample tests for {@link Cell}. Extend this class with your own tests (Phase 2).
 */
@DisplayName("Cell")
class CellTest {

    @Test
    @DisplayName("a cell with value 0 is empty and equals Cell.EMPTY")
    void cellWithValueZeroIsEmpty() {
        Cell cell = new Cell(0);
        assertTrue(cell.isEmpty());
        assertEquals(0, cell.getValue());
        assertEquals(Cell.EMPTY, cell);
    }

    @Test
    @DisplayName("a cell with value 2 is not empty")
    void cellWithValueTwoIsNotEmpty() {
        Cell cell = new Cell(2);
        assertFalse(cell.isEmpty());
        assertEquals(2, cell.getValue());
    }

    // TODO (Phase 2): add your own tests, at least one per public method of Cell.
}
