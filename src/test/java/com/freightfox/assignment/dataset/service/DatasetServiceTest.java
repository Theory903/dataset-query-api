package com.freightfox.assignment.dataset.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.freightfox.assignment.dataset.dto.InsertResponseDto;
import com.freightfox.assignment.dataset.model.DatasetRecord;
import com.freightfox.assignment.dataset.repository.DatasetRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DatasetServiceTest {

    @Mock
    private DatasetRecordRepository repository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private DatasetService datasetService;

    private ObjectMapper realMapper;

    @BeforeEach
    void setUp() {
        realMapper = new ObjectMapper();
    }

    @Test
    void testInsertRecord_Success() throws Exception {
        Map<String, Object> data = Map.of("id", 1, "name", "John Doe");
        String jsonData = realMapper.writeValueAsString(data);

        when(objectMapper.writeValueAsString(data)).thenReturn(jsonData);

        DatasetRecord savedRecord = DatasetRecord.builder()
                .id(1L)
                .datasetName("test_dataset")
                .jsonData(jsonData)
                .build();

        when(repository.save(any(DatasetRecord.class))).thenReturn(savedRecord);

        InsertResponseDto response = datasetService.insertRecord("test_dataset", data);

        assertNotNull(response);
        assertEquals("Record added successfully", response.getMessage());
        assertEquals(1L, response.getRecordId());
        assertEquals("test_dataset", response.getDataset());

        verify(repository, times(1)).save(any(DatasetRecord.class));
    }

    @Test
    void testQueryDataset_GroupBy_Success() throws Exception {
        String json1 = "{\"id\": 1, \"name\": \"John Doe\", \"department\": \"Engineering\"}";
        String json2 = "{\"id\": 2, \"name\": \"Jane Smith\", \"department\": \"Engineering\"}";
        String json3 = "{\"id\": 3, \"name\": \"Alice Brown\", \"department\": \"Marketing\"}";

        DatasetRecord r1 = new DatasetRecord(1L, "emp", json1);
        DatasetRecord r2 = new DatasetRecord(2L, "emp", json2);
        DatasetRecord r3 = new DatasetRecord(3L, "emp", json3);

        when(repository.findByDatasetName("emp")).thenReturn(List.of(r1, r2, r3));

        // Mock object mapper to return parsed maps
        when(objectMapper.readValue(eq(json1), any(com.fasterxml.jackson.core.type.TypeReference.class)))
                .thenReturn(realMapper.readValue(json1, Map.class));
        when(objectMapper.readValue(eq(json2), any(com.fasterxml.jackson.core.type.TypeReference.class)))
                .thenReturn(realMapper.readValue(json2, Map.class));
        when(objectMapper.readValue(eq(json3), any(com.fasterxml.jackson.core.type.TypeReference.class)))
                .thenReturn(realMapper.readValue(json3, Map.class));

        Map<String, Object> result = datasetService.queryDataset("emp", "department", null, "asc");

        assertNotNull(result);
        assertTrue(result.containsKey("groupedRecords"));

        @SuppressWarnings("unchecked")
        Map<String, List<Map<String, Object>>> grouped = (Map<String, List<Map<String, Object>>>) result
                .get("groupedRecords");

        assertEquals(2, grouped.size());
        assertEquals(2, grouped.get("Engineering").size());
        assertEquals(1, grouped.get("Marketing").size());
    }

    @Test
    void testQueryDataset_SortBy_Success() throws Exception {
        String json1 = "{\"id\": 1, \"name\": \"John Doe\", \"age\": 30}";
        String json2 = "{\"id\": 2, \"name\": \"Jane Smith\", \"age\": 25}";
        String json3 = "{\"id\": 3, \"name\": \"Alice Brown\", \"age\": 28}";

        DatasetRecord r1 = new DatasetRecord(1L, "emp", json1);
        DatasetRecord r2 = new DatasetRecord(2L, "emp", json2);
        DatasetRecord r3 = new DatasetRecord(3L, "emp", json3);

        when(repository.findByDatasetName("emp")).thenReturn(List.of(r1, r2, r3));

        when(objectMapper.readValue(eq(json1), any(com.fasterxml.jackson.core.type.TypeReference.class)))
                .thenReturn(realMapper.readValue(json1, Map.class));
        when(objectMapper.readValue(eq(json2), any(com.fasterxml.jackson.core.type.TypeReference.class)))
                .thenReturn(realMapper.readValue(json2, Map.class));
        when(objectMapper.readValue(eq(json3), any(com.fasterxml.jackson.core.type.TypeReference.class)))
                .thenReturn(realMapper.readValue(json3, Map.class));

        // Ascending
        Map<String, Object> resultAsc = datasetService.queryDataset("emp", null, "age", "asc");
        assertNotNull(resultAsc);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> sortedAsc = (List<Map<String, Object>>) resultAsc.get("sortedRecords");
        assertEquals(3, sortedAsc.size());
        assertEquals(25, sortedAsc.get(0).get("age"));
        assertEquals(30, sortedAsc.get(2).get("age"));

        // Descending
        Map<String, Object> resultDesc = datasetService.queryDataset("emp", null, "age", "desc");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> sortedDesc = (List<Map<String, Object>>) resultDesc.get("sortedRecords");
        assertEquals(3, sortedDesc.size());
        assertEquals(30, sortedDesc.get(0).get("age"));
        assertEquals(25, sortedDesc.get(2).get("age"));
    }

    @Test
    void testQueryDataset_DatasetNotFound() {
        when(repository.findByDatasetName("absent")).thenReturn(List.of());

        Exception e = assertThrows(IllegalArgumentException.class,
                () -> datasetService.queryDataset("absent", "dept", null, "asc"));
        assertEquals("Dataset does not exist", e.getMessage());
    }

    @Test
    void testQueryDataset_InvalidGroupByField() throws Exception {
        String json1 = "{\"id\": 1, \"name\": \"John Doe\"}";
        DatasetRecord r1 = new DatasetRecord(1L, "emp", json1);

        when(repository.findByDatasetName("emp")).thenReturn(List.of(r1));
        when(objectMapper.readValue(eq(json1), any(com.fasterxml.jackson.core.type.TypeReference.class)))
                .thenReturn(realMapper.readValue(json1, Map.class));

        Exception e = assertThrows(IllegalArgumentException.class,
                () -> datasetService.queryDataset("emp", "invalid_field", null, "asc"));
        assertEquals("Invalid groupBy field", e.getMessage());
    }
}
