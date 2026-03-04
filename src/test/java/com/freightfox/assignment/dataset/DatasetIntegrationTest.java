package com.freightfox.assignment.dataset;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
@EnabledIfSystemProperty(named = "db.available", matches = "true")
class DatasetIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testEndToEnd_InsertAndQuery() throws Exception {
        // 1. Insert multiple records
        String[] records = {
                "{\"id\": 1, \"name\": \"John Doe\", \"age\": 30, \"department\": \"Engineering\"}",
                "{\"id\": 2, \"name\": \"Jane Smith\", \"age\": 25, \"department\": \"Engineering\"}",
                "{\"id\": 3, \"name\": \"Alice Brown\", \"age\": 28, \"department\": \"Marketing\"}"
        };

        for (String record : records) {
            Map<String, Object> data = objectMapper.readValue(record, Map.class);
            mockMvc.perform(post("/api/dataset/employee_dataset/record")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(data)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.message").value("Record added successfully"));
        }

        // 2. Query with Group By
        mockMvc.perform(get("/api/dataset/employee_dataset/query?groupBy=department"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupedRecords").exists())
                .andExpect(jsonPath("$.groupedRecords.Engineering").isArray())
                .andExpect(jsonPath("$.groupedRecords.Engineering.length()").value(2))
                .andExpect(jsonPath("$.groupedRecords.Marketing.length()").value(1));

        // 3. Query with Sort By Ascending
        mockMvc.perform(get("/api/dataset/employee_dataset/query?sortBy=age&order=asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sortedRecords").isArray())
                .andExpect(jsonPath("$.sortedRecords.length()").value(3))
                .andExpect(jsonPath("$.sortedRecords[0].name").value("Jane Smith")) // 25
                .andExpect(jsonPath("$.sortedRecords[2].name").value("John Doe")); // 30
    }
}
