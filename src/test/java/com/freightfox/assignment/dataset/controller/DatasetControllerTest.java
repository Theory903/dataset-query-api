package com.freightfox.assignment.dataset.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.freightfox.assignment.dataset.dto.InsertResponseDto;
import com.freightfox.assignment.dataset.service.DatasetService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
// Spring Boot 4.0 may have renamed to @MockitoBean / @MockitoSpyBean in latest milestones,
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DatasetController.class)
class DatasetControllerTest {

    @TestConfiguration
    static class ObjectMapperConfig {
        @Bean
        public ObjectMapper objectMapper() {
            return new ObjectMapper();
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DatasetService datasetService;

    @Test
    void testInsertRecord_Success() throws Exception {
        Map<String, Object> data = Map.of("id", 1, "name", "John Doe");
        InsertResponseDto mockResponse = new InsertResponseDto("Record added successfully", "employee", 1L);

        when(datasetService.insertRecord(eq("employee"), any())).thenReturn(mockResponse);

        mockMvc.perform(post("/api/dataset/employee/record")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(data)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Record added successfully"))
                .andExpect(jsonPath("$.dataset").value("employee"))
                .andExpect(jsonPath("$.recordId").value(1));
    }

    @Test
    void testInsertRecord_EmptyBody_ReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/dataset/employee/record")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        mockMvc.perform(post("/api/dataset/employee/record")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testQueryDataset_GroupBy_Success() throws Exception {
        Map<String, Object> mockResponse = Map.of("groupedRecords", Map.of("Engineering", java.util.List.of()));

        when(datasetService.queryDataset("employee", "department", null, "asc"))
                .thenReturn(mockResponse);

        mockMvc.perform(get("/api/dataset/employee/query?groupBy=department"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupedRecords").exists())
                .andExpect(jsonPath("$.groupedRecords.Engineering").isArray());
    }

    @Test
    void testQueryDataset_SortBy_Success() throws Exception {
        Map<String, Object> mockResponse = Map.of("sortedRecords", java.util.List.of());

        when(datasetService.queryDataset("employee", null, "age", "desc"))
                .thenReturn(mockResponse);

        mockMvc.perform(get("/api/dataset/employee/query?sortBy=age&order=desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sortedRecords").isArray());
    }

    @Test
    void testQueryDataset_MissingParams_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/dataset/employee/query"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void testQueryDataset_BothParams_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/dataset/employee/query?groupBy=dept&sortBy=age"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
