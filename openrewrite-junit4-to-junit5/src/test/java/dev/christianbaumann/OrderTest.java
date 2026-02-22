package dev.christianbaumann;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class OrderTest {

    private Order order;

    @Before
    public void setUp() {
        order = new Order("Widget", 5, "2025-01-15");
    }

    @Test
    public void testGetItem() {
        Assert.assertEquals("Item should be Widget", "Widget", order.getItem());
    }

    @Test
    public void testGetQuantity() {
        Assert.assertEquals("Quantity should be 5", 5, order.getQuantity());
    }

    @Test
    public void testCalculateTotal() {
        Assert.assertEquals("Total should be 49.95",
                49.95, order.calculateTotal(9.99), 0.01);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBlankItemThrowsException() {
        new Order("", 1, "2025-01-15");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testZeroQuantityThrowsException() {
        new Order("Widget", 0, "2025-01-15");
    }

    @Test(expected = java.time.format.DateTimeParseException.class)
    public void testInvalidDateThrowsException() {
        new Order("Widget", 1, "not-a-date");
    }

    @After
    public void tearDown() {
        order = null;
    }
}
