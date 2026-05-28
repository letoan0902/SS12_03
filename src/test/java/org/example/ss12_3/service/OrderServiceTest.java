package org.example.ss12_3.service;

import org.example.ss12_3.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService();
    }

    @Test
    void getAllOrders_ReturnNonEmptyList() {
        orderService.addOrder(new Order(null, "Nguyen Van A", "Laptop", 1, 1500.0));
        orderService.addOrder(new Order(null, "Tran Van B", "Phone", 2, 2000.0));

        List<Order> orders = orderService.getAllOrders();

        assertFalse(orders.isEmpty());
        assertEquals(2, orders.size());
    }

    @Test
    void getOrderById_Found() {
        Order added = orderService.addOrder(new Order(null, "Nguyen Van A", "Laptop", 1, 1500.0));

        Order found = orderService.getOrderById(added.getId());

        assertNotNull(found);
        assertEquals("Nguyen Van A", found.getCustomerName());
        assertEquals("Laptop", found.getProduct());
    }

    @Test
    void getOrderById_NotFound_ThrowException() {
        assertThrows(RuntimeException.class, () -> orderService.getOrderById(999L));
    }

    @Test
    void addOrder_Success() {
        Order order = new Order(null, "Nguyen Van A", "Laptop", 1, 1500.0);

        Order added = orderService.addOrder(order);

        assertNotNull(added.getId());
        assertEquals("Nguyen Van A", added.getCustomerName());
        assertEquals("Laptop", added.getProduct());
        assertEquals(1, added.getQuantity());
        assertEquals(1500.0, added.getTotalAmount());
    }

    @Test
    void updateOrder_Success() {
        Order added = orderService.addOrder(new Order(null, "Nguyen Van A", "Laptop", 1, 1500.0));

        Order updateDetails = new Order(null, "Tran Van B", "Phone", 3, 3000.0);
        Order updated = orderService.updateOrder(added.getId(), updateDetails);

        assertEquals("Tran Van B", updated.getCustomerName());
        assertEquals("Phone", updated.getProduct());
        assertEquals(3, updated.getQuantity());
        assertEquals(3000.0, updated.getTotalAmount());
    }

    @Test
    void deleteOrder_RemovesElement() {
        orderService.addOrder(new Order(null, "Nguyen Van A", "Laptop", 1, 1500.0));
        Order toDelete = orderService.addOrder(new Order(null, "Tran Van B", "Phone", 2, 2000.0));

        int sizeBefore = orderService.getAllOrders().size();
        boolean result = orderService.deleteOrder(toDelete.getId());
        int sizeAfter = orderService.getAllOrders().size();

        assertTrue(result);
        assertEquals(sizeBefore - 1, sizeAfter);
    }
}
