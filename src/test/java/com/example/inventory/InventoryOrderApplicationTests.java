package com.example.inventory;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class InventoryOrderApplicationTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void shouldGetItemsWithRemainingStock() throws Exception {
        mockMvc.perform(get("/api/items").param("includeStock", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].name").value("Pen"))
                .andExpect(jsonPath("$.data.content[0].remainingStock").exists());
    }

    @Test
    void shouldCreateOrderWhenStockIsEnough() throws Exception {
        Map<String, Object> body = Map.of(
                "orderNo", "NEW-001",
                "itemId", 7,
                "qty", 1,
                "price", 25
        );

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.orderNo").value("NEW-001"));
    }

    @Test
    void shouldRejectOrderWhenStockIsNotEnough() throws Exception {
        Map<String, Object> body = Map.of(
                "orderNo", "NEW-002",
                "itemId", 6,
                "qty", 10,
                "price", 5
        );

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Insufficient stock. Remaining stock: 2"));
    }
}
