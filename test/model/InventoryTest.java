package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class InventoryTest {

    @Test
    void addAndRemoveStock() {
        Inventory inv = new Inventory();
        assertTrue(inv.addStock("P1", 10));
        assertTrue(inv.removeStock("P1", 4));
        assertEquals(6, inv.getQuantity("P1"));
    }

    @Test
    void rejectsInvalidQuantitiesAndOverdraw() {
        Inventory inv = new Inventory();
        assertFalse(inv.addStock("P1", 0));
        assertFalse(inv.addStock("P1", -5));
        inv.addStock("P1", 3);
        assertFalse(inv.removeStock("P1", 5));       // not enough stock
        assertEquals(3, inv.getQuantity("P1"));      // unchanged, never negative
    }

    @Test
    void removingAllStockClearsTheProduct() {
        Inventory inv = new Inventory();
        inv.addStock("P1", 5);
        inv.removeStock("P1", 5);
        assertEquals(0, inv.getQuantity("P1"));
        assertFalse(inv.hasProduct("P1"));
        assertFalse(inv.getProductIds().contains("P1"));
    }

    @Test
    void belowThresholdIsLowestFirstAndUpdatesAfterDelivery() {
        Inventory inv = new Inventory();
        inv.addStock("A", 3);
        inv.addStock("B", 5);
        inv.addStock("C", 12);
        inv.addStock("D", 40);
        assertEquals(List.of("A", "B", "C"), inv.getProductsBelow(15));

        inv.addStock("A", 50);                       // delivery arrives
        assertEquals(List.of("B", "C"), inv.getProductsBelow(15));
    }
}