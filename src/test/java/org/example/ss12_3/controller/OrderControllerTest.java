package org.example.ss12_3.controller;

import tools.jackson.databind.ObjectMapper;
import org.example.ss12_3.model.Order;
import org.example.ss12_3.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllOrders_ReturnsOkAndJsonArray() throws Exception {
        Order order1 = new Order(1L, "Nguyen Van A", "Laptop", 1, 1500.0);
        Order order2 = new Order(2L, "Tran Van B", "Phone", 2, 2000.0);
        when(orderService.getAllOrders()).thenReturn(Arrays.asList(order1, order2));

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].customerName").value("Nguyen Van A"))
                .andExpect(jsonPath("$[1].customerName").value("Tran Van B"));
    }

    @Test
    void getOrderById_Found_ReturnsOk() throws Exception {
        Order order = new Order(1L, "Nguyen Van A", "Laptop", 1, 1500.0);
        when(orderService.getOrderById(1L)).thenReturn(order);

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerName").value("Nguyen Van A"))
                .andExpect(jsonPath("$.product").value("Laptop"));
    }

    @Test
    void getOrderById_NotFound_Returns404() throws Exception {
        when(orderService.getOrderById(999L)).thenThrow(new RuntimeException("Order not found"));

        mockMvc.perform(get("/api/orders/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addOrder_ReturnsCreatedWithId() throws Exception {
        Order input = new Order(null, "Nguyen Van A", "Laptop", 1, 1500.0);
        Order saved = new Order(1L, "Nguyen Van A", "Laptop", 1, 1500.0);
        when(orderService.addOrder(any(Order.class))).thenReturn(saved);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerName").value("Nguyen Van A"))
                .andExpect(jsonPath("$.product").value("Laptop"));
    }
}
